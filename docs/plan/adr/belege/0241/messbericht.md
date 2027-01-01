# Ausführung von Embedded in zwei Testprozessen

**Versuchsstand** `82cbf7f2b` vom 30.12.2026, je Aufruf ein `make e2e-embedded` im selben Arbeitsbaum.
Der [Runner](embedded.py) hat zuerst den Abbruch geprüft. Danach folgt der Vergleich der vollständigen
Ausführungen mit zwei Testprozessen und einem Testprozess. Der JVM-Agent für die Abdeckungsmessung bleibt
bei diesem Vergleich ausgeschaltet.

## Rechner und Grenzen

Linux mit 20 logischen CPUs und 33.362.550.784 Bytes RAM. Nach 2 GiB Reserve bleiben 31.215.067.136 Bytes.
Die Startsperre prüft gemeinsam die laufenden Reservierungen und den aktuell verfügbaren Speicher nach
Abzug der Reserve. CPU-Quoten gelten einzeln. Der Runner zählt den Steuerprozess zum RAM-Bedarf.

| Einheit | Prozesse oder Dienste | CPU je Einheit | RAM je Einheit |
|---|---|---:|---:|
| Steuerung | ein Prozess | 100 % | 256 MiB |
| Gradle samt Testprozessen | ein Scope je Lauf | 600 % parallel, 300 % seriell | 8 GiB parallel, 4 GiB seriell |
| PostgreSQL | je Gruppe ein Dienst | 200 % | 1 GiB |
| Archive | je Gruppe bis zu vier Dienste | 100 % | 512 MiB |
| Schemagenerator | je Gruppe höchstens ein Container zur selben Zeit | 100 % | 1 GiB |

Der parallele Lauf reserviert 16,25 GiB, der serielle Lauf 8,25 GiB. Gradle nutzt den lokalen Cache
des Arbeitsbaums. Der Runner setzt 5.400 Sekunden Zeitgrenze je Make-Aufruf.
Die Abbruchprobe enthält die Übersetzung der Änderungen. Die übrigen Prüfungen auf dem Rechner wechseln
im Laufe der Messung. Die Zeiten sind Einzelwerte.

## Abbruch und Fallvergleich

| Lauf | Kennung | Wartezeit in s | Laufzeit in s | Ergebnis |
|---|---|---:|---:|---|
| Abbruch | `openiam-durchstich-3320344-12540` | 84,031 | 133,45 | Nach Abbruch des ersten Prozesses steigt der zweite von einem bestandenen Fall auf zwei. Kein Erfolgseintrag. |
| Zwei Prozesse | `openiam-durchstich-3368145-10504` | 3,003 | 1.454,96 | 470 Fälle bestanden |
| Ein Prozess | `openiam-durchstich-412245-380` | 2.169,692 | 2.228,14 | 470 Fälle bestanden |

Die beiden Gruppen brauchten in diesem Vergleich 773,17 Sekunden weniger (34,7 %).
Alle drei Aufrufe hatten denselben Digest
`sha256:9bae001901d8ee7eb2db67212e9e0218aca63012cc95c8b16f9d0113e037b73b`.

Die Laufzeit umfasst Aufbau, Ausführung, Abgleich, Abbau und Abschlussprüfung. Die Wartezeit beginnt mit
der Anmeldung des jeweiligen Laufs beim gemeinsamen Budget. Ein wartender Abschluss hat Vorrang.
Die serielle Kontrolle wartete 36 min 10 s auf die Abschlussläufe von Slice 562.
Beide vollständigen Läufe endeten ohne Zeitfehler. In keiner Stichprobe meldete die Kontrollgruppe
einen Speicherabbruch. Die Abschlussprüfung fand keine verbliebenen Testdienste oder Arbeitsverzeichnisse.

Der ungeteilte Bestand umfasst 461 Methoden in 90 Klassen. Bei der Aufteilung entfallen auf die erste
Gruppe 243 Methoden in 50 Klassen mit 249 Fällen, auf die zweite 218 Methoden in 40 Klassen mit 221 Fällen.
Die Fallzeiten vom ersten Start bis zum letzten Erfolg in jeder Gruppe betragen 1.373,926 und 784,744 Sekunden.
Die Summe der Überschneidungen einzelner Fallintervalle beider Gruppen beträgt 526,184 Sekunden.
Die beiden temporären Verzeichnisse enthalten jeweils eine eigene gleichnamige Datei des Testprozesses.

Die sortierte Liste enthält JUnit-Kennung, Klasse und Anzeigename jedes bestandenen Falls. Der Vergleich
prüft Identität und Häufigkeit einschließlich der Parameterinstanzen. SHA-256 der UTF-8-Kodierung der
kompakten JSON-Liste ohne ASCII-Escapes und ohne abschließenden Zeilenumbruch ist
`2865331800957a338eea1a878e2fd0d434de75725cff2a1231f2034985cc7fd4`.

## Messungen

Die [Messwerte](dienstmessungen.tsv) stammen aus den Kontrollgruppen. Der Spitzenwert ist der höchste
beobachtete Wert eines einzelnen Dienstes der Zeile. CPU-Zeit und Drosselung summieren die zuletzt
beobachteten Werte der einzelnen Dienste in Sekunden. Die Anzahl zählt die beobachteten Dienste über
den gesamten Lauf. Für die Budgetprüfung zählt ihre gleichzeitige Belegung.
Der Steuerprozess bleibt für alle drei Aufrufe bestehen. Seine Werte sind je Zeile die kumulierten
Stände seit dem Start der Qualifikation einschließlich Wartezeit. Alle anderen Einheiten starten je Lauf neu.
Die Stichproben können CPU-Zeit zwischen letzter Messung und Prozessende auslassen. Bei einem bereits
entfernten Container kann Docker während der letzten Abfrage melden, dass die Kennung fehlt.
Die Abschlussprüfung verlangt für jede erfasste Generator-Kennung und jedes Archivprojekt einen Messwert.

| Lauf | Einheit | Anzahl | Spitze in MiB | CPU in s | Drosselung in s |
|---|---|---:|---:|---:|---:|
| Abbruch | Archive | 2 | 97,78 | 3,58 | 0,02 |
| Abbruch | Gradle | 1 | 2134,96 | 335,51 | 2,33 |
| Abbruch | Steuerung | 1 | 22,85 | 6,8 | 0,02 |
| Abbruch | Generatoren | 5 | 112,88 | 7,57 | 7,37 |
| Abbruch | PostgreSQL | 2 | 160,98 | 14,28 | 0,0 |
| Zwei Prozesse | Archive | 47 | 104,71 | 639,51 | 10,18 |
| Zwei Prozesse | Gradle | 1 | 1489,07 | 831,72 | 0,47 |
| Zwei Prozesse | Steuerung | 1 | 25,25 | 140,02 | 0,02 |
| Zwei Prozesse | Generatoren | 221 | 122,14 | 342,2 | 365,65 |
| Zwei Prozesse | PostgreSQL | 2 | 1024,01 | 769,33 | 0,47 |
| Ein Prozess | Archive | 45 | 106,46 | 682,71 | 12,14 |
| Ein Prozess | Gradle | 1 | 1087,17 | 740,48 | 3,7 |
| Ein Prozess | Steuerung | 1 | 25,88 | 309,47 | 0,02 |
| Ein Prozess | Generatoren | 219 | 129,32 | 290,73 | 321,66 |
| Ein Prozess | PostgreSQL | 1 | 1024,02 | 711,68 | 1,23 |

## Start und Fehlerwege

Die [Startprobe](startprobe.py) prüft die Grenzen des RAM-Budgets einschließlich Steuerung und Diensten,
das Warten bei belegtem Platz und den Vorrang eines angemeldeten Abschlusses. Die Überbuchung der CPU
allein verhindert keinen Start. Ein belegter Platz eines anderen E2E-Targets sperrt die Überschneidung.
Die Tests prüfen auch den Entzug der Freigabe und das Verhalten bei fehlenden Messungen. Alle 14 Proben
bestanden. Ohne die abschließende Prüfung der Generator-Kennungen erkannte die Gegenprobe die Änderung.

Die Unit-Tests von `EmbeddedResultCheckTest` auf JDK 21 und 25 prüfen den seriellen und den geteilten Lauf.
Ihre Gegenfälle decken fehlende Methoden, vertauschte Gruppen, geteilte Klassen, fehlende Überschneidung,
unvollständige oder doppelte Instanzen und fremde JUnit-Ergebnisse ab.

Die folgende Probe nutzte eine Wegwerfkopie desselben Stands mit je einem eigenen Test-Scope und einer
lokalen Reservierung im Testverzeichnis. Docker, der Schemagenerator und Gradle waren simuliert.
Die Skripte für Gruppenauswahl, Aufräumen und Laufnachweis liefen unverändert über `make e2e-embedded`.
Bei einem laufenden Test prüfte die Probe die Zahl der Aufrufe von Gradle und des Abbaus beider Gruppen.
Alle Fehlerfälle endeten ohne Erfolgseintrag und ohne automatischen zweiten Gradle-Aufruf.

| Eingang | Beobachtung |
|---|---|
| Beide Gruppen erfolgreich | Gradle einmal, beide Ereignisdateien vorhanden. Der Erfolg bleibt bis zur letzten Kontrolle des Runners offen. |
| Assertion und Zeitablauf, getrennt | Der Laufnachweis nennt Exit 1 beziehungsweise 124. |
| Prüfbestätigung oder Ereignisse fehlen | Exit 2 im Laufnachweis. |
| Kopie des JUnit-Berichts scheitert | Der Erfolg fehlt. |
| Volume oder Generator bleibt zurück | Exit 2 im Laufnachweis. |
| Abbau der ersten Umgebung scheitert | Die zweite wird ebenfalls abgebaut. Exit 2 im Laufnachweis. |
| Fremder Pfad, schon verbrauchte Freigabe oder fehlende Reservierung | Keine Einrichtung einer Umgebung, kein Aufruf von Gradle. Die Kontrolle auf verbliebene Dienste liest die Dienstliste. |

Der echte Abbruch und der Fallvergleich oben verwenden Gradle, die beiden Testprozesse im Gruppenlauf
und echte Docker-Dienste. Sie prüfen den vollständigen Ablauf vom Start bis zur Freigabe des Platzes.

## Stand der Messung

Die Messung basiert auf `631cce261` auf dem Hauptzweig. Die [Dateiliste](versuchsstand.tsv)
enthält die abweichenden Pfade samt Git-Objektkennung des gemessenen Inhalts. Die Dateien unter
`stempel/` stammen aus den jeweiligen Läufen. Das lokale Freigabeprofil gilt für den geprüften
Rechner, seine laufende Betriebssysteminstanz und die Eingänge des Runners. Es erlaubt allein die
beiden Gruppen innerhalb eines Aufrufs. Die Messung belegt keine Überschneidung mit weiteren E2E-Targets.
## Nachprüfung der Reservierung und des Fallabgleichs

Der [Prüfstand](pruefstand.tsv) nennt die Abweichungen von `631cce261` auf dem Hauptzweig nach
der Nacharbeit aus dem Review. Der Runner gibt die benötigten Gesamtlimits an das Target weiter.
Vor dem Aufbau vergleicht das Target Art und Umfang der Reservierung sowie Prozesskennung, Prozessstart
und Bootkennung mit der Buchung. Die Prüfung setzt eine vertrauenswürdige lokale Startumgebung voraus.

Alle 17 Start- und Dienstproben bestanden. Beim gleichzeitigen Zugriff zweier Prozesse auf den letzten
Platz erhielt genau einer die Reservierung. In getrennten Gegenproben führten die fehlende Profilbindung,
die fehlende Prüfung auf lokale Änderungen, die fehlende Startsperre sowie die jeweils fehlende Prüfung
von Volume, Netz oder Port zum erwarteten Testfehler.

Mit simuliertem Docker und Gradle bestanden 18 Proben. Eine leere Buchung, ein fremder Inhaber, ein
abweichender Prozessstart, eine andere Bootkennung, unzureichende Limits und eine abweichende Buchungsart
verhinderten jeweils schon den Aufbau. Die Unit-Tests zum Fallabgleich erkannten auf JDK 21 und 25 je
vier einzeln ausgelassene Prüfungen. Die Gegenfälle betreffen eine aufgeteilte Klasse, eine fremde Instanz,
eine Methode ohne Instanz und eine leere Gruppe.

### Gemeinsamer Bericht und Abdeckung

Die zusätzliche Kontrolle am ersten Versuchsstand verwendet die Ergebnisse von Embedded sowie
die bestandenen 14 Keycloak-Fälle und den bestandenen Fall zum ganzen Weg. `make e2e-report` meldete
für beide Varianten dieselben 410 unterschiedlichen Befunde. Für 43 Anforderungen fehlt ein Szenario.
361 unterschiedliche Meldungen aus 80 Klassen betreffen fehlende Szenariozuordnungen. Davon entfallen
346 auf Embedded, 14 auf Keycloak und eine auf den ganzen Weg. Gleiche Meldungen zählen einmal.
Bei sechs Methoden erkannte der Bericht die parametrisierten
Einzelfälle nicht. Die Ereignisdaten belegen in beiden Varianten alle 15 zugehörigen Instanzen mit
`PASS`. Die Meldungen stimmen bytegenau überein. Nach Abgleich der unterschiedlichen Laufkennungen
stimmen auch die Matrizen überein. Die fachliche Zuordnung bleibt offen.

`make durchstich-abdeckung` endete am selben ersten Versuchsstand mit Exit 0. Das Messskript meldete
2.716 Sekunden. Der vollständige Make-Aufruf dauerte einschließlich der Vorprüfungen 2.746,56 Sekunden.
Der Bericht umfasst 23 Module und führt die Messdateien der sechs Läufe mit Testumgebung und der
22 Testeinheiten von `make test` zusammen. Beim Embedded-Lauf `openiam-durchstich-1217399-31466`
entstand genau eine Gruppendatei. Alle 470 Fallkennungen darin stimmen einschließlich ihrer Häufigkeiten
mit denen des geteilten Laufs überein. Die Messdatei von Embedded enthält 2.148 Klasseneinträge.
Auch die beiden folgenden Läufe mit Keycloak endeten mit Exit 0.

### Erneuter Vergleich am 31.12.2026

Die drei Aufrufe liefen am sauberen Stand `466cf33c6` mit dem oben beschriebenen Rechner und denselben
Limits. Der [Prüfstand](pruefstand.tsv) hält die zugehörigen Dateiinhalte fest. Der Digest ist
`sha256:c4622d0448bd280781442965c4464db5da9a767d2d96f69ddaee772332ff9a18`.

| Lauf | Kennung | Wartezeit in s | Laufzeit in s | Ergebnis |
|---|---|---:|---:|---|
| Abbruch | `openiam-durchstich-2527898-8304` | 4.000,299 | 60,17 | Der zweite Prozess steigt nach dem Stopp des ersten von null auf drei bestandene Fälle. Kein Erfolgseintrag. |
| Zwei Prozesse | `openiam-durchstich-2550988-16113` | 3,002 | 1.462,83 | 221 und 249 Fälle bestanden |
| Ein Prozess | `openiam-durchstich-3148937-8833` | 0,001 | 2.687,45 | 470 Fälle bestanden |

Die vollständigen Listen der 470 Fälle aus 90 Klassen stimmen überein. Beide Listen haben den
SHA-256-Wert `2865331800957a338eea1a878e2fd0d434de75725cff2a1231f2034985cc7fd4`.
Die zwei Prozesse sparten rund 20 Minuten und 25 Sekunden (45,6 Prozent der seriellen Laufzeit).
Die Hintergrundlast war unterschiedlich. Der Vergleich lässt die Wartezeit vor der Reservierung
außen vor. Die Abbruchprobe wartete auf die Abdeckungsmessung und die Abschlussläufe von Slice 699.
Alle drei Aufrufe räumten ihre Dienste auf. Kein Lauf erreichte die Zeitgrenze oder meldete einen
Speicherabbruch. Die [Messwerte](dienstmessungen-nachpruefung.tsv) weisen die Dienste einzeln aus.

## Vergleich nach der Übernahme der zusätzlichen Prozessfälle am 31.12.2026

Der [Lieferstand](lieferstand.tsv) hält alle Abweichungen des Prüfstands `5dde43b9c` vom
Hauptzweig `761c08470` fest. Mit dem neuen Stand von `repo.mk` und dem geänderten
Quellsatz `durchstich` erfordert der Gruppenlauf eine neue Freigabe. Gegenüber dem
vorigen Vergleich kamen sechs Fälle in `ProzessfortsetzungDurchstichTest` hinzu.
Rechner und Grenzen entsprechen dem ersten Versuch. Die drei Aufrufe verwenden den Digest
`sha256:bf158215c07fcfec166e87e34d171bb0a9304788cd0aa9a8ef70c397237211d1`.

| Lauf | Kennung | Wartezeit in s | Laufzeit in s | Ergebnis |
|---|---|---:|---:|---|
| Abbruch | `openiam-durchstich-1139999-26444` | 4.282,984 | 61,95 | Zwei weitere Fälle im zweiten Prozess nach Abbruch des ersten. Kein Erfolgseintrag. |
| Zwei Prozesse | `openiam-durchstich-1163719-26443` | 0,000 | 1.327,45 | 225 und 251 Fälle bestanden |
| Ein Prozess | `openiam-durchstich-1723795-27126` | 0,000 | 2.155,31 | 476 Fälle bestanden |

Die erste Gruppe führte 219 Methoden in 49 Klassen aus, die zweite 248 Methoden in 42 Klassen.
Die Intervalle vom Start bis zum Bestehen einzelner Fälle überschnitten sich insgesamt
639,663 Sekunden. Kein Fall und keine Klasse gehörte zu beiden Gruppen.

Beide vollständigen Aufrufe belegen dieselben 476 Fälle aus 91 Klassen. Auch die Häufigkeiten
der JUnit-Kennungen stimmen überein. Beide sortierten Falllisten haben den SHA-256-Wert
`63474b60ef102bd6570cbd98e1a88dde560e188e8b760ebd47bc79ac14c2bf2a`.
Alle drei Aufrufe räumten die zugehörigen Dienste auf. Kein Lauf meldete eine Zeitüberschreitung
oder einen Speicherabbruch. Die [Messwerte](dienstmessungen-lieferstand.tsv) führen die
Kontrollgruppen und die Dienste je Versuch auf.

Die Abbruchprobe wartete auf das Ende der Skalierungsmessung des Ausgangsstands von 572 und
auf verfügbaren Speicher. Die beiden vollständigen Aufrufe konnten jeweils sofort beginnen.
Der Gruppenlauf überschnitt sich unter anderem mit den PostgreSQL-Integrationsprüfungen von 572
und den Prüfungen von 567. Während der seriellen Kontrolle begann die Skalierungsmessung des
geänderten Stands von 572. Der Gruppenlauf dauerte bei dieser unterschiedlichen Hintergrundlast
rund 13 Minuten und 48 Sekunden weniger als die serielle Kontrolle (38,4 Prozent).

## Freigabelauf mit einer Reserve von 8 GiB für zwei Gruppen am 31.12.2026

Gradle samt Testprozessen hat 3 GiB, je Archiv gelten 256 MiB, je Schemagenerator 384 MiB. PostgreSQL und Steuerung
behalten 1 GiB und 256 MiB. Zwei Gruppen reservieren 8 GiB, eine Gruppe 5.760 MiB.

**Übersetzung ohne Vorstand.** Der Gradle-Aufruf des Schemas übersetzte am Stand `b1d300b93` in einem frischen
Arbeitsbaum alle Klassen in 2 min 10 s im Scope mit 3 GiB ohne Swap. Der Scope erreichte seine Grenze, der Kernel gewann
2.619-mal Speicher zurück, `oom_kill` blieb 0.

**Erster Versuch am Stand `21bd87d90`, ohne Freigabe.** Die Abbruchprobe `openiam-durchstich-3078336-29472` übersetzte
in 2 min 20 s, die Prozesszeit betrug 186,55 s, die Wartezeit 0,002 s. Alle Übersetzungen des Testaufrufs meldeten
`UP-TO-DATE`. Nach dem Stopp des ersten Prozesses stieg der zweite von null auf drei bestandene Fälle. Der Lauf
endete mit Exit 1, weil Netz und Volume eines Archivprojekts der zweiten Gruppe blieben.
Sein Container war beim Abbau schon entfernt, und der Abbau suchte nur über Container.
Einen Speicherabbruch gab es nicht. Der Lauf mit zwei Gruppen und die serielle Kontrolle liefen in diesem Versuch nicht.

| Einheit | Spitze in MiB | Grenze in MiB |
|---|---:|---:|
| Gradle samt Übersetzung | 3.072,01 | 3.072 |
| PostgreSQL | 196,44 | 1.024 |
| Archiv | 94,23 | 256 |
| Schemagenerator | 124,54 | 384 |
| Steuerung | 24,10 | 256 |

**Gegenprobe zum Abbau ohne Container.** Die Probe lief am 31.12.2026 mit Docker und den Compose-Dateien der
Referenzanwendung. Sie legt für die zweite Gruppe ein Archivprojekt an, entfernt den Container und ruft
`cleanup_group 2` aus `tools/repo/durchstich.sh` auf. Danach zählt sie Netze, Volumes und Container des Projekts.

```text
docker compose -p openiam-durchstich-821821-1-g2-iam-0123abcd -f compose.yaml -f compose-archive.yaml \
  up --no-start --pull never archive
docker rm openiam-durchstich-821821-1-g2-iam-0123abcd-archive-1
cleanup_group 2
```

| Stand von `durchstich.sh` | Reste vorher | Exit von `cleanup_group` | Reste nachher | Ergebnis |
|---|---:|---:|---:|---|
| `b77b48325`, Suche allein über Container | 2 | 0 | 2 | rot |
| `90854f550`, Suche über Container, Netze und Volumes | 2 | 0 | 0 | grün |

**Zweiter Versuch am Stand `70ce964de`, ohne Freigabe.** Die Abbruchprobe bestand in 176,05 s, der zweite Prozess
stieg nach dem Stopp von einem auf zwei bestandene Fälle. Der Lauf mit zwei Gruppen endete nach gut zwei Minuten mit
`ProcessLookupError`, weil ein Schemagenerator zwischen dem Öffnen und dem Lesen seiner Kontrollgruppe endete. Der
Scope meldete keinen Speicherabbruch. Ab dem Stand `d8f51f9c5` wertet der Runner das als beendeten Dienst.

**Dritter Versuch am Stand `d8f51f9c5`, mit Freigabe.** `embedded.py qualify` endete mit Exit 0 und der Zeile
`Freigabe: 478 gleiche Fälle, Abbruch geprüft`. Die drei Aufrufe verwenden den Digest
`sha256:775f7d8f645be3a98216c9ae71adf56156e673c384822d5b6ba6ae9b9ca25628`.

| Lauf | Kennung | Wartezeit in s | Laufzeit in s | Ergebnis |
|---|---|---:|---:|---|
| Abbruch | `openiam-durchstich-3692250-21023` | 0,002 | 178,66 | Der zweite Prozess lief nach dem Stopp des ersten weiter. Kein Erfolgseintrag. |
| Zwei Gruppen | `openiam-durchstich-3741022-4909` | 0,000 | 1.017,40 | 478 Fälle bestanden |
| Eine Gruppe | `openiam-durchstich-4175125-32496` | 0,001 | 1.892,71 | 478 Fälle bestanden |

Beide vollständigen Aufrufe belegen dieselben 478 Fälle aus 92 Klassen. Beide sortierten Falllisten haben den
SHA-256-Wert `79044833b36e950c160ffd93ae452ebf99752e1da108fb0ea8da03d21de6ce03`. Der Lauf mit zwei Gruppen dauerte
14 Minuten und 35 Sekunden weniger als die serielle Kontrolle (46,2 Prozent). Die Hintergrundlast war nicht
gleich: Während des Laufs mit zwei Gruppen liefen kurz die Startprobe und das Doku-Gate.

Höchste Spitze je Einheit in MiB:

| Einheit | Abbruch | Zwei Gruppen | Eine Gruppe | Grenze |
|---|---:|---:|---:|---:|
| Gradle samt Tests | 3.072,01 | 1.411,38 | 1.155,68 | 3.072 |
| PostgreSQL | 171,81 | 1.024,09 | 1.024,01 | 1.024 |
| Archiv | 96,73 | 110,55 | 110,63 | 256 |
| Schemagenerator | 130,88 | 142,79 | 139,09 | 384 |
| Steuerung | 22,93 | 24,75 | 27,12 | 256 |

PostgreSQL erreicht seine Grenze wie in den früheren Vergleichen mit derselben Grenze. Einen Speicherabbruch meldete
keine Einheit. Die [Messwerte](dienstmessungen-freigabe.tsv) führen die Dienste je Aufruf auf.

Der Scope von Gradle wurde zusätzlich alle zwei Sekunden abgetastet. Die Werte sind Maxima in MiB. Die Übersetzung lief
nur in der Abbruchprobe ohne Vorstand. `max` zählt, wie oft der Scope seine Grenze erreichte.

| Aufruf | Phase | `anon` | `file` | `kernel` | Belegung | `max` | `oom_kill` |
|---|---|---:|---:|---:|---:|---:|---:|
| Abbruch | Übersetzung | 2.727 | 657 | 42 | 3.072 | 1.927 | 0 |
| Abbruch | Test | 904 | 268 | 40 | 1.213 | 0 | 0 |
| Zwei Gruppen | Test | 1.364 | 17 | 17 | 1.392 | 0 | 0 |
| Eine Gruppe | Test | 932 | 173 | 12 | 1.114 | 0 | 0 |

Die Übersetzung nutzt die Grenze von 3 GiB aus. Nach `anon` und `kernel` bleiben ihr rund 300 MiB.

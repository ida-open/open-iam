# Abschlussprüfungen für Slice 304

## Geprüfter Lieferkopf

`8c6d855eca7d4f68b2701ccfc7def1be6aca660f` auf `slice-304` verbindet den geprüften Kopf
`4c04b1ffa30139c43cbcfa5300d0d45fc5288ea0` mit `main` auf
`b49f5dfac05f5b1c9ceee053295b0602675ff3d7`. Von der gemeinsamen Basis
`cee6dedbdfa66862b50eec1c67d32d8533b746b3` aus haben die beiden Pfadmengen keine Schnittmenge.
Der Vergleich des Merge mit dem ersten Elternteil enthält ausschließlich die geprüften Pfade unter
`docs/` für Planung und Review zu 699 und 572. Code, Tests, Werkzeuge und Stempel sind bytegleich.
Die Integration hat die übergebenen Dateien mit folgenden Blobs belassen.

| Pfad | Blob |
|---|---|
| `Basiskomposition.kt` | `917713c7dc5116d02d8144ea7adba32d7d144d5e` |
| `tools/repo/process-proof/soll.tsv` | `2aedde300a103a5f4481503c8a8ab5a03523b3b3` |

Die Korrekturen und der ungefilterte Vorlauf auf dem Produktstand sind in `/tmp/304-revision2.md`
belegt. Die ergänzenden Mutationen zur Verifikation liegen unter `/tmp/304-verifyprobes.md`.
Die Validierung bezieht sich auf Simulationen mit veröffentlichten Regelständen, einschließlich
früher aktivierter Versionen. Eine Vorschau vor der ersten Aktivierung ist davon ausgenommen.

## Rechner und Isolation

Die beiden E2E-Abschlussläufe liefen auf `legion7i16` nacheinander im dafür angelegten
Arbeitsbaum `open-iam-304-abschluss` auf `abschluss-304` mit eigener physischer Gradle-Ablage.
Die Gates liefen auf demselben Commit im Arbeitsbaum `open-iam-304`. Beide sind außerhalb von
`main`. Beide E2E-Targets verwenden die unveränderten Makefile- und Gradle-Aufrufe ohne Filter.
Der Aufruf `/tmp/304-closure.sh` startet `/tmp/304-close.py` pro Target mit `python3 -IB` in
einem eigenen Beobachterscope mit 384 MiB, 100 Prozent CPU und 7500 s Höchstlaufzeit.
Die Beobachtung in `/tmp/304-closure-tools/paar304.py` verwendet den Paarbeleg der
[ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md).
Für den kalten Arbeitsbaum ist die Wartefrist der Beobachtung auf die erste Laufkennung des
Archivbaus auf 1200 s eingestellt. Der Make-Aufruf ist wie im Paarbeleg auf 3600 s begrenzt.
Die fachlichen Zeitgrenzen sind unverändert. Die Speichergrenze des Gradle-Scopes beträgt wie
im Vorlauf 4 GiB mit `MemorySwapMax=0`. Der Vorlauf hatte einen Spitzenwert von 3.401.482.240 Byte.

Das Rechnerprofil umfasst 2000 Prozent CPU und 33.362.550.784 Byte RAM bei 200 Prozent CPU und
2 GiB Reserve. Das gemeinsame RAM-Budget in `adr239-host` beträgt daher 31.215.067.136 Byte.
Der Start verlangt zusätzlich ausreichend aktuell verfügbaren Speicher nach Abzug der Reserve.
Die CPU-Grenzen gelten je Scope bzw. Dienst. Die Summe der CPU-Grenzen sperrt nach
[ADR-0240](../plan/adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md)
keinen Start. Keycloak wird über `keycloak.lock` exklusiv genutzt.

Die Belege liegen unter `/tmp/304-closure.S1waTj0h/`. Die Dateien mit der Endung `.monitor`
enthalten die Limits, gleichzeitig laufende Targets, Compose-Projekte und Dienste. Die Zeile
`Messung` führt pro Scope und Dienst Speicherhöchstwert in Byte, CPU-Zeit in µs, CPU-Drosselung in
µs und OOM-Kills. Die entsprechenden Dateien `.log` enthalten die Ausgabe von Make. Die Dateien
`.json` enthalten die sortierten JUnit-Falllisten mit Task, Klasse, Namen und etwaigen Fehlern
oder ausgelassenen Ergebnissen. Alle folgenden Zeiten beziehen sich auf den 30.12.2026 MEZ.

## Gates

`make gates stempel-check` lief im Lieferbaum nach 33,05 s Wartezeit von 15:19:43 bis 15:23:58,
Dauer 255,31 s, Exit 0. Die Prüfung bestätigte Selbstprobe und Stempel. 53 von 53 stempelbaren
Einheiten wurden übernommen. Der Lauf erzeugte keinen Git-Diff. `git diff --check` gegen
`b49f5dfac` meldete keine Befunde. Der Scope mit 4 GiB und 300 Prozent CPU erreichte maximal
2.075.594.752 Byte, 494,46 s CPU-Zeit und 31,93 s Drosselung. Beleg in `/tmp/304-maingates.log`.

## Embedded

`make e2e-embedded` lief ab 15:19:01. Nach der Reserve waren 9.902.301.184 Byte verfügbar.
Die gemeinsame Buchung von 7 GiB umfasste den Gradle-Scope mit 300 Prozent CPU und 4 GiB,
PostgreSQL mit 200 Prozent und 1 GiB sowie vier Archivplätze mit je 100 Prozent und 512 MiB.
Die Budgetwartezeit betrug 0,281 s. Nach dem Aufruf um 15:19:01 meldete der Beobachter um
16:02:01 den Exit 0 nach 2579 s. Der Abbau der zugehörigen Compose-Projekte wurde geprüft.
Zwischen zwei Docker-Abfragen war ein kurzlebiger Container bereits abgebaut. Die zusätzliche
Prüfung der verbleibenden Container bestätigte seinen Abbau. Es gab keinen Timeout oder OOM-Kill.

Die Laufkennung für `durchstichTest` ist `openiam-durchstich-713736-7444`. Alle 470 Fälle bestanden.
Die sortierte Fallliste `e304close.json` hat den SHA-256-Wert
`e59444419a018d76ee5d743f92740563986950d456ac6870382d3af6157c0241`.
Gleichzeitig liefen am Start Prüfungen zu 562 und 699, darunter zwei Embedded-Aufrufe zu 699,
und extern ein Gate-Lauf von `a-check`. Später liefen parallel die Gates von 304 sowie weitere
Prüfungen von 699. Die Änderungen der gleichzeitig laufenden Make-Aufrufe sind in
`e304close.monitor` erfasst. Der Tabellenwert zum Speicher ist jeweils das Maximum der
aufgezeichneten Einzelwerte, die Zeiten sind Summen über die erfassten Instanzen.

| Prozess bzw. Dienst | Spitze in Byte | CPU-Zeit in s | Drosselung in s |
|---|---:|---:|---:|
| Gradle-Scope | 3.554.783.232 | 1563,065 | 135,468 |
| PostgreSQL | 1.073.754.112 | 770,650 | 0,100 |
| Archivinstanzen | 113.152.000 | 693,610 | 12,340 |

## Keycloak

`make keycloak-e2e-embedded` folgte von 16:02:04 bis 16:05:56, Wartezeit 0,639 s, Dauer 232 s, Exit 0.
Die gemeinsame Buchung von 7,5 GiB bei 15.074.443.264 Byte verfügbar nach Reserve umfasste den
Gradle-Scope mit 300 Prozent CPU und 4 GiB, PostgreSQL mit 200 Prozent und 1 GiB, zwei Archivplätze
mit je 100 Prozent und 512 MiB und Keycloak mit 200 Prozent und 1,5 GiB. Während des Starts liefen
parallel zwei Embedded-Prüfungen und der PostgreSQL-Integrationstest mit Stempelprüfung zu 699.
Der Beobachter bestätigte den Abbau der zugehörigen Compose-Projekte. Kein Timeout und kein OOM-Kill.

| Prozess bzw. Dienst | Spitze in Byte | CPU-Zeit in s | Drosselung in s |
|---|---:|---:|---:|
| Gradle-Scope | 1.048.109.056 | 180,318 | 5,175 |
| PostgreSQL | 140.357.632 | 14,574 | 0,000 |
| Archivinstanzen | 102.158.336 | 5,648 | 0,024 |
| Keycloak | 1.167.683.584 | 161,943 | 67,965 |
| Vorbereitungsaufrufe von Keycloak | 36.057.088 | 0,829 | 0,002 |

`keycloakTest` mit der Laufkennung `openiam-keycloak-2383962-12757` meldete 14 bestandene Fälle.
`ganzerWegTest` mit der Laufkennung `openiam-keycloak-2446006-3236` meldete einen bestandenen Fall.
Die sortierte Fallliste `k304close.json` hat den SHA-256-Wert
`63d3d3d719ad82d0f9654809cf373a217b43de2ad129537c274ccfee72c3130f`.

## Ergebnis

Alle 485 Fälle aus 92 JUnit-Berichten bestanden. Es gab weder Überspringen noch Fehler oder Fehlschläge.
Alle drei `lauf.tsv` tragen `sauber ja`, `exit 0`, `gradle-9.9.3-bin`, den Lieferkopf
`8c6d855eca7d4f68b2701ccfc7def1be6aca660f` und das Artefakt
`sha256:d0f635404e20bdc30aaf55ff37973419c3c308da28cf21a665d0c8aa8fcd246c`.

Die bytegleichen Kopien der drei Nachweise und aller JUnit-Dateien liegen unter
`/tmp/304-closure.S1waTj0h/embedded/`. `checksums.txt` im übergeordneten Verzeichnis wurde
gegen alle 95 Dateien geprüft. Die gemeinsame Buchung wurde freigegeben. Der zusätzliche
Arbeitsbaum wurde nach erneutem Inhaltsvergleich und Sauberkeitsprüfung ohne Zwang entfernt.
Der Zweig `abschluss-304` bleibt erhalten. Der Lieferbaum blieb sauber auf dem geprüften Kopf.

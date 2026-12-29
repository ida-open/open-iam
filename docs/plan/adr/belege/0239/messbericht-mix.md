# Embedded und Keycloak auf demselben Rechner

**Ergebnis.** Auf dem geprüften Rechner bestand das gemischte Paar die Start-, Isolations- und Abbruchproben.
Alle sechs vollständigen Läufe lieferten je Target dieselben Fälle und Ergebnisse. Die beiden gezielten
Abbrüche zählen ausschließlich als Störproben. Die Freigabe setzt die Profile und den kontrollierten
Start- und Abbruchpfad der [Paarprobe](README.md) voraus.

Am 29.12.2026 liefen `make e2e-embedded` und `make keycloak-e2e-embedded` in zwei getrennten Arbeitsbäumen
am Commit `b0eb2d31ff1daabf799b804b5c6d5111ae707946`. Der Versuchsleiter sah 20 logische CPUs und
33.362.550.784 Bytes physischen RAM. Nach Abzug von 200 % CPU und 2 GiB Hostreserve blieben 1.800 % CPU
und 31.215.067.136 Bytes. Die beiden Profile reservierten zusammen 1.800 % CPU und 12,5 GiB RAM.

## Zeitfenster und Fallvergleich

Der Embedded-Lauf begann um 05:56:35 Uhr neben einem laufenden Embedded-Test des Arbeitsbaums 739.
Beide reservierten je 900 % und 6 GiB. Der Treiber startete Keycloak erst nach dem Ende dieses Fremdlaufs,
der Freigabe seines Platzes und einer erneuten Budgetprüfung um 05:59:27 Uhr.
Der erste gemeinsam beobachtete Scope-Zeitpunkt war 05:59:31 Uhr. Die Einlaufphase zählt allein zur
Embedded-Laufzeit. Für die Wiederholung der Messreihe verlangt der ausgelieferte Treiber einen freien Host.
Der Fremdlauf `make test` im Arbeitsbaum 736 begann um 06:07:04 Uhr nach dem Ende von Keycloak um 06:05:39 Uhr.
Er liegt außerhalb des gemessenen gemischten Paarfensters.
Der Arbeitsbaum 736 führte außerdem von 06:16:37 bis 06:19:30 Uhr `make gates` aus.
Das betraf nur die Embedded-Nachlaufphase.

Im gemessenen Versuch verglich der Treiber die Ressourcen beider Seiten selbst. Ab Wiederholung der seriellen
Embedded-Kontrolle begleitete ein eigener Beobachter die Prüfung von Ports, Mounts und Netzen.
Um 06:18:05–06:18:11 Uhr lief eine Gegenprobe außerhalb des gemischten Paarfensters.
In einer getrennten Reservierungsablage lag nach Ende des Besitzers noch der Embedded-Platz. Ein PostgreSQL-Dienst
mit 200 % CPU und 1 GiB blieb aktiv. Der Beobachter zählte einen Container, ein Netz und ein Volume. Die neue
Startprüfung wies Keycloak trotz rechnerisch passendem Restbudget ab. Nach dem Abbau per `down -v`, der Prüfung aller
drei Objektarten und dem Entfernen der Reservierung ließ sie Keycloak zu. Die Gegenprobe verwendete den überarbeiteten
Reservierungscode. Der bereits gestartete Messlauf nutzte die ursprünglichen Budgetdateien.

| Lauf | Scope-Start (MEZ) | Ende (MEZ) | Gesamtdauer (s) | Ergebnis |
|---|---|---|---:|---|
| Embedded im Paar | 05:56:38 | 06:22:49 | 1574 | 392 Fälle, Exit 0 |
| Keycloak im Paar | 05:59:31 | 06:05:39 | 372 | 15 Fälle, Exit 0 |
| Serielle Kontrolle Keycloak | 06:22:55 | 06:25:39 | 167 | 15 Fälle, Exit 0 |
| Serielle Kontrolle Embedded | 06:27:17 | 06:49:08 | 1314 | 392 Fälle, Exit 0 |
| Keycloak bei Abbruch von Embedded | 06:51:54 | 06:55:02 | 190 | 15 Fälle, Exit 0 |
| Abbruch Embedded | 06:51:54 | 06:53:09 | 77 | Exit −2 |
| Embedded bei Abbruch von Keycloak | 06:55:05 | 07:19:43 | 1481 | 392 Fälle, Exit 0 |
| Abbruch Keycloak | 06:55:05 | 06:56:15 | 73 | Exit −2 |

Die Zeiten belegen ausschließlich die Überlappung. Das gemischte Paar überlappte sich für 368 Sekunden.
Beim Abbruch von Embedded um 06:53:04 Uhr baute der Treiber um 06:53:08 Uhr zwei eigene Archivprojekte ab.
Keycloak lief nach dem Exit von Embedded noch 113 Sekunden weiter. Die 15 Fälle stimmen mit der Kontrolle überein.
Keycloak erhielt um 06:56:11 Uhr das Abbruchsignal und endete vier Sekunden später mit Exit −2.
Embedded lief weitere 1.408 Sekunden bis Exit 0. Alle 392 Fälle stimmen mit der Kontrolle überein.
Die Abbruchpaare überlappten sich bis zum jeweiligen Partnerende 75 und 70 Sekunden.

Während der seriellen Embedded-Kontrolle liefen von 06:46:41 bis 06:47:18 Uhr begrenzte `make docs-check-host`-Aufrufe
in den Bäumen 736, 739, 446, 777 und im Nachweisbaum. In dieser Zeit lief kein weiterer E2E-Test.
Nach dem ersten gezielten Abbruch der Wiederholung liefen von 06:53:27 bis 06:54:32 Uhr in 736, 739 und 446
jeweils `make stempel-check` mit Testvoraussetzung (1 GiB, 200 % CPU). Diese Fremdprüfungen liefen ins Zeitlimit.
Nach dem zweiten Abbruch begann um 06:56:28 Uhr `make test spec-abdeckung stempel-check` mit je 300 % CPU in 736,
739 und 446 (3, 4 bzw. 4 GiB). Später folgten Gegenproben in 736, 739 und 446 sowie Gates im Nachweisbaum,
in 736 und 739. Alle diese Prüfungen lagen außerhalb der gemischten Paarüberlappung.

Die Gesamtdauer beginnt beim Aufruf. Die Überlappung zählt ab der ersten gemeinsamen Scope-Beobachtung.
Beim ersten seriellen Embedded-Versuch am 29.12. verschwand um 06:26:19 Uhr ein regulär abgebautes Archiv-Fixture
zwischen zwei Docker-Abfragen. Der Treiber brach den Lauf ab (Exit −2 um 06:26:23 Uhr) und räumte die Projekte auf.
Die Rohdaten dieses verworfenen Versuchs bleiben lokal erhalten. Er zählt weder als Kontrolle noch als Abbruchprobe.

Um 06:27:14 Uhr begann die Wiederholung am selben Liefercommit mit denselben Profilen. Der korrigierte Treiber liest
Containerdaten mit einer einzigen Abfrage. Bei einem Fehler prüft er, ob der Container bereits verschwunden ist.
Die Startkontrollen wurden mit dieser Fassung nachgeholt. Paar und serielle Keycloak-Kontrolle stammen aus `data.log`,
die wiederholte Embedded-Kontrolle aus `repeat.log`. Beide Kontrolllisten stimmen byteweise mit der jeweiligen
Liste aus dem Paarlauf überein.

Beim verworfenen Abbruchpaar um 06:50:27 Uhr blieben zwei Archivprojekte zurück. Der Treiber beendete auch den Partner.
Der Versuchsleiter entfernte die beiden Projekte einzeln per Compose `down -v`, prüfte sieben Testprojekte und
archivierte anschließend die verwaiste Reservierung. Der Fehlversuch bleibt in `repeat.log` dokumentiert.

Die Wiederholung beider Abbruchrichtungen begann um 06:51:51 Uhr mit eigenem Beobachter und `interrupts.log`.
Für diese Probe baut der Treiber verwaiste Archivprojekte nach dem kontrollierten Abbruch gezielt ab. Der Nachweis
gilt für diesen kontrollierten Abbruchpfad. Beide Wiederholungen bestanden.
Die ausgelieferte Probe prüft zusätzlich die frische Laufkennung und das exakte Compose-Projektlabel vor dem Abbau zusammen.

Die beiden seriellen Kontrollen liefen nach dem Paar. Jede Kontrolle liefert die sortierte Fallliste
ihres Targets mit Task, Klasse, Fall und Status. Für Keycloak gehören 14 Fälle aus `keycloakTest`
und einer aus `ganzerWegTest` zusammen. Beide Tasks haben ihr eigenes Compose-Projekt.

| Kontrolllauf | Fälle | SHA-256 der sortierten JSON-Fallliste |
|---|---:|---|
| Embedded | 392 | `097e49672025c6ce71feb622c9aa3e034aa5731f06bfbdf76d3524b5e71e8140` |
| Keycloak | 15 | `63d3d3d719ad82d0f9654809cf373a217b43de2ad129537c274ccfee72c3130f` |

## Isolation und Verbrauch

Der Treiber erfasste veröffentlichte Ports, Netzkennungen und beschreibbare Mounts.
Der Treiber prüfte beim Abbruch laufende PostgreSQL- und Archivdienste auf beiden Seiten sowie Keycloak.
Die Dienste liegen in eigenen Kontrollgruppen außerhalb des Gradle-Scopes.
Die Tabelle fasst je Lauf und Dienst die letzten beobachteten Zählerstände
aus `memory.peak`, `cpu.stat` und `memory.events` vor dem Abbau zusammen.
Zwischen der letzten Stichprobe und dem Abbau können Zähler weiter steigen.
Kurzlebige Dienste können zwischen zwei Stichproben liegen.

| Lauf | Dienst | Instanzen | Höchster Peak (Bytes) | CPU-Drosselung gesamt (µs) | OOM-Kills |
|---|---|---:|---:|---:|---:|
| epair | Archiv | 37 | 112377856 | 8467870 | 0 |
| epair | PostgreSQL | 1 | 1073750016 | 1376241 | 0 |
| epair | Gradle-Scope | 1 | 3106725888 | 124738818 | 0 |
| kpair | Archiv | 3 | 98222080 | 24788 | 0 |
| kpair | Keycloak | 2 | 1065938944 | 78387817 | 0 |
| kpair | Keytool | 1 | 19120128 | 0 | 0 |
| kpair | PostgreSQL | 2 | 143536128 | 0 | 0 |
| kpair | Gradle-Scope | 1 | 3055878144 | 118888729 | 0 |
| kcontrol | Archiv | 3 | 97927168 | 34922 | 0 |
| kcontrol | Keycloak | 2 | 1006059520 | 61954052 | 0 |
| kcontrol | Keytool | 1 | 20910080 | 0 | 0 |
| kcontrol | PostgreSQL | 2 | 139628544 | 0 | 0 |
| kcontrol | Gradle-Scope | 1 | 1043476480 | 5079866 | 0 |
| econtrol | Archiv | 37 | 115027968 | 6801269 | 0 |
| econtrol | PostgreSQL | 1 | 1073750016 | 128702 | 0 |
| econtrol | Gradle-Scope | 1 | 1026691072 | 9052519 | 0 |
| ksurvivor | Archiv | 3 | 97566720 | 21894 | 0 |
| ksurvivor | Keycloak | 2 | 972763136 | 77293778 | 0 |
| ksurvivor | Keytool | 1 | 44498944 | 43030 | 0 |
| ksurvivor | PostgreSQL | 2 | 140918784 | 0 | 0 |
| ksurvivor | Gradle-Scope | 1 | 828878848 | 5342755 | 0 |
| eabort | Archiv | 5 | 97955840 | 54591 | 0 |
| eabort | PostgreSQL | 1 | 246857728 | 0 | 0 |
| eabort | Gradle-Scope | 1 | 788791296 | 3258820 | 0 |
| esurvivor | Archiv | 37 | 102535168 | 9515594 | 0 |
| esurvivor | PostgreSQL | 1 | 1073750016 | 55378 | 0 |
| esurvivor | Gradle-Scope | 1 | 1010569216 | 5512711 | 0 |
| kabort | Archiv | 1 | 97845248 | 10227 | 0 |
| kabort | Keycloak | 1 | 1024688128 | 31542145 | 0 |
| kabort | PostgreSQL | 1 | 96751616 | 0 | 0 |
| kabort | Gradle-Scope | 1 | 746262528 | 2255148 | 0 |

## Startkontrollen und Auswertung

Die wiederholten Budgetkontrollen in `budget-final.log` bestanden. Im Rennen um den letzten Platz startete
genau ein Teilnehmer. Die Proben für CPU, RAM, Dienstgrenzen, freie Kapazität und fehlende Limits griffen.
Die Gegenproben mit simulierten Docker-Antworten prüften fremde Kennungen, fehlerhaften Abbau, Restobjekte
und den zweiten Abschlussaufruf. Alle drei Varianten bestanden.
Der Labelvergleich trennte am letzten Gleichheitszeichen.

Die Auswertung `verified` vereint die acht ausgewählten Läufe aus den drei Rohprotokollen.
`beleg.py` endete mit Exit 0. Die lokale Ausgabe liegt in `verified-beleg.txt` unter `/tmp/adr239-mixed-proof`.
Beide Begleitbeobachter endeten mit Exit 0. Auf dem Nachweisstand `c5f0ddbe7` bestand `make gates` mit Exit 0.

## Zusammenstellung der geprüften Rohdaten

Für die Auswertung sind die folgenden Gruppen in dieser Reihenfolge vollständig in die gemeinsame
Treiberdatei `verified.log` eingegangen. Die ersten drei Gruppen waren vor dem Docker-Abfragefehler beendet.
Der Fehler betraf das Fixture der anschließenden Embedded-Kontrolle. Der spätere Abbaufehler betraf das erste
Abbruchpaar. Die bereits beendeten Gruppen hatten ihre Ressourcen freigegeben. Liefercommit, Host und Profile
blieben über beide Wiederholungen gleich.

| Quelle | Übernommene Gruppen | Verworfen |
|---|---|---|
| `data.log` | `epair,kpair`, danach `kcontrol` | Erste unvollständige Kontrolle `econtrol` |
| `repeat.log` | `econtrol` | Erstes Abbruchpaar `ksurvivor,eabort` samt doppeltem Laufende |
| `interrupts.log` | `ksurvivor,eabort`, danach `esurvivor,kabort` | Keine Gruppe |

Je Gruppe alle zugehörigen Protokollzeilen einschließlich der Abbruchmarker in Originalreihenfolge übernehmen.
Aus den zugehörigen Ausgabeordnern die sechs vollständigen JSON-Falllisten unter ihrem Laufnamen nach
`verified/` kopieren. Für die beiden gezielten Abbrüche gibt es ausschließlich Protokoll- und Messdaten.
Mit dem Modulpfad aus der [Anleitung](README.md) die Auswertung als `beleg.py verified mix` starten.

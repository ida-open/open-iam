# Belege zu ADR-0023

| Probe | Verzeichnis | Images |
|---|---|---|
| Serialisierung der Audit-Appends am Kettenkopf (Lauf vom 2026-11-30, vorläufig) | `audit-kette-pg19/` | `postgres:19-alpine@sha256:cac45fb483caee3668946088a1c0532db89d5285c28dbfeac889b4068296e06f` |
| Latenzen von Lesen, Mutation und Berechtigungsabfragen mit 1.000.000 Objekten (Lauf vom 2026-12-01) | `latenz-kotlin-pg19/` | `postgres:19-alpine@sha256:cac45fb483caee3668946088a1c0532db89d5285c28dbfeac889b4068296e06f`, `maven:3.10.2-eclipse-temurin-21@sha256:61c60c5067000064367b5d0160e8be2f1b52c2b184237971d0503b21fe4b0af7`, `eclipse-temurin@sha256:d77e090ae1f6970c047b443c6f0a6c1358b0426d44432bb5a7753408cd43de0d` (21.0.13.1+2) |
| Neuberechnungsauftrag mit einem und zwei Workern (Lauf vom 2026-12-01) | `neuberechnung-kotlin-pg19/` | `postgres:19-alpine@sha256:cac45fb483caee3668946088a1c0532db89d5285c28dbfeac889b4068296e06f`, `maven:3.10.2-eclipse-temurin-21@sha256:61c60c5067000064367b5d0160e8be2f1b52c2b184237971d0503b21fe4b0af7`, `eclipse-temurin@sha256:d77e090ae1f6970c047b443c6f0a6c1358b0426d44432bb5a7753408cd43de0d` (21.0.13.1+2) |
| Skalierung der Neuberechnung des Frameworks mit einem und zwei Worker-Replikaten (Lauf vom 2026-12-01) | `skalierung-slice-043/` | `postgres:19-alpine@sha256:cac45fb483caee3668946088a1c0532db89d5285c28dbfeac889b4068296e06f`, `eclipse-temurin@sha256:d77e090ae1f6970c047b443c6f0a6c1358b0426d44432bb5a7753408cd43de0d` (21.0.13.1+2) |

Die ersten beiden Proben messen ohne Driving Ports, die dritte über eigene HTTP-Ports des Prototyps; Schema,
Anweisungen und Code dieser Proben sind keine Vorlage für das Framework. Die vierte misst den Code des Frameworks
selbst.

## Serialisierung am Kettenkopf (`audit-kette-pg19/`)

Gemessen ist mit reinem SQL. Aufruf: `bash docs/plan/adr/belege/0023/audit-kette-pg19/lauf.sh [protokolldatei]`; er
braucht Docker Compose, dauert rund 25 Minuten und überschreibt ohne Angabe
[`protokoll/messlauf.txt`](audit-kette-pg19/protokoll/messlauf.txt). Beim Ablegen geändert: allein die Aufrufzeile im
Kopf von `lauf.sh`; dieses `README.md` ersetzt das der Probe. Was die Ausgabe zeigt und was nicht, steht im
[Messbericht](messbericht-slice-001-stufe-1.md).

### Dateien in `audit-kette-pg19/`

| Datei | Inhalt |
|---|---|
| `compose.yaml` | Datenbank (3 vCPU, 4 GB) und Lastgenerator (1 vCPU, 1 GB) im internen Netz |
| `schema.sql` | Objekte (100000 zu je 10 Attributen), Rechtezähler, Kettenkopf, Ereignisse, Outbox |
| `mutation.sql` | eine Mutationstransaktion für `pgbench` |
| `lesen.sql` | Lesen eines Objekts |
| `pruefen.sql` | Prüfung der Kette |
| `messen.sh` | Messreihen und Gegenproben im Container |
| `lauf.sh` | Auf- und Abbau der Umgebung |

### Was eine Transaktion tut

1. Rechtezähler: geteilt gesperrt (`geteilt`) oder erhöht (`exklusiv`).
2. Objekt lesen; Rechenzeit je Auftrag als Pause des Lastgenerators (er verbraucht dabei keine CPU).
3. Objekt mit Version schreiben, Outbox-Zeile einfügen.
4. Kettenkopf sperren, Ereignis mit Vorgänger-Hash und SHA-256 einfügen, Kettenkopf fortschreiben, Commit.

Jede Anweisung ist ein eigener Umlauf zwischen Lastgenerator und Datenbank.

### Messgrößen

| Name im Protokoll | Spanne |
|---|---|
| `warten` | Sperre am Kettenkopf angefragt bis erhalten |
| `halten_bis_commit` | erhalten bis vor dem Commit |
| `commit` | vor dem Commit bis zur nächsten Anweisung danach, einschließlich eines Umlaufs |
| `seriell` | erhalten bis nach dem Commit; um höchstens einen Umlauf länger als die Sperrdauer |

Die Zeitpunkte entstehen am Datenbankserver. Die Läufe, die sie schreiben, führen nach dem Commit eine Anweisung
mehr aus; Durchsatz und Beschleunigung stammen deshalb aus Läufen ohne Messzeilen.

## Neuberechnungsauftrag (`neuberechnung-kotlin-pg19/`)

Ein Wegwerf-Prototyp in Kotlin: zwei Worker als eigene JVMs, je Auftrag Übernahme, Auswertung, schreibende Transaktion
mit Prüfung auf eigene Vorteile und Audit-Kette, Abschluss. Was er nachbildet und was nicht, und was die Ausgaben
zeigen, steht im [Messbericht](messbericht-slice-001.md).

Aufruf, aus diesem Unterverzeichnis: `bash lauf.sh <plandatei> <protokolldatei>`. Er braucht Docker Compose, für Images
und Abhängigkeiten das Netz und die Kerne 0, 2, 4 und 6 (änderbar über `KERNE` und `KERN_STEUERUNG`). Gebaut wird in
einem temporären Verzeichnis; `MAVEN_ABLAGE` hält die Abhängigkeiten über Läufe hinweg. Die Hauptreihe
(`plan-hauptreihe.txt`) dauert rund 45 Minuten, die Stufen (`plan-stufen.txt`) rund 20, der Nachtrag rund 4. Nicht
abgelegt sind die Protokolle der kurzen Probeläufe und die Bauausgaben.

**Zwei Stände.** Hauptreihe, Stufen und Nachtrag liefen mit dem Stand aus Commit `1762d32`, bis auf je einen danach
berichtigten Kommentar in `Modell.kt` und `Worker.kt`; die Gegenprobe in `Steuerung.kt` kam nach der Hauptreihe dazu.
Für die Bündelung (Lauf `buendel`) sind `Modell.kt`, `Worker.kt`, `Steuerung.kt` und `schema.sql` erweitert: Bündel und
Fäden als Planspalten, ohne Angabe je 1. Die älteren Pläne laufen auch mit diesem Stand; dass sie dieselben Zahlen
liefern, ist nicht wiederholt. Beim Ablegen des erweiterten Stands geändert: nichts.

| Datei | Inhalt |
|---|---|
| `compose.yaml` | Datenbank und zwei Worker auf denselben 3 vCPU, Steuerung auf eigenem Kern, internes Netz |
| `schema.sql` | Bestand, Aufträge, offene Urheber, Rechtezähler, Kette, Messwerte |
| `src/main/kotlin/` | `Worker.kt` (die Schritte des Auftrags), `Steuerung.kt` (Läufe, Prüfung, Mediane), `Modell.kt` |
| `pom.xml` | Bau mit festen Versionen |
| `lauf.sh` | Bau, Auf- und Abbau der Umgebung |
| `plan-probe.txt` | kurzer Lauf zur Prüfung des Aufbaus |
| `plan-hauptreihe.txt` | 10000 Aufträge, ein und zwei Worker, je fünf Läufe, ein Plan für beide Wertklassen |
| `plan-stufen.txt` | Variation der Arbeit außen und innen und der Alternativen, weniger Aufträge, je drei Läufe; Gegenprobe |
| `plan-nachtrag.txt` | zwei weitere Stufen mit 10 ms Rechenlast außen |
| `plan-buendel.txt` | 10 Aufträge je Commit der Übernahme, Abschluss im Schreiben, 1, 4 und 8 Fäden, je fünf Läufe |
| `plan-buendel-gegenprobe.txt` | Übernahme ohne Festschreiben vor der Verarbeitung; der Lauf muss scheitern |
| [`protokoll/hauptreihe.txt`](neuberechnung-kotlin-pg19/protokoll/hauptreihe.txt) | Ausgabe der Hauptreihe |
| [`protokoll/stufen.txt`](neuberechnung-kotlin-pg19/protokoll/stufen.txt) | Ausgabe der Stufen und der Gegenprobe |
| [`protokoll/nachtrag.txt`](neuberechnung-kotlin-pg19/protokoll/nachtrag.txt) | Ausgabe des Nachtrags |
| [`protokoll/buendel.txt`](neuberechnung-kotlin-pg19/protokoll/buendel.txt) | Ausgabe des gebündelten Zuschnitts |
| [`protokoll/buendel-gegenprobe.txt`](neuberechnung-kotlin-pg19/protokoll/buendel-gegenprobe.txt) | Gegenprobe: `unsichtbar=10`, `FEHL` |

## Latenzen im Lastprofil (`latenz-kotlin-pg19/`)

Ein Wegwerf-Prototyp in Kotlin: eine Anwendung mit HTTP-Ports (Objekt anlegen, lesen, ändern; Relation; Principal;
Einzelentscheidung, Stapel, Objekt- und Identitätenliste), Policy aus der Datenhaltung, Prüfung auf eigene Vorteile,
Rechtezähler, Outbox und Audit-Kette; ein Lastgenerator, der den Bestand über die Ports lädt, das Lastprofil offen
getaktet fährt und die Abfragen misst. Was er nachbildet und was nicht, und was die Ausgaben zeigen, steht im
[Messbericht](messbericht-slice-036.md).

Aufruf, aus diesem Unterverzeichnis: `bash lauf.sh <protokolldatei> <phase>...`, etwa
`bash lauf.sh protokoll/hauptlauf.txt laden:16 lauf:relevant:relevant:900:120 lauf:nicht:nicht:900:120 abfragen:600:60`.
Er braucht Docker Compose, für Images und Abhängigkeiten das Netz und die Kerne 0 bis 3 (änderbar über `KERNE` und
`KERN_LAST`). `OBJEKTE` setzt den Bestand (Vorgabe 1.000.000), `PROJEKT` und `BEHALTEN=1` setzen eine stehende
Umgebung fort bzw. lassen sie stehen. Der Hauptlauf dauert rund 85 Minuten, davon 39 für das Laden. Nicht abgelegt sind
die Protokolle der Probeläufe mit 20.000 Objekten und die Bauausgaben. Beim Ablegen geändert: nichts.

**Zwei Stände.** Der Hauptlauf lief mit dem ersten Stand: Policy-Entscheidung vor der ändernden Transaktion, ohne
`commandId` beim Ändern, ohne Versionshistorie. Die Nachmessung lief mit dem abgelegten Stand auf dem stehenden
Bestand des Hauptlaufs (`PROJEKT=s036-haupt`); die Tabelle `objekt_historie` ist dafür von Hand in der stehenden
Datenbank angelegt, wie `schema.sql` sie jetzt führt. Aufruf der Nachmessung mit `PROJEKT=s036-haupt` und den Phasen
`lauf:relevant-2:relevant:900:120`, `lauf:nicht-2:nicht:900:120` und `abfragen:900:120`.

| Datei | Inhalt |
|---|---|
| `compose.yaml` | Datenbank und Anwendung auf denselben 3 vCPU, Lastgenerator auf eigenem Kern, internes Netz |
| `schema.sql` | leere Tabellen bis auf Mandant, Rechtezähler und Kettenkopf |
| `src/main/kotlin/` | `Anwendung.kt` (Ports, Policy, Prüfung, Kette), `Last.kt` (Lader, Profil, Abfragen), `Bestand.kt`, `Werkzeug.kt`, `Haupt.kt` |
| `pom.xml` | Bau mit festen Versionen |
| `lauf.sh` | Bau, Schlüsselpaar der Token, Auf- und Abbau der Umgebung |
| [`protokoll/hauptlauf.txt`](latenz-kotlin-pg19/protokoll/hauptlauf.txt) | Ausgabe des Hauptlaufs: Laden, zwei Läufe, Abfragen (erster Stand) |
| [`protokoll/nachmessung.txt`](latenz-kotlin-pg19/protokoll/nachmessung.txt) | Ausgabe der Nachmessung: zwei Läufe, Abfragen (abgelegter Stand) |

## Skalierung der Neuberechnung (`skalierung-slice-043/`)

Gemessen ist der Code des Frameworks über die `Basiskomposition` der Referenzanwendung, kein Prototyp. Der Messaufbau
liegt nicht hier, sondern im Repository: `referenzanwendung/src/messung/` (Replikat, Steuerung, Prüfung),
`referenzanwendung/compose-messung.yaml` und `tools/repo/skalierungsmessung.sh`. Aufruf: `make skalierungsmessung`,
Umfang über `PROTOKOLL`, `AUFTRAEGE`, `LAEUFE` und `VARIANTEN`; er braucht Docker, für fehlende Images das Netz und die
Kerne 1 bis 4 (änderbar über `MESSUNG_KERNE` und `MESSUNG_KERN_STEUERUNG`). Was die Ausgaben zeigen und was nicht,
steht im [Messbericht](messbericht-slice-043.md). Nicht abgelegt sind die Zeitpunkte der einzelnen Transaktionen; das
Protokoll führt ihre Perzentile je Lauf.

**Herkunft.** Jedes Protokoll nennt in der Zeile `COMMIT` den Commit, auf dem es lief. Die Commits liegen auf keinem
Zweig mehr, weil der Zweig danach auf `main` umgesetzt wurde. Auflösbar ist die Basis auf `main`, auf der der
Messaufbau lief:

| Protokoll | Commit im Protokoll | Basis auf `main` | Stand des Messaufbaus gegenüber dem abgelegten |
|---|---|---|---|
| `probe.txt`, `hauptlauf.txt` | `6d93f67` | `4717a74` | Prüfung ohne `governance`, Gegenprobe mit 7 Fällen ohne Zuordnung, Skript mit `set +e` |
| `nachmessung.txt` | `287daa5` | `b5c7d7b` | wie Hauptlauf |
| `probe-nach-review-abbruch.txt` | `ff9f9b9` | `238388c` | ein Fall der Gegenprobe ungültig; der Lauf endet mit Exit 2 |
| `probe-nach-review.txt` | `cfee4c9` | `238388c` | der abgelegte Messaufbau |

Die Protokolle sind abgelegt, wie sie liefen; geändert hat sich danach allein der Messaufbau im Repository, wie die
letzte Spalte sagt. `probe-nach-review.txt` lief neben der Verifikation eines anderen Slice mit Docker; ihre Zeiten
sind kein Messwert.

| Datei | Inhalt |
|---|---|
| [`protokoll/probe.txt`](skalierung-slice-043/protokoll/probe.txt) | Probe: 1000 Aufträge, je Konfiguration ein Lauf, beide Verbindungsquellen |
| [`protokoll/hauptlauf.txt`](skalierung-slice-043/protokoll/hauptlauf.txt) | 10.000 Aufträge, ein und zwei Replikate abwechselnd, je fünf Läufe, beide Verbindungsquellen; Gegenprobe; Auswertung |
| [`protokoll/nachmessung.txt`](skalierung-slice-043/protokoll/nachmessung.txt) | dasselbe nach dem Rebase auf `slice-042`, allein mit Vorrat |
| [`protokoll/probe-nach-review-abbruch.txt`](skalierung-slice-043/protokoll/probe-nach-review-abbruch.txt) | erster Versuch der Probe nach dem Review, abgebrochen in der Gegenprobe |
| [`protokoll/probe-nach-review.txt`](skalierung-slice-043/protokoll/probe-nach-review.txt) | Probe nach dem Review: 1000 Aufträge, beide Verbindungsquellen, Gegenprobe 14 von 14 |

## Skalierung mit Rechtezähler

[Messbericht Slice 049](messbericht-slice-049.md) dokumentiert das vollständige Raster aus fünf Paaren
für beide Bestände, die Messgrenze und den Betreiberentscheid. Die
[Protokolle und Rohdaten](skalierung-slice-049/README.md) enthalten den Stand für beide Sperrmodi
und den Nachweis der realen Regelpaket-Ladeprüfung.

## Zeitzerlegung des parallelisierbaren Neuberechnungsbestands

Der [Messbericht zu Slice 274](messbericht-slice-274.md) wertet die bereits veröffentlichten A-Rohdaten aus.
[Auswertung und Gegenprobe](skalierung-slice-274/README.md) halten Prüfsummen, Rechenweg und Zeitgrenzen fest.

## Diagnosemarken der Neuberechnung

Der [Messbericht zu Slice 275](messbericht-slice-275.md) zeigt den kurzen Aus/An-Vergleich und die
kontrollierte PostgreSQL-Sperrprobe. Die [Rohbelege](skalierung-slice-275/README.md) halten Images,
Messfenster, JFR-Daten, Sperrsicht und Gegenproben mit Prüfsummen fest.

## Schlüsselhistorie beim Paketladen

Der [Messbericht zu Slice 276](messbericht-slice-276.md) dokumentiert die PostgreSQL-Gegenprobe,
die Versionen der tatsächlich gespeicherten Signaturen und den kurzen Zeitvergleich für den Referenzladepfad.

## Skalierung mit Archiv und gemeinsamer Verwahrung für Identity

Der [Messbericht zu Slice 564](messbericht-slice-564.md) dokumentiert fünf Paare je Profil, die gemeinsame
Verwahrung in den A-Prozessen, die Gegenproben und die zusätzliche PostgreSQL-Instanz für das Archiv.

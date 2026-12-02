# Messbericht slice-043: Skalierung der Neuberechnung mit einem und zwei Worker-Replikaten

Beleg zu
[`slice-043`](../../../planning/done/wave-010-durchstich/slice-043-skalierungsmessung-der-neuberechnung.md).
Gemessen ist
der Code des Frameworks aus `slice-040` über die `Basiskomposition` der Referenzanwendung, kein Prototyp: Bestand über
die Driving Ports, dauerhafte Warteschlange, `RecalculationWorker` in Grundeinstellung, Audit-Kette aktiv. Die Messung
ist keine des Release-Gates (`SPEC-203`, `wave-008-release`); sie läuft auf einem anderen Rechner als dem CI-Runner aus
`SPEC-188`, und der Rechtezähler fehlt (§10). Der Bericht schlägt die Folge vor; entscheiden muss der Mensch.

**Datum:** 2026-12-01.
**Beleg:** [`docs/plan/adr/belege/0023/`](README.md), Unterverzeichnis `skalierung-slice-043/`.
**Protokolle:** [`probe.txt`](skalierung-slice-043/protokoll/probe.txt) (1000 Aufträge, je ein Lauf),
[`hauptlauf.txt`](skalierung-slice-043/protokoll/hauptlauf.txt) (10.000 Aufträge, je fünf Läufe),
[`nachmessung.txt`](skalierung-slice-043/protokoll/nachmessung.txt) (dasselbe nach dem Rebase, Vorrat),
[`probe-nach-review.txt`](skalierung-slice-043/protokoll/probe-nach-review.txt) (1000 Aufträge auf dem Stand nach dem
Review, unter Nebenlast; kein Messwert) und
[`probe-nach-review-abbruch.txt`](skalierung-slice-043/protokoll/probe-nach-review-abbruch.txt) (ihr erster Versuch,
abgebrochen in der Gegenprobe).
**Bezug:** [LH-QA-06](../../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung),
[LH-QA-13](../../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
[ADR-0023](../../0023-audit-aufbewahrung-und-manipulationserkennung.md),
[ADR-0045](../../0045-aenderungen-zu-eigenen-gunsten.md),
[ADR-0063](../../0063-gepinnte-werkzeuge-und-testumgebungen.md); SPEC-004, SPEC-188, SPEC-190, SPEC-203 Nr. 2,
SPEC-386 Nr. 6, SPEC-510 bis SPEC-512. Vergleich: [Messbericht slice-001](messbericht-slice-001.md).

## 1. Ergebnis in Kürze

- **Die Quote von [LH-QA-06](../../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) hält auf
  diesem Rechner für parallelisierbare Aufträge, in beiden gemessenen Verbindungsquellen.** 10.000 Aufträge, ein
  Mandant, Kette aktiv, Worker in Grundeinstellung, je Konfiguration fünf Läufe:
  - Verbindungen aus einem Vorrat: 34,73 s gegen 18,21 s, **Quote 1,91**; alle fünf Paare zwischen 1,88 und 1,94.
  - Eine Verbindung je Transaktion: 216,99 s gegen 106,39 s, **Quote 2,04**; Paare zwischen 2,00 und 2,10.
  - Nachmessung nach dem Rebase auf `slice-042`, Vorrat: 35,44 s gegen 18,37 s, **Quote 1,93**; Paare 1,86 bis 2,01.
- **Ohne Ergebnisabweichung, ohne doppelte wirksame Änderung, ohne Restbestand** in jedem der 20 Läufe des Hauptlaufs
  und der 10 der Nachmessung. Die Gegenprobe dieser Läufe deckte sieben Verfälschungen ab; die erweiterte nach dem
  Review deckt jeden Befund der Prüfung mit einem Fall ab (§7).
- **Beide Replikate arbeiten** (V-4 aus der Verifikation von `slice-040`): 4976 bis 5024 Aufträge je Replikat, in
  Schritten der Übernahme zu 16.
- **Die Kette bindet noch nicht.** Die Sperre am Kettenkopf ist je Auftrag im Median 1,03 ms, im Mittel 1,09 bis
  1,13 ms gehalten (gemessen); das Warten auf sie liegt im Median bei 0,09 ms. Mit zwei Replikaten ist der Kopf 61 %
  der Laufzeit gehalten. Aus dem Mittel folgt eine Obergrenze eines Mandanten von rund 900 Zurückschreibungen je
  Sekunde auf diesem Speicher (§5); zwei Replikate erreichen 549.
- **Die Quote misst Reserve, nicht Durchsatz.** Mit einer Verbindung je Transaktion ist die Quote höher und der
  Durchsatz ein Sechstel: 46 statt 288 Aufträge je Sekunde mit einem Replikat. Woher ein Replikat seine Verbindungen
  nimmt, legt weder die Spezifikation noch die Referenzanwendung fest (§9).
- **Nicht gemessen:** der Lauf mit rechterelevanten Werten (`SPEC-203` Nr. 2 b)); ohne Rechtezähler wäre die Zahl
  irreführend. Und ein Speicher mit längerer Commit-Latenz: Hier bestätigt er einen Commit im Median in 0,6 ms, in
  `slice-001` maß er rund 3 ms. Der Commit liegt in der seriellen Spanne (§5); wie die Quote auf einem langsameren
  Speicher liegt, ist nicht gemessen.

## 2. Messumgebung

| Merkmal | `SPEC-188` | Diese Messung |
|---|---|---|
| Rechner | CI-Runner, 4 vCPU, 16 GB | virtuelle Maschine, 8 vCPU AMD EPYC Genoa, 15,2 GB, Kernel 7.0.0; nicht der CI-Runner |
| Anwendung und Datenbank | teilen 3 vCPU | Datenbank und jedes Replikat per `cpuset` auf den Kernen 1 bis 3 |
| Lastgenerator | eigener Container, 1 vCPU | entfällt; die Steuerung (Bestand, Start, Beobachtung, Prüfung) läuft auf Kern 4 |
| Datenbank | Testdatenbank als Container mit Digest | PostgreSQL 19.0, `postgres:19-alpine` per Digest, 4 GB, `shared_buffers=1GB`, `max_wal_size=4GB` |
| Haltbarkeit | – | `fsync=on`, `synchronous_commit=on`, `full_page_writes=on`, `wal_sync_method=fdatasync`, `read committed` |
| Replikat | – | eigene JVM je Replikat (Temurin 21.0.13.1, Image per Digest), `-Xmx512m`, 1 GB |
| Netz | – | internes Docker-Netz ohne Ausgang und ohne Port am Rechner; Umlauf mit Sperre am freien Kettenkopf p50 0,09 ms |
| Kubernetes | ohne | ohne |

Jede Zuteilung (Image, `cpuset`, Speicher je Container), die Einstellungen der Datenbank, die Rechnerlast vor und nach
jedem Lauf, die Auslastung jedes Kerns während des Laufs und die Zahl fremder Container stehen im Protokoll. Der
Datenträger ist nicht rotierend (beobachtet mit `lsblk`, nicht im Protokoll).

## 3. Was gemessen ist

**Größen nach `SPEC-203` Nr. 2:**

| Punkt | Festlegung | In dieser Messung |
|---|---|---|
| a), b) Datensatz | 10.000 unabhängige, parallelisierbare Aufträge, je ein eigenes Objekt und ein Urheber | 10.000 Identitäten, je ein Auftrag aus ihrer Anlage, Urheber `admin-1`; `display_name` ist nicht rechterelevant |
| b) zweiter Lauf | dieselbe Größe mit rechterelevanten Werten, getrennt ausgewiesen | **entfällt** (§1 des Slice): ohne Rechtezähler serialisiert ein solcher Auftrag an nichts |
| c) Mandanten | einer | einer (`t-messung`) |
| d) Arbeit je Auftrag | die Regel des ausgelieferten Regelpakets | Regel `display_name` aus `anzeigename.json`: `trim(given_name) + " " + trim(family_name)` |
| e) Worker | Grundeinstellung, der Bericht nennt sie | 1 Faden je Replikat (`SPEC-511`), 16 Aufträge je Übernahme (`SPEC-510`), 1 s Wartezeit (`SPEC-512`) |
| Kette | aktiv | `ChainedAuditWriter` über `PostgresAuditLog`, ein Glied je Zurückschreiben |

**Bestand.** Einmal je Aufruf, allein über die Ports der `Basiskomposition`: Regelpaket über `RuleCatalogPort`
(`submit`, `activate`), Identitäten über `ObjectCommandPort.create` mit vier Fäden. Jede Anlage schreibt Objekt,
Historie, Outbox und Kettenglied und legt im selben Commit ihren Auftrag an. Den Mandanten legt die Steuerung über
`TenantRegistry` an wie der Durchstich; einen Driving Port dafür gibt es noch nicht. Danach sind alle 10.000 Aufträge
`PENDING`, und `VACUUM ANALYZE` ist gelaufen. Je Lauf entsteht die Datenbank neu als Kopie dieses Stands
(`CREATE DATABASE ... TEMPLATE`, danach `CHECKPOINT`); jeder Lauf verarbeitet so denselben Datensatz (`SPEC-203` Nr. 1,
Absatz Messbestand). Anders als dort sind die Aufträge vor dem Lauf nicht verarbeitet: Sie sind die Last.

**Ein Lauf.** Jedes Replikat ist eine eigene JVM mit einer `Basiskomposition` und einem `RecalculationWorker` mit den
Werten der Grundeinstellung über dem unveränderten `RecalculationRunner`. Die Replikate starten, bauen ihre Komposition
und warten; die Steuerung gibt den Start für alle zugleich frei, beobachtet alle 250 ms die Zahl der abgeschlossenen
Aufträge, hält die Replikate nach dem letzten an und prüft den Stand. Ein Lauf mit einem und einer mit zwei Replikaten
wechseln sich ab, je fünfmal. **Dauer** ist die Zeit von der ersten Ausleihe einer Verbindung bis zum Commit des
letzten Zurückschreibens, über alle Replikate. Die Replikate starten kalt; die JIT-Übersetzung fällt in die Dauer.

**Verbindungen — offen gelassen, beide gemessen.** Die Referenzanwendung legt nicht fest, woher ein Replikat seine
Verbindungen nimmt; `PostgresUnitOfWork` öffnet je Transaktion eine über den Lieferanten, den die Komposition bekommt.

- `VORRAT`: zwei Verbindungen je Replikat, geöffnet vor dem Start; eine Transaktion leiht eine und gibt sie zurück.
- `JE_TRANSAKTION`: jede Transaktion öffnet eine neue Verbindung, wie der Durchstich die Komposition verdrahtet.

**Zeitmessung.** An der JDBC-Verbindung, am Aufrufer, ohne Änderung am Produkt: Jede Ausleihe einer Verbindung ist eine
Transaktion von `PostgresUnitOfWork`. Die Messung erkennt die Übernahme an `SKIP LOCKED` und das Zurückschreiben an der
Sperre `FROM blf_audit_head ... FOR UPDATE`. Jeder Zeitpunkt schließt einen Umlauf ein.

| Name im Protokoll | Spanne |
|---|---|
| `verbindung` | Verbindung angefordert bis erhalten |
| `uebernahme_tx` | Transaktion der Übernahme, Verbindung erhalten bis nach dem Commit |
| `schreibende_tx` (innerhalb) | Transaktion des Zurückschreibens, Verbindung erhalten bis nach dem Commit |
| `vor_kettenkopf` | davon bis zur Anfrage der Sperre am Kettenkopf: Mandant, Auftrag, Stand, Objekt, Auswertung, Objekt mit Historie, Outbox, Folgeaufträge, Lebenszyklus |
| `warten_kettenkopf` | Sperre am Kettenkopf angefragt bis erhalten |
| `halten_bis_commit` | Sperre erhalten bis vor dem Commit: Ereignis, Kopf, Abschluss des Auftrags |
| `commit_schreiben` | Commit des Zurückschreibens |
| `seriell` | Sperre erhalten bis nach dem Commit, gemessen, nicht abgeleitet |
| ausserhalb je Auftrag | (Zeitfenster je Replikat − Summe der schreibenden Transaktionen) / Aufträge: Übernahme, Verbindungen, Liste der Mandanten, Leerlauf |
| `anteil_seriell` | Summe von `seriell` über alle Replikate / Dauer |

## 4. Skalierung mit 10.000 Aufträgen

Hauptlauf auf der Basis `4717a74`, vor `slice-042` (§8). Ein und zwei Replikate abwechselnd, je fünf Läufe. „Quote
der Mediane“ folgt `SPEC-203` Nr. 2; ein Paar sind die beiden Läufe einer Wiederholung.

| Verbindungen | Dauer 1 / 2 Replikate | Aufträge/s 1 / 2 | Quote der Mediane | Paare min / Median / max | ab 1,6 |
|---|---|---|---|---|---|
| Vorrat | 34,73 s / 18,21 s | 288,0 / 549,2 | **1,91** | 1,88 / 1,91 / 1,94 | 5 von 5 |
| je Transaktion | 216,99 s / 106,39 s | 46,1 / 94,0 | **2,04** | 2,00 / 2,02 / 2,10 | 5 von 5 |

Die Läufe streuen wenig: mit Vorrat ein Replikat 34,34 bis 35,16 s, zwei 17,98 bis 18,49 s; je Transaktion 213,0 bis
220,5 s bzw. 104,6 bis 108,7 s. Die Kerne 1 bis 3 waren mit Vorrat zu rund 35 % (ein Replikat) bzw. 63 % (zwei)
ausgelastet, je Transaktion zu 43 % bzw. 76 %.

**Probe mit 1000 Aufträgen** (je ein Lauf, `probe.txt`): Quote 1,13 mit Vorrat, 1,68 je Transaktion. Ein Replikat
erreicht dort schon den Durchsatz des Hauptlaufs (292 Aufträge je Sekunde), zwei erreichen 329 statt 549. Die Ursache
ist nicht untersucht. Mit einem Zehntel der Aufträge lag die Quote mit Vorrat in diesem einen Lauf unter 1,6.

## 5. Kette und Zeiten je Auftrag

Millisekunden, p50; Median der fünf Läufe. Die p95 je Lauf stehen im Protokoll.

| Spanne | Vorrat, 1 | Vorrat, 2 | je Transaktion, 1 | je Transaktion, 2 |
|---|---|---|---|---|
| Verbindung erhalten | 0,00 | 0,00 | 4,6 | 4,8 |
| Übernahme (16 Aufträge), Transaktion | 8,2 | 7,7 | 16,0 | 16,3 |
| schreibende Transaktion (innerhalb) | 2,63 | 2,64 | 12,70 | 13,17 |
| – davon vor dem Kettenkopf | 1,49 | 1,51 | 10,41 | 10,74 |
| – davon Warten am Kettenkopf | 0,09 | 0,09 | 0,29 | 0,29 |
| – davon gehalten bis vor dem Commit | 0,43 | 0,44 | 1,10 | 1,14 |
| – davon Commit | 0,60 | 0,57 | 0,84 | 0,79 |
| seriell (Sperre bis nach dem Commit) | 1,03 | 1,01 | 1,94 | 1,95 |
| außerhalb je Auftrag (Mittel) | 0,60 | 0,59 | 7,26 | 7,35 |
| Anteil seriell an der Dauer | 32 % | 61 % | 10 % | 20 % |

- **Vorrat.** Je Auftrag rund 3,5 ms in einem Replikat (Dauer / Aufträge): 2,9 ms schreibende Transaktion und 0,6 ms
  außerhalb (je Mittel), vor allem der Anteil der Übernahme (p50 8,2 ms für 16 Aufträge). Mit zwei Replikaten bleibt
  jede Spanne fast gleich; das zweite Replikat verdoppelt die Arbeit beinahe. Das Warten am Kettenkopf ist der kleinste
  Teil der Schreibzeit.
- **Je Transaktion.** Jede Transaktion öffnet eine Verbindung (4,6 ms) und läuft in einem neuen Prozess der Datenbank,
  dessen Kataloge noch leer sind: Die Anweisungen vor dem Kettenkopf dauern 10,4 statt 1,5 ms, die Übernahme 16 statt
  8 ms. Diese Arbeit läuft parallel in den Prozessen der Datenbank; seriell sind 10 bis 20 % der Dauer.
- **Obergrenze der Kette.** Die serielle Spanne gilt je Mandant für alle Replikate zusammen. Ihr Mittel je Auftrag
  ist `anteil_seriell` × Dauer / Aufträge: im Hauptlauf mit Vorrat 1,09 bis 1,13 ms (zehn Läufe), in der Nachmessung
  1,04 bis 1,14 ms. Der Kehrwert ergibt eine Obergrenze von rund 880 bis 960 Zurückschreibungen je Sekunde, rund 900
  im Hauptlauf; zwei Replikate erreichen 549, der Kopf ist dabei 61 % der Zeit gehalten. Der p50 (1,03 ms) ergäbe
  rund 970 und unterschätzt die Spanne. Drei Replikate sind nicht gemessen; ob die Kette dort bindet, sagt die
  Obergrenze nicht.
- **Rolle der Commit-Latenz.** Seriell sind drei Anweisungen (Ereignis, Kopf, Abschluss des Auftrags) und der Commit
  (p50 0,43 und 0,60 ms). Wie sich ein längerer Commit auswirkt, ist nicht gemessen.

## 6. Verteilung auf die Replikate

| Verbindungen | abgeschlossene Aufträge je Replikat, fünf Läufe mit zwei Replikaten |
|---|---|
| Vorrat | 4976/5024 · 4992/5008 · 4992/5008 · 4976/5024 · 4992/5008 |
| je Transaktion | 4992/5008 · 5008/4992 · 5008/4992 · 5008/4992 · 4992/5008 |

Gezählt sind die festgeschriebenen schreibenden Transaktionen je Replikat; die Zahl, die `runDue` als verarbeitet
meldet, ist dieselbe. Beide arbeiten in jedem Lauf, die Aufteilung über `SKIP LOCKED` ist hälftig, die Unterschiede
sind Vielfache der Übernahme von 16. Damit ist V-4 aus der Verifikation von `slice-040` für diesen Weg belegt: Der Fall
der Suite zeigt die Verteilung nicht, diese Messung zeigt sie.

## 7. Prüfung des Stands und Gegenprobe

Nach jedem Lauf, getrennt vom Code des Produkts außer der Hash-Bildung der Kette (`Pruefung.kt`):

- alle 10.000 Aufträge `COMPLETED` (Restbestand 0), keiner mit zweitem Versuch;
- jeder `display_name` gleich dem unabhängig gebildeten `trim(given_name) + " " + trim(family_name)`; der Digest über
  Kennung, Wert und Version ist in allen 20 Läufen derselbe (Ergebnisgleichheit zwischen ein und zwei Replikaten);
- je Identität Version 2, zwei Zeilen der Historie und genau ein Ereignis des Zurückschreibens (keine doppelte
  wirksame Änderung);
- die Kette mit 20.002 Gliedern lückenlos, jeder Hash nachgerechnet, der Kopf auf dem letzten Glied;
- zwei Outbox-Einträge je Identität;
- kein Fehler eines Workers, keine verworfene Verarbeitung.

Alle 20 Läufe: `OK`. **Gegenprobe** auf dem Stand des letzten Laufs, je Fall in einer Transaktion, die zurückrollt.
In Hauptlauf und Nachmessung waren es sieben Verfälschungen — falscher Wert, Version 3, dritte Zeile der Historie,
offener Auftrag, verändertes und entferntes Kettenglied, fehlender Outbox-Eintrag — und der unveränderte Stand (8 von 8
richtig); gezählt wurde dort jeder Befund, nicht der zum Fall gehörende. Ohne Fall blieben damit das Ereignis des
Zurückschreibens (doppelt, fehlend), der Kettenkopf, die Zahl der Aufträge und Identitäten und der Fehler eines Workers.

Nach dem Review verlangt die Gegenprobe je Fall den Befund, der zu ihm gehört, und deckt auch diese ab: ein Ereignis
des Zurückschreibens bei einer anderen Identität (`zurueckschreiben_nicht_1`), eines ohne Paket
(`ohne_ereignis_des_zurueckschreibens`), ein fehlender Auftrag (`auftraege`), eine fehlende Identität
(`identitaeten`), ein veränderter Kettenkopf (`kettenkopf`) und ein Fehler eines Workers (`workerfehler`, ohne
Datenbank). In `probe-nach-review.txt`: 14 von 14 richtig, jeder Fall mit seinem Befund. Diese Gegenprobe lief nicht
auf den Ständen von Hauptlauf und Nachmessung. **Ohne Gegenprobe:** die Zeitmessung selbst, die Zuordnung einer
Transaktion zu Übernahme oder Zurückschreiben über ihre Anweisungen und das Lesen von `governance` (alle Ereignisse
führen es leer).

## 8. Nachmessung nach dem Rebase

Die Protokolle nennen den Commit, auf dem sie liefen. Diese Commits liegen auf keinem Zweig mehr: Der Zweig ist vor
der Übergabe zweimal auf `main` umgesetzt, der Messaufbau blieb dabei inhaltsgleich. Maßgeblich ist deshalb die Basis
auf `main`, auf der der unveränderte Messaufbau lief: Probe und Hauptlauf auf `4717a74` (Protokoll: `6d93f67`), die
Nachmessung auf `b5c7d7b` mit `slice-042` (Protokoll: `287daa5`). Beide Stände liegen vor `037dd0c`: Seither trägt
ein Kettenglied das Feld `governance`, das in den Hash eingeht, wo es nicht leer ist, samt Spalte in `blf_audit`. Das
liegt im gemessenen Pfad; die Ereignisse dieser Messung führen es leer. Nachgemessen ist dieser Stand nicht. Die
Prüfung liest das Feld seither mit; nach dem Review lief eine Probe mit 1000 Aufträgen auf der Basis `238388c`
(`probe-nach-review.txt`, Protokoll: `cfee4c9`): alle vier Läufe ohne Befund, Gegenprobe 14 von 14. Sie lief neben der
Verifikation eines anderen Slice mit Docker (Kerne außerhalb der Zuteilung bis 81 %) und ist kein Messwert.

Im gemessenen Weg ändert `slice-042` zweierlei: Jedes Schreiben, auch das Zurückschreiben, fragt seither den
Prozesskern nach Prozessen zum Ereignis (`ObjectComponent`, `ProcessStarter.start`; das Paket `anzeigename` 1.0.0 führt
keine), und `RuleStands` lädt die Prozessdefinitionen mit. Nachgemessen ist deshalb die Variante Vorrat, 10.000
Aufträge, je fünf Läufe (`nachmessung.txt`, neuer Bestand, eigene Gegenprobe 8 von 8):

| Stand | Dauer 1 / 2 Replikate | Aufträge/s 1 / 2 | Quote der Mediane | Paare min / Median / max | ab 1,6 |
|---|---|---|---|---|---|
| Basis `4717a74` | 34,73 s / 18,21 s | 288,0 / 549,2 | 1,91 | 1,88 / 1,91 / 1,94 | 5 von 5 |
| Basis `b5c7d7b`, mit `slice-042` | 35,44 s / 18,37 s | 282,2 / 544,4 | 1,93 | 1,86 / 1,90 / 2,01 | 5 von 5 |

Vor dem Kettenkopf liegen nun 1,55 statt 1,49 ms (p50, ein Replikat), die serielle Spanne bleibt (p50 1,02 ms), der
Anteil seriell 31 % bzw. 59 %. Die Läufe streuen mehr als im Hauptlauf: Die letzten beiden Wiederholungen sind mit
einem und mit zwei Replikaten langsamer (bis 36,6 bzw. 19,3 s), ohne fremden Container und bei höchstens 4 % auf den
Kernen außerhalb der Zuteilung (Kern 0); die Ursache ist nicht untersucht. Alle Läufe ohne Befund, Restbestand 0. Nicht
nachgemessen ist die Variante je Transaktion; ihr Ergebnis in §4 gilt für den Stand vor `slice-042`.

## 9. Je Zusage und Vorschlag zur Folge

| Zusage | Hält sie? |
|---|---|
| [LH-QA-06](../../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung): Quote ≥ 1,6 bei 10.000 parallelisierbaren Aufträgen, Kette aktiv, Median aus fünf | **Ja** auf diesem Rechner: 1,91 und nach dem Rebase 1,93 (Vorrat), 2,04 (je Transaktion), jedes Paar ab 1,6. Nicht der Lauf des Release-Gates (§10) |
| [LH-QA-06](../../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung): ohne Ergebnisabweichung | Ja, in allen 20 Läufen und den 10 der Nachmessung (§7, §8) |
| [LH-QA-06](../../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung): ohne doppelte wirksame Änderung | Ja, in allen 30 Läufen; der Weg ohne Konflikt, Wiederholung und Absturz (§10) |
| [LH-QA-06](../../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung): Durchsatz, Fehler, Queue-Restbestand messen | Ja: Durchsatz je Lauf, kein Fehler, Restbestand 0 |
| [LH-QA-06](../../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung): mit aktiver Manipulationserkennung ([LH-QA-13](../../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität)) | Teilweise: Kette aktiv und nachgerechnet; Prüfpunkte und Signaturen fehlen im Code |
| `SPEC-203` Nr. 2 a): rechterelevante Aufträge getrennt ausgewiesen | Nicht gemessen; Folge-Slice nach dem Bau des Rechtezählers |
| [LH-QA-06](../../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung): Provisionierungsdauer | Nicht Gegenstand dieses Slice |

**Nicht haltende Zusage:** keine unter den gemessenen; eine Alternative mit Preis entfällt deshalb. Kippen kann die
Quote an zwei Stellen, die hier nicht gemessen sind: an einem Speicher mit längerer Commit-Latenz (§5) und an Arbeit
unter der Sperre, die der Code noch nicht hat (Rechtezähler, Prüfung auf Vorteile, Prüfpunkte, §10).

**Vorschlag zur Folge** — die Entscheidung trifft der Mensch:

- **[LH-QA-06](../../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung):** unverändert lassen,
  kein Change Request. Die Quote hält für parallelisierbare Aufträge mit Abstand, ohne Abweichung und ohne Restbestand.
  Maßgeblich bleibt die Messung des Release-Gates in der Umgebung nach `SPEC-188`.
- **Folge-Slice** (Nummer bei Closure): der Lauf mit rechterelevanten Werten nach `SPEC-203` Nr. 2 b), sobald der
  Rechtezähler (`SPEC-386` Nr. 6) gebaut ist; derselbe Messaufbau mit einem zweiten Bestand.
- **Spezifikation:** `SPEC-203` Nr. 2 e) um die Verbindungsquelle der Replikate ergänzen, etwa einen Vorrat fester
  Größe in der Grundeinstellung. Ohne sie misst das Gate mit derselben Quote einen Durchsatz zwischen 46 und 288
  Aufträgen je Sekunde, je nachdem, wie die Komposition verdrahtet ist. Das ist eine benannte Spec-Lücke, keine
  Änderung der Zusage.
- **Trigger von [ADR-0023](../../0023-audit-aufbewahrung-und-manipulationserkennung.md)** (Quote verfehlt und das Warten
  am Kettenkopf ist der größte Anteil der Schreibzeit): **nicht eingetreten.** Die Quote ist erreicht, und das Warten
  ist der kleinste Anteil (0,09 von 2,6 ms). Vorschlag: für diese Messung bestätigen; der Trigger bleibt für die Messung
  des Release-Gates scharf, deren Speicher die serielle Spanne bestimmt.
- **Trigger von [ADR-0045](../../0045-aenderungen-zu-eigenen-gunsten.md)** (die Serialisierung je Mandant lässt die
  Zielwerte verfehlen): **weder eingetreten noch ausgeschlossen.** Die Serialisierung, die er meint, ist der
  Rechtezähler, und der fehlt. Vorschlag: offen lassen, bis der Folge-Slice misst.

## 10. Grenzen

- **Rechner.** Eine virtuelle Maschine mit 8 vCPU, nicht der CI-Runner mit 4 vCPU aus `SPEC-188`. Der Datenträger
  bestätigt einen Commit des Zurückschreibens im Median in rund 0,6 ms; `slice-001` maß rund 3 ms, auf einem anderen
  Rechner. Die Commit-Latenz bestimmt die Länge der seriellen Spanne und damit, wann die Kette bindet (§5). Ein Lauf auf
  dem CI-Runner kann anders liegen; er ist der Lauf des Release-Gates, nicht dieser.
- **Nebenlast.** Während der Läufe lief auf dem Rechner kein fremder Container; die Kerne außerhalb der Zuteilung lagen
  bei höchstens 4 % (Protokoll, `AUSLASTUNG`). Was andere Prozesse ohne Container taten, zeigt allein diese Zeile.
- **Rechtezähler fehlt.** `slice-040` führt ihn als benannt statt gebaut. Für parallelisierbare Aufträge nimmt jede
  Transaktion ihn nach `SPEC-386` Nr. 6 geteilt; geteilte Sperren schließen einander nicht aus, die Serialisierung ist
  also gleich. Es fehlen die Kosten der Sperranweisung selbst, je Transaktion mindestens ein Umlauf. Der Lauf mit
  rechterelevanten Werten (`SPEC-203` Nr. 2 b)) fehlt ganz; er ist Folge-Slice.
- **Weitere Lücken des Wegs.** Ohne Prüfung auf Vorteile (`SPEC-004` h)), ohne `CommandLedger` beim Zurückschreiben,
  ohne Prüfpunkte und Signaturen der Kette (`SPEC-222`) — alle in `slice-040` als nicht gebaut benannt. Jede davon
  verlängert die schreibende Transaktion, einige die Spanne unter der Sperre am Kettenkopf.
- **Kalte JVM.** Die Replikate starten zum Lauf; die JIT-Übersetzung fällt in die Dauer. Bei 1000 Aufträgen liegt die
  Quote weit unter der des Hauptlaufs (Probe, §4), bei 10.000 streuen die Paare nur noch um wenige Prozent.
- **Kein Konfliktfall.** Jeder Auftrag hat sein eigenes Objekt; Wiederholung, Lease-Ablauf und Absturz kamen nicht vor
  (`verworfen=0`, kein Auftrag mit zweitem Versuch). „Ohne Ergebnisabweichung und doppelte Wirkung“ ist für diesen Weg
  gezeigt; die Fälle mit Wiederholung belegen die Tests von `slice-040`.
- **Mandant und Messbestand.** Ein Mandant nach `SPEC-203` Nr. 2 c), angelegt über `TenantRegistry` ohne Ereignis
  `TENANT_CHANGE`, weil kein Driving Port besteht. Anders als der Absatz Messbestand in `SPEC-203` Nr. 1 verlangt, ist
  die Kette vor dem Lauf nicht geprüft (eine Prüfung `verifyChain` gibt es im Code nicht; die Messung prüft sie nach
  jedem Lauf) und die Outbox-Einträge des Bestands sind nicht verarbeitet.
- **Zeitmessung am Aufrufer.** Jede Spanne schließt einen Umlauf ein; `seriell` ist um höchstens einen Umlauf länger
  als die Sperrdauer am Server.
- **Verbindungsquelle.** Gemessen sind zwei Varianten, keine davon ist festgelegt (§3, §9).

## 11. Vergleich mit slice-001

Ein Vergleich, keine Vorgabe: anderer Rechner, ein Prototyp statt des Frameworks, andere Fremdlast.

| | `slice-001`, Hauptreihe | `slice-001`, §8 D | diese Messung, Vorrat |
|---|---|---|---|
| Schnitt | ein Auftrag je Übernahme, drei Commits je Auftrag | Bündel von 10, Abschluss im Schreiben, ein Faden | Bündel von 16, Abschluss im Schreiben, ein Faden |
| Aufträge | 10.000 | 2.000 | 10.000 |
| Commit der schreibenden Transaktion, p50 | 3,03 ms | 2,98 ms | 0,60 ms |
| serielle Spanne, p50 | 3,10 ms | 3,05 ms | 1,03 ms |
| Aufträge/s mit 1 / 2 | 79 / 104 | 175 / 279 | 288 / 549 |
| Quote | 1,32 | 1,59 | 1,91 |

Der Schnitt des Frameworks entspricht der Alternative D aus `slice-001`. Verschieden sind Commit-Latenz und serielle
Spanne; in D war der Kettenkopf mit zwei Replikaten 92 % der Zeit gehalten, hier 61 %. Ob der Unterschied der Quote
daran liegt, ist nicht gemessen, und ebenso nicht, welche Commit-Latenz der CI-Runner aus `SPEC-188` hat.

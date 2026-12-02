# Messbericht slice-001, Stufe 1: Serialisierung am Kettenkopf des Audits (vorläufig)

**Vorläufig.** Dieser Bericht erfüllt keinen Punkt der Definition of Done von
[`slice-001`](../../../planning/done/wave-001-geruest-und-gates/slice-001-prototyp-leistung-autorisierung.md) und
weist keine Zusage nach. Reviewt ist er im Review `2026-11-30-slice-001-stufe-1.md` (Archiv
`docs/plan/planning/done/wave-001-geruest-und-gates/archive.zip`); die Befunde sind eingearbeitet. Er misst einen
Wegwerf-Prototyp aus reinem SQL ohne Driving Ports.

**Datum:** 2026-11-30.
**Beleg:** [`docs/plan/adr/belege/0023/`](README.md), mit Skripten und Aufruf.
**Protokoll:** [`messlauf.txt`](audit-kette-pg19/protokoll/messlauf.txt).
**Bezug:** [LH-QA-05](../../../../../spec/lastenheft.md#lh-qa-05--api-performance),
[LH-QA-06](../../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung),
[ADR-0023](../../0023-audit-aufbewahrung-und-manipulationserkennung.md); SPEC-123, SPEC-188 bis SPEC-190, SPEC-203
Nr. 1 und 2, SPEC-386 Nr. 6.

## 1. Ergebnis in Kürze

- Die Appends eines Mandanten sind durch den Commit begrenzt: je nach Lauf rund **120 bis 250 Appends je Sekunde**,
  unabhängig davon, wie viele Schreiber warten.
- Zwei Schreiber erreichen bei einer **einzelnen Mutationstransaktion** `SCALING_MIN_SPEEDUP` 1,6 sicher mit 5 ms
  Rechenzeit und mehr außerhalb der Kettensperre (15 von 15 Paaren ab 1,75); ohne Rechenzeit nicht. Bei 2 ms ist die
  Lage offen: Die Quote der Mediane liegt bei 1,80, nur 2 von 5 Paaren erreichen 1,6. Die untere Schwelle ist damit
  nicht belegt. Ein wirklicher Neuberechnungsauftrag besteht aus mehreren Schritten (Übernahme, Auswertung,
  Zurückschreiben, Abschluss) und ist nicht nachgebildet.
- Liegt **alles Rechnen unter der exklusiven Sperre des Rechtezählers**, gibt es keine Beschleunigung (Quote um 1,0).
  Das folgt aus dem Aufbau. Ob die Neuberechnung so abläuft, ist nicht festgestellt: Die Sicht zeigt die Auswertung vor
  dem schreibenden Command; die Prüfungen auf eigene Vorteile laufen dagegen in der schreibenden Transaktion. Der Fall
  „vorher rechnen, dann prüfen und schreiben“ ist nicht gemessen.
- 100 Requests/s mit 10 % Schreiben belasten die Kette kaum: Schreiben p95 13 bis 14 ms allein in der Datenbank.
- Unter vielen gleichzeitigen Schreibern eines Mandanten ist das Warten am Kettenkopf sehr ungleich verteilt: bei 32
  Schreibern p95 763 ms.

## 2. Messumgebung

| Merkmal | Wert |
|---|---|
| Datenbank | PostgreSQL 19.0, Image per Digest, 3 vCPU, 4 GB, kein Swap |
| Lastgenerator | `pgbench` im eigenen Container, 1 vCPU, 1 GB, vorbereitete Anweisungen |
| Haltbarkeit | `fsync=on`, `synchronous_commit=on`, `full_page_writes=on`, `wal_sync_method=fdatasync` |
| Isolation und Puffer | `read committed`, `shared_buffers=128MB`, `max_wal_size=1GB` |
| Speicher | Docker-Volume auf ext4, `nvme0n1p4`, NVMe SAMSUNG MZVL21T0HCLR-00BL2 (Client-Laufwerk) |
| `pg_test_fsync` | `fdatasync` 8 kB: 4,9 ms je Schreibvorgang (204 je Sekunde) |
| Rechner | 20 CPUs, nicht frei: Last (1 min) je Lauf 5,6 bis 33,9, Median 13,4 |
| Bestand | 100000 Objekte zu je 10 Attributen (`jsonb`), ein Mandant, leere Kette zu Beginn |

Die Anwendung aus SPEC-188 fehlt; ihr Anteil an den 3 vCPU ist nicht abgezogen. Die Rechenzeit je Auftrag ist eine
Pause des Lastgenerators und verbraucht keine CPU.

**Transaktion:** Rechtezähler (geteilt gesperrt oder erhöht), Objekt lesen, Rechenzeit, Objekt mit Version
schreiben, Outbox-Zeile, Kettenkopf sperren, Ereignis mit Vorgänger-Hash und SHA-256, Kettenkopf, Commit. Jede
Anweisung ist ein eigener Umlauf.

**Streuung:** Die Commit-Latenz wechselte während des Laufs zwischen rund 3,3 ms und rund 7 ms (Median je Lauf). Die
Durchsätze gleicher Konfiguration streuen bis etwa um den Faktor 2. Die Ursache ist nicht untersucht.

## 3. Beschleunigung mit zwei Schreibern

Je Konfiguration fünf Läufe zu 8 s, ohne Messzeilen, ein und zwei Schreiber abwechselnd. „Quote der Mediane“ folgt
SPEC-203 Nr. 2; daneben stehen die Quoten der fünf zeitlich benachbarten Paare.

**Rechtezähler geteilt gesperrt:**

| Rechenzeit | 1 Schreiber (1/s) | 2 Schreiber (1/s) | Quote der Mediane | Paare min / Median / max | Paare ab 1,6 |
|---|---|---|---|---|---|
| 0 ms | 139 | 163 | 1,17 | 0,73 / 1,08 / 1,26 | 0 von 5 |
| 2 ms | 106 | 191 | 1,80 | 1,25 / 1,44 / 2,50 | 2 von 5 |
| 5 ms | 93 | 168 | 1,81 | 1,76 / 1,90 / 2,05 | 5 von 5 |
| 10 ms | 60 | 119 | 1,96 | 1,81 / 1,96 / 2,21 | 5 von 5 |
| 20 ms | 38 | 74 | 1,95 | 1,88 / 1,98 / 2,05 | 5 von 5 |

**Rechtezähler erhöht** (rechterelevante Änderung oder Eingabe, SPEC-386 Nr. 6; Rechenzeit **nach** der Erhöhung in
derselben Transaktion):

| Rechenzeit | 1 Schreiber (1/s) | 2 Schreiber (1/s) | Quote der Mediane | Paare min / Median / max |
|---|---|---|---|---|
| 0 ms | 161 | 179 | 1,11 | 0,89 / 1,03 / 1,16 |
| 5 ms | 89 | 86 | 0,98 | 0,97 / 0,98 / 1,11 |

Der Zähler ist hier die erste Sperre der Transaktion und hält bis zum Commit; mehr Rechenzeit ändert daran nichts.
Nicht gemessen ist, was gilt, wenn die Umsetzung außerhalb der Transaktion rechnet und danach nur prüft und schreibt.

### Rechnerisch gegen gemessen

Bezeichnungen: `s` serielle Zeit je Append (Sperre erhalten bis nach Commit), `T0` Dauer eines Auftrags ohne
Rechenzeit bei einem Schreiber, `C` Rechenzeit, `f = s / (T0 + C)` serieller Anteil. Zwei Modelle:

- **Sperrschranke** (idealer Versatz, obere Schranke): Quote `min(2, (T0 + C) / s)`; 1,6 ab `C = 1,6 s − T0`.
- **Amdahl** (serieller Teil überlappt nie, höchstens 25 Prozent): Quote `2 / (1 + f)`; 1,6 ab `C = 4 s − T0`.

| Commit-Latenz im Lauf | `s` | `T0` | 1,6 nach Sperrschranke ab | 1,6 nach Amdahl ab |
|---|---|---|---|---|
| schnell (rund 3,3 ms) | 4,0 ms | 4,5 ms | 1,9 ms | 11,5 ms |
| langsam (rund 7 ms) | 7,2 ms | 8,3 ms | 3,2 ms | 21 ms |

Gemessen ist die Schwelle nicht eingegrenzt: Nach der Quote der Mediane liegen schon 2 ms über 1,6, nach den Paaren
nicht.
Einzelne Quoten über 2 zeigen Phasenwechsel zwischen benachbarten Läufen. Amdahl unterschätzt zwei Schreiber:
bei 5 ms sagt es rund 1,4 voraus, gemessen sind 1,8. Der zweite Schreiber rechnet, während der erste die Sperre hält.
Nach dem Modell wächst die Schwelle mit der Commit-Latenz; gemessen ist das nicht. `s` und `T0` stammen schnell aus der
Reihe mit Messzeilen (ein Schreiber),
langsam aus den Reihen mit 8 Schreibern (`s`) und mit einem Schreiber ohne Messzeilen (`T0`).

Serieller Anteil `f` im schnellen Fall, gerechnet mit `s` = 4,0 ms und `T0` = 4,5 ms: 0 ms 89 %, 2 ms 62 %, 5 ms 42 %,
10 ms 28 %, 20 ms 16 %.

**Bedeutung für 10000 Aufträge eines Mandanten:** Bei 120 bis 250 Appends je Sekunde auf diesem Speicher dauern sie
rund 40 bis 85 s, auch mit beliebig vielen Workern.

## 4. Commit-Latenz, Warten am Kettenkopf, serielle Append-Zeit

Rechtezähler geteilt. Median aus fünf Läufen zu 6 s je Perzentil, Angaben p50 / p95 in Millisekunden. Die Spanne
`seriell` reicht bis zur nächsten Anweisung nach dem Commit und enthält einen Umlauf.

| Schreiber, Rechenzeit | Warten | Halten bis Commit | Commit | seriell |
|---|---|---|---|---|
| 1, 0 ms | 0,03 / 0,05 | 0,20 / 0,35 | 3,26 / 7,06 | 3,52 / 7,19 |
| 2, 0 ms | 2,92 / 5,16 | 0,28 / 0,64 | 3,36 / 5,46 | 3,79 / 6,39 |
| 1, 5 ms | 0,03 / 0,07 | 0,23 / 0,45 | 3,34 / 5,76 | 3,59 / 5,96 |
| 2, 5 ms | 0,04 / 1,67 | 0,24 / 0,47 | 3,23 / 6,15 | 3,47 / 6,44 |
| 1, 20 ms | 0,04 / 0,07 | 0,27 / 0,48 | 3,40 / 7,63 | 3,71 / 7,94 |
| 2, 20 ms | 0,04 / 0,59 | 0,27 / 0,47 | 3,38 / 8,74 | 3,65 / 9,12 |
| 8, 0 ms (langsame Phase) | 14,8 / 202 | 0,34 / 0,68 | 6,85 / 9,75 | 7,27 / 10,2 |
| 32, 0 ms (langsame Phase) | 124 / 763 | 0,37 / 1,03 | 7,03 / 10,0 | 7,48 / 10,7 |

Der Commit macht rund 90 Prozent der seriellen Zeit aus. Einsparungen an den Anweisungen unter der Sperre brächten
auf diesem Speicher wenig.

**Höchste Append-Rate eines Mandanten** (c = 0, Median aus fünf Läufen):

- eigene Messreihe mit 1, 2, 8 und 32 Schreibern: 121, 130, 126 und 120 je Sekunde;
- Reihe mit Messzeilen in der schnellen Phase, 2 Schreiber: 249 je Sekunde;
- höchster Einzellauf: 275 je Sekunde.

In den Läufen mit Messzeilen entspricht die Rate dem Kehrwert der seriellen Zeit, wie SPEC-203 Nr. 1 es beschreibt.

Das Warten bei 8 und 32 Schreibern hat im Mittel die erwartete Größe (49 und 224 ms), p50 liegt weit darunter und
p95 weit darüber: Einzelne Transaktionen werden lange übergangen. Die Ursache ist nicht untersucht.

## 5. Last: 100 Requests/s, 10 % Schreiben

Fünf Läufe zu 30 s, 8 Verbindungen, erreicht 96 bis 102 Requests/s. Median aus fünf Läufen, Millisekunden ab dem
geplanten Start. Je Lauf rund 300 Schreibvorgänge; das p99 ruht auf wenigen Werten.

| Rechtezähler | Lesen p50 / p95 / p99 | Schreiben p50 / p95 / p99 | Schreiben p95, Spanne der Läufe |
|---|---|---|---|
| geteilt | 0,34 / 0,59 / 2,1 | 7,7 / 13,2 / 19,5 | 11,7 bis 16,8 |
| erhöht | 0,37 / 0,63 / 2,0 | 8,3 / 14,1 / 19,0 | 13,4 bis 16,5 |

## 6. Prüfung des Messaufbaus

- Nach allen Läufen: 124018 Ereignisse und ebenso viele Outbox-Zeilen, keine Lücke, kein falscher Vorgänger- oder
  eigener Hash, Kettenkopf passend.
- Gegenprobe ohne Sperre am Kettenkopf: Schreiber brechen mit doppeltem Schlüssel ab.
- Gegenprobe mit einem veränderten Ereignis: die Prüfung meldet genau einen falschen Hash.
- Keine fehlgeschlagene Transaktion in den Messläufen.
- Nicht geprüft: ob die Objektänderung bei einem Versionskonflikt eine Zeile traf; Ereignis und Outbox entstehen
  dann trotzdem. Gegenproben gibt es allein für die Sperre am Kettenkopf und den Hash.

## 7. Nicht gemessen

- Keine Policy, keine Authentisierung, keine Vorteilsprüfung, kein Zielvergleich, keine Vorabberechnung.
- Keine Driving Ports, kein JVM-Prozess, kein ORM, keine Anwendung zwischen Lastgenerator und Datenbank.
- Kein Bestand von 1 Million Objekten, keine Beziehungen, keine lange Kette, kein Cache-Warmup nach SPEC-189.
- Lastprofil 30 s statt 15 min; Skalierung zeitbegrenzt (8 s) statt mit 10000 Aufträgen.
- Kein Auftragsbezug: keine Warteschlange, keine offenen Urheber, keine Vermerke, keine Idempotenz.
- Weitere Sperren nach SPEC-386 Nr. 6 (Mandantensatz, Zähler, Korrelationskennungen), Prüfpunkte nach SPEC-222.
- Kanonische Form des Ereignisses: gehasht wird der Text des `jsonb`, nicht die Form der Spezifikation.
- Mehrere Mandanten, große Änderungen mit vielen abhängigen Objekten, Konflikte auf demselben Objekt.
- Jede Alternative (anderer Speicher, andere Sperre, weniger Umläufe): keine ist gemessen.

## 8. Je Zusage

| Zusage | Sagt Stufe 1 etwas dazu? |
|---|---|
| [LH-QA-06](../../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung), Quote 1,6 | Bedingt, kein Urteil: hängt an der wirklichen Rechenzeit, dem Schnitt des Auftrags in Schritte, der Commit-Latenz und daran, was unter dem Rechtezähler gerechnet wird |
| [LH-QA-06](../../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung), Provisionierungsdauer | Nein |
| [LH-QA-05](../../../../../spec/lastenheft.md#lh-qa-05--api-performance) | Im Lastprofil aus §5 liegt der Datenbankanteil weit unter den Zielwerten; bei 32 Dauerschreibern liegt allein das Warten am Kettenkopf (p95 763 ms) über `API_MUTATION_P95_MS`; kein Urteil |
| [LH-QA-13](../../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) | Nur: die Kette bleibt unter Nebenläufigkeit lückenlos; Absicherung und Prüfung sind nicht nachgebildet |
| [LH-FA-06](../../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) | Nur die Kosten des Ereignisses in der Transaktion der Änderung |
| [LH-FA-50](../../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) | Nur die Serialisierung über den Rechtezähler, nicht das Modell und nicht die Prüfungen |
| [LH-FA-51](../../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) | Nein |
| [LH-QA-40](../../../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung) | Nein |

## 9. Restunsicherheit und offene Fragen

- **Rechenzeit je Neuberechnung:** unbekannt. Sie entscheidet, ob 1,6 erreichbar ist.
- **CPU:** Echte Rechenzeit belegt CPU, die sich Anwendung und Datenbank nach SPEC-188 teilen. Die gemessenen Quoten
  setzen freie CPU voraus und sind insofern günstig.
- **Rechtezähler:** Was ein Neuberechnungsauftrag vor und was in der schreibenden Transaktion rechnet, ist vor Stufe 2
  an der Spezifikation zu klären; davon hängt ab, wie viel unter der exklusiven Sperre liegt.
- **Speicher:** Zahlen hängen an der Commit-Latenz dieses Laufwerks. Auf dem CI-Runner nach SPEC-188 können Rate und
  Schwelle anders liegen.
- **Ungleiches Warten:** Ob es sich mit Anwendung und Verbindungspool zeigt und die Latenz von Mutationen bei
  Lastspitzen eines Mandanten trifft, ist offen.
- **Streuung:** Der Rechner war belegt. Eine Wiederholung auf freiem Rechner steht aus, besonders für 2 ms.

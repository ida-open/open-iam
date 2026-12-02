# Messbericht slice-001: Neuberechnung mit einem und zwei Workern

Beleg zu [`slice-001`](../../../planning/done/wave-001-geruest-und-gates/slice-001-prototyp-leistung-autorisierung.md),
Stufe 2. Gemessen ist ein Wegwerf-Prototyp in Kotlin ohne Ports und ohne Policy-Modell des Frameworks. Er weist keine
Zusage für das spätere Produkt nach. Reviewt ist der Stand vor der Nachmessung (Review
`2026-12-01-slice-001-stufe-2.md`, Archiv `docs/plan/planning/done/wave-001-geruest-und-gates/archive.zip`); die Befunde
sind eingearbeitet. Zur Berichtigung und zur Nachmessung siehe den Nachtrag.

**Datum:** 2026-12-01.
**Beleg:** [`docs/plan/adr/belege/0023/`](README.md), Unterverzeichnis `neuberechnung-kotlin-pg19/`.
**Protokolle:** [`hauptreihe.txt`](neuberechnung-kotlin-pg19/protokoll/hauptreihe.txt),
[`stufen.txt`](neuberechnung-kotlin-pg19/protokoll/stufen.txt),
[`nachtrag.txt`](neuberechnung-kotlin-pg19/protokoll/nachtrag.txt),
[`buendel.txt`](neuberechnung-kotlin-pg19/protokoll/buendel.txt),
[`buendel-gegenprobe.txt`](neuberechnung-kotlin-pg19/protokoll/buendel-gegenprobe.txt).
**Bezug:** [LH-QA-06](../../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung),
[LH-QA-05](../../../../../spec/lastenheft.md#lh-qa-05--api-performance),
[LH-FA-03.a](../../../../../spec/specification.md#lh-fa-03a--recalculation),
[ADR-0023](../../0023-audit-aufbewahrung-und-manipulationserkennung.md),
[ADR-0045](../../0045-aenderungen-zu-eigenen-gunsten.md); SPEC-004, SPEC-123, SPEC-188, SPEC-190, SPEC-203 Nr. 2,
SPEC-386 Nr. 6 bis 9, SPEC-404, SPEC-440 Nr. 5. Vorlauf: [Stufe 1](messbericht-slice-001-stufe-1.md).

## 1. Ergebnis in Kürze

- **Bei Basisarbeit erreicht kein gemessener Schnitt ohne Abweichung von der Spezifikation die Quote 1,6.**
- Schnitt der Hauptreihe (10000 Aufträge, je Replikat ein Auftrag zur Zeit, drei Commits je Auftrag): 1,32 nicht
  rechterelevant, 1,23 rechterelevant. Eine Übernahme je Commit und der eigene Commit des Abschlusses sind Wahlen des
  Prototyps.
- Gebündelte Übernahme und Abschluss in der schreibenden Transaktion (2000 Aufträge, §8), ein Faden je Replikat:
  **1,59** nicht rechterelevant (Paare im Median 1,64; 3 von 5 ab 1,6), 1,26 rechterelevant. Nicht rechterelevant liegt
  die Quote damit an der Schwelle; der Vergleich der Mediane nach SPEC-203 Nr. 2 liegt knapp darunter.
- Mit 4 oder 8 Fäden je Replikat wird ein Replikat schneller, und das zweite bringt nichts mehr (0,85 bis 1,04). Nicht
  rechterelevant begrenzt dann die Audit-Kette des Mandanten, rechterelevant die exklusive Zählersperre.
- Mehr Arbeit je Auftrag hebt die Quote (Sondierung §7, ein Faden): nicht rechterelevant bei 5 ms Rechenlast 1,61,
  rechterelevant bei 20 ms Auswertung 1,80.
- SPEC-203 Nr. 2 legt weder Arbeit je Auftrag, Rechterelevanz, Nebenläufigkeit je Replikat noch Zahl der Mandanten
  fest. Die Quote hängt in den Messungen an jeder der ersten drei Größen; Mandanten sind nicht gemessen.

## 2. Messumgebung

| Merkmal | Wert |
|---|---|
| Datenbank | PostgreSQL 19.0, Image per Digest, 4 GB, kein Swap |
| Worker | zwei eigene JVMs (Temurin 21.0.13.1, Image per Digest), je `-Xmx512m`; Kotlin 2.2.20, JDBC 42.7.7 |
| CPU | Datenbank und beide Worker teilen per `cpuset` 3 vCPU (SPEC-188 nennt 3 vCPU; hier drei physische Kerne, eher mehr als ein CI-Runner); Steuerung eigener Kern |
| Haltbarkeit | `fsync=on`, `synchronous_commit=on`, `full_page_writes=on`, `wal_sync_method=fdatasync` |
| Isolation und Puffer | `read committed`, `shared_buffers=128MB`, `max_wal_size=1GB` |
| Netz | internes Docker-Netz auf einem Rechner; ein Umlauf liegt weit unter einer Millisekunde |
| Rechner | i9-13900H, 20 CPUs, **nicht frei**: Container anderer Projekte liefen mit, zeitweise fremde Lastschleifen |
| Last (1 min) | je Lauf vor- und nachher protokolliert; Hauptreihe 2,7 bis 21,4, Stufen 2,4 bis 14,2 |
| Bestand | 10000 Auftragsobjekte mit je 50 Gruppenbeziehungen, 500 Gruppen, 20 handelnde Identitäten, 100 Rollen |

Der Lastgenerator aus SPEC-188 entfällt: Die Aufträge liegen vor dem Lauf bereit. Der Rechner ist nicht der CI-Runner
aus SPEC-188.

## 3. Was nachgebildet ist

Der Schnitt der Hauptreihe und der Stufen: je Replikat ein Auftrag zur Zeit, je Auftrag drei Commits. Davon verlangt
die Spezifikation, dass Übernahme und `attempts` vor der Verarbeitung persistiert sind (SPEC-004 b)). Eine Übernahme je
Commit und der eigene Commit des Abschlusses sind **Wahlen des Prototyps**: SPEC-386 Nr. 6 regelt Sperren und ihre
Reihenfolge, nicht die Zahl der Commits, und die Sicht (Berechnung) zeigt die Schritte ohne Transaktionsgrenzen. Den
anderen Schnitt misst §8.

| Schritt | Sperren | Inhalt |
|---|---|---|
| Übernahme | Rechtezähler geteilt, Mandantensatz geteilt, Auftrag | `PENDING → IN_PROGRESS`, Lease, `attempts` |
| Auswertung | keine; Lesen ohne umschließende Transaktion | Objekt, Beziehungen, 10 Gruppen einzeln; 1 ms Rechenlast |
| Schreiben | Zähler geteilt bzw. exklusiv und erhöht, Mandant, Auftrag, Objekt, Kettenkopf zuletzt | Lease und Version, Vermerk, Prüfung, Objekt, Outbox mit Urhebern, Ereignis mit SHA-256 |
| Abschluss | Rechtezähler geteilt, Mandantensatz geteilt, Auftrag | `COMPLETED`, Austragen aus den offenen Urhebern |

Jede Anweisung ist ein eigener Umlauf. Die Zählersperre ist eine Advisory-Sperre; sie stellt eine wartende exklusive
Sperre vor später angeforderte geteilte (SPEC-441 Nr. 3 a)).

**Prüfung auf eigene Vorteile.** Bei jedem Wert: Urheber des Auftrags und offene Urheber lesen, deren Identitäten
bestimmen. Nur bei rechterelevantem Wert, je Identität (hier genau eine): 100 Zuweisungen auflisten und 10 davon
einzeln lesen, Vorgemerktes, der Weg vom Objekt über zwei Schritte, die Identität, ein **Vorabwert** (10 Gruppen
einzeln) und eine kleine Auswertung vorher und nachher. Die Prüfung weist nie ab.

**Nicht nachgebildet:** Ports, ORM, Verbindungspool; Berechtigungs- und Regelmodell, Ausdruckssprache, Bestimmung der
Relevanz; Abweisung, Vermerk und unbestimmte Werte; Zähler der Zuordnungen, den die Prüfung nach SPEC-386 Nr. 6 dazu
nimmt, und weitere Zähler; `commandId`; Anlage der Aufträge, Messaging, `due` als Port (hier `SKIP LOCKED`);
Wiederholung, Lease-Ablauf, Absturz; kanonische Form des Ereignisses, Prüfpunkte und Signaturen (SPEC-222); Telemetrie;
offene Urheber an den geänderten Eingaben (SPEC-386 Nr. 8 b) und e); hier am berechneten Objekt geführt, die Kosten
für Lesen und Austragen können abweichen);
der Zielvergleich mit Abbildungen und Sollzustand (SPEC-404 Nr. 3); weitere Mandanten, gleichzeitige Mutationen von
Nutzern; Netzlatenz zu einer entfernten Datenbank.

## 4. Was der Aufbau vorbestimmt

- **Rechterelevant** läuft je Mandant höchstens eine schreibende Transaktion, und währenddessen kann der andere
  Worker nur auswerten: Seine Übernahme und sein Abschluss warten auf den Zähler. Das folgt aus SPEC-386 Nr. 6, nicht
  aus der Messung. Je größer die Arbeit innen gegenüber der Arbeit außen, desto näher liegt die Quote bei 1. Die
  **Richtung** der Stufen in §7 ist damit vorbestimmt, die Lage der Schwelle nicht.
- **Nicht rechterelevant** hebt jede zusätzliche Rechenlast die Quote, die weder Sperre noch Commit braucht. Die
  Rechenlast parallelisiert hier vollständig: Auch bei 20 ms je Auftrag bleibt von den 3 vCPU genug frei.
- **Keine Konflikte:** Jeder Auftrag hat sein eigenes Objekt. „Ohne Ergebnisabweichung und doppelte Wirkung“ ist so
  nur für den Weg ohne Wiederholung gezeigt.
- Die Rechenlast der Auswertung ist eine geeichte Schleife; Anzahl und Art der Lesezugriffe sind gesetzt, nicht aus
  einem Regelpaket abgeleitet. Die Zeiten außen und innen sind damit **Annahmen**, die Stufen in §7 variieren sie.
- Ein Urheber je Auftrag. Mehr Urheber vervielfachen die Arbeit innen.
- **Wie viele Aufträge ein Replikat zugleich bearbeitet,** bestimmt die Quote mit. In §5 bis §7 ist es einer: Verglichen
  sind ein gegen zwei gleichzeitig laufende Aufträge. §8 variiert das.
- Die Übernahme nutzt `SKIP LOCKED` und verteilt die Aufträge ohne Konflikt. `due` mit Compare-and-Set sagt das nicht
  zu; die Wirkung ist für die Quote günstig.

## 5. Skalierung mit 10000 Aufträgen

Basisarbeit, je Konfiguration fünf Läufe, ein und zwei Worker abwechselnd. „Quote der Mediane“ folgt SPEC-203 Nr. 2.

| Wert | Dauer 1 Worker | Dauer 2 Worker | Aufträge/s 1 / 2 | Quote der Mediane | Paare min / Median / max | ab 1,6 |
|---|---|---|---|---|---|---|
| nicht rechterelevant | 126,1 s | 95,8 s | 79,3 / 104,4 | **1,32** | 1,30 / 1,32 / 1,34 | 0 von 5 |
| rechterelevant | 137,3 s | 111,3 s | 72,8 / 89,9 | **1,23** | 1,06 / 1,18 / 1,36 | 0 von 5 |

Dauer ist die Zeit von der ersten Übernahme bis zum letzten Abschluss, Median aus fünf Läufen. Die vierte
Wiederholung lief bei zeitweise hoher Last deutlich langsamer (ein Worker 198 s und 191 s); daraus stammt das Paar
1,06. Keines der zehn Paare erreicht `SCALING_MIN_SPEEDUP` 1,6.

**Kette.** Zeiten in Millisekunden, p50 / p95, Median der fünf Läufe. „Seriell“ reicht von der erhaltenen Sperre am
Kettenkopf bis zur Antwort auf den Commit. „Anteil“ ist die Summe der seriellen Zeiten durch die Dauer des Laufs.

| Wert | Worker | Commit-Latenz Schreiben | Warten am Kettenkopf | serielle Append-Zeit | Anteil |
|---|---|---|---|---|---|
| nicht rechterelevant | 1 | 3,03 / 4,28 | 0,03 / 0,05 | 3,10 / 4,39 | 26 % |
| nicht rechterelevant | 2 | 3,85 / 5,64 | 0,03 / 1,48 | 3,93 / 5,73 | 42 % |
| rechterelevant | 1 | 3,04 / 3,80 | 0,03 / 0,05 | 3,12 / 3,92 | 25 % |
| rechterelevant | 2 | 3,04 / 3,45 | 0,03 / 0,06 | 3,11 / 3,55 | 29 % |

Ein serieller Anteil `f` hinter einer Sperre begrenzt die Quote auf `min(2, 1 / f)`, weil der andere Worker außerhalb
weiterarbeitet; bei f = 0,26 ist die Schranke 2. Sie bindet in der Basis nicht. Die Gegenprobe in den Stufen: Bei
Alternative A, nicht rechterelevant, ist der Anteil mit einem Worker 0,53, und die Quote ist dennoch 1,76. In der Basis,
nicht rechterelevant, wird jeder Auftrag mit zwei Workern je Worker um rund 6,6 ms länger (Übernahme +2,75,
Abschluss +2,76, schreibende Transaktion +1,08); das Warten am Kettenkopf ist davon rund 0,4 ms. Der Verlust liegt in
längeren Commits, kaum in der Kette. Übernahme und Abschluss halten dabei keine ausschließliche Sperre. Wo die Kette
bindet, trifft die Schranke zu: Mit vier Fäden (§8) ist `f` = 0,99 und die Quote 0,99.

## 6. Zeiten außerhalb und innerhalb der schreibenden Transaktion

Millisekunden, p50 / p95, Median der fünf Läufe der Hauptreihe. nr = nicht rechterelevant, r = rechterelevant.

| Spanne | nr, 1 Worker | nr, 2 Worker | r, 1 Worker | r, 2 Worker |
|---|---|---|---|---|
| Übernahme mit Commit | 3,28 / 4,55 | 6,03 / 7,67 | 3,33 / 4,08 | 6,01 / 7,86 |
| – davon Commit | 3,02 / 3,60 | 5,75 / 7,36 | 3,03 / 3,35 | 5,73 / 6,75 |
| Auswertung, ohne schreibende Transaktion | 1,52 / 2,67 | 1,50 / 3,27 | 1,48 / 2,50 | 1,50 / 3,15 |
| **schreibende Transaktion** | 3,54 / 5,41 | 4,62 / 6,84 | 4,51 / 6,79 | 6,88 / 9,76 |
| – davon Warten auf die Zählersperre | 0,07 / 0,14 | 0,08 / 0,15 | 0,08 / 0,15 | 2,32 / 4,34 |
| – davon Vorteilsprüfung | 0,07 / 0,12 | 0,07 / 0,12 | 0,88 / 1,48 | 0,88 / 2,07 |
| – davon Commit | 3,03 / 4,28 | 3,85 / 5,64 | 3,04 / 3,80 | 3,04 / 3,45 |
| Abschluss mit Commit | 3,33 / 4,81 | 6,09 / 7,76 | 3,38 / 4,17 | 7,22 / 11,42 |
| – davon Commit | 3,02 / 3,71 | 5,75 / 7,39 | 3,02 / 3,34 | 5,35 / 6,32 |
| Warten auf den Zähler in Übernahme und Abschluss | 0,12 / 0,23 | 0,14 / 0,29 | 0,12 / 0,24 | 4,06 / 5,86 |

- Bei einem Worker liegen je Auftrag rund 8 ms außerhalb der schreibenden Transaktion (davon 1,5 ms Auswertung, der
  Rest Übernahme und Abschluss) und 3,5 ms (nr) bzw. 4,5 ms (r) darin.
- **Drei Commits je Auftrag sind rund 9 von 13 ms.** Mit zwei Workern dauern die Commits von Übernahme und Abschluss
  rund 5,7 statt 3,0 ms. Das passt dazu, dass ein Commit auf eine laufende WAL-Ausleitung wartet; untersucht ist es
  nicht. Dieser Anteil ist in SPEC-203 Nr. 2 nicht benannt.
- Rechterelevant kommt das Warten auf die Zählersperre dazu: 2,3 ms vor dem Schreiben und 4,1 ms in Übernahme und
  Abschluss.
- Die Prüfung auf eigene Vorteile kostet hier unter 1 ms, weil ein Umlauf im lokalen Netz sehr kurz ist. Sie liegt
  rechterelevant ganz unter der exklusiven Sperre.

## 7. Ab welcher Arbeit 1,6 hält

Je Stufe drei Läufe mit 500 bis 800 Aufträgen statt fünf mit 10000: eine Sondierung, kein Nachweis. Zeiten sind p50 in
Millisekunden bei einem Worker, nicht rechterelevant / rechterelevant. „Auswertung“ ist die Arbeit außen, „schreibend“
die ganze schreibende Transaktion einschließlich rund 3 ms Commit. In Klammern: Paare ab 1,6.

| Stufe | Auswertung | schreibend | Quote nicht rechterelevant | Quote rechterelevant |
|---|---|---|---|---|
| außen klein: 1 Gruppe, ohne Rechenlast | 0,2 / 0,2 | 3,6 / 4,5 | 1,22 (0/3) | 1,06 (0/3) |
| Basis (Anker, 800 Aufträge) | 1,4 / 1,4 | 3,5 / 4,3 | 1,29 (0/3) | 1,18 (0/3) |
| außen: Rechenlast 5 ms | 5,3 / 5,4 | 3,7 / 4,5 | **1,61 (2/3)** | 1,40 (0/3) |
| außen: Rechenlast 10 ms (Nachtrag) | 10,2 / 10,6 | 3,9 / 4,9 | **1,87 (3/3)** | 1,58 (1/3) |
| außen: Rechenlast 20 ms | 19,4 / 19,5 | 3,8 / 4,6 | **1,98 (3/3)** | **1,80 (3/3)** |
| innen: Prüfung ohne Zuweisungen und Vorabwert | – / 1,6 | – / 3,8 | – | 1,19 (0/3) |
| innen: 100 Zuweisungen einzeln, Vorabwert über 50 Gruppen | – / 1,7 | – / 8,9 | – | 1,02 (0/3) |
| innen: 5 ms Rechenlast in der Transaktion | 1,6 / 1,5 | 8,6 / 9,5 | **1,69 (3/3)** | 1,17 (0/3) |
| außen 20 ms und innen 5 ms | – / 20,1 | – / 9,8 | – | 1,53 (0/3) |

Bei nicht rechterelevanten Werten sieht die Spezifikation keinen Vergleich vor; die 5 ms innen sind dort eine gedachte
Zusatzarbeit unter der geteilten Sperre.

**Was daraus folgt, für diesen Speicher mit rund 3 ms Commit:**

- **Nicht rechterelevant** zählt jede Arbeit neben den Commits, außen wie innen vor dem Kettenkopf. Mit 5 ms
  Rechenlast außen liegt die Quote an der Schwelle (1,61; 2 von 3 Paaren), mit 10 und 20 ms darüber.
- **Rechterelevant** zählt die Arbeit außen. Mit rund 5 ms schreibender Transaktion liegt 1,6 bei etwa 10 ms
  Auswertung an der Schwelle (1,58; 1 von 3 Paaren), 20 ms halten (1,80), 5 ms nicht (1,40). Mit rund 10 ms
  schreibender Transaktion reicht auch 20 ms Auswertung nicht (1,53). Mehr Arbeit innen bei kleiner Auswertung führt
  zu 1,0 bis 1,2. Warum 100 einzeln gelesene Zuweisungen schlechter abschneiden (1,02) als Rechenlast ähnlicher Dauer
  (1,17), ist nicht untersucht.
- In den Reihen mit 20 ms Auswertung und ohne Zusatzarbeit innen stauen sich die Commits der Übernahme nicht mehr
  (3,2 bis 3,5 statt rund 6 ms). Mit 5 ms innen dauert die Übernahme auch bei 20 ms Auswertung 6,0 ms.
- Eine höhere Commit-Latenz verschiebt die Schwellen vermutlich nach oben; gemessen ist das nicht.

## 8. Gebündelte Übernahme, Abschluss in der schreibenden Transaktion, mehrere Fäden

Nachmessung nach dem Review, `synchronous_commit=on`, Basisarbeit wie in §5. Je Faden und Commit werden bis zu
10 fällige Aufträge übernommen (`due` mit `limit`, je Auftrag Compare-and-Set auf die `leaseVersion`), nacheinander
verarbeitet, und jeder schließt in seiner schreibenden Transaktion ab. **2000 statt 10000 Aufträge**, je fünf Läufe, ein
und zwei Replikate abwechselnd; Fremdlast 3,5 bis 8,2.

| Fäden je Replikat | Wert | Aufträge/s 1 / 2 Replikate | Quote der Mediane | Paare min / Median / max | ab 1,6 |
|---|---|---|---|---|---|
| 1 | nicht rechterelevant | 175 / 279 | **1,59** | 1,54 / 1,64 / 1,83 | 3 von 5 |
| 1 | rechterelevant | 144 / 182 | 1,26 | 1,18 / 1,23 / 1,39 | 0 von 5 |
| 4 | nicht rechterelevant | 278 / 274 | 0,99 | 0,97 / 0,98 / 1,01 | 0 von 5 |
| 4 | rechterelevant | 195 / 202 | 1,04 | 0,99 / 1,03 / 1,07 | 0 von 5 |
| 8 | nicht rechterelevant | 255 / 215 | 0,85 | 0,83 / 0,97 / 1,08 | 0 von 5 |
| 8 | rechterelevant | 184 / 177 | 0,96 | 0,84 / 0,99 / 1,25 | 0 von 5 |

| Fäden, Wert, Replikate | Commit Schreiben p50 | Warten am Kettenkopf p50 / p95 | serielle Zeit p50 | Anteil seriell |
|---|---|---|---|---|
| 1, nicht rechterelevant, 1 / 2 | 2,98 / 3,04 | 0,03 / 0,05 und 1,22 / 1,71 | 3,05 / 3,14 | 55 % / 92 % |
| 1, rechterelevant, 1 / 2 | 3,04 / 3,07 | 0,03 / 0,06 und 0,03 / 0,06 | 3,11 / 3,15 | 47 % / 60 % |
| 4, nicht rechterelevant, 1 / 2 | 3,08 / 3,10 | 7,25 / 17,26 und 8,44 / 84,55 | 3,18 / 3,23 | 99 % / 99 % |
| 4, rechterelevant, 1 / 2 | 3,04 / 3,08 | 0,03 / 0,06 und 0,03 / 0,05 | 3,11 / 3,16 | 62 % / 64 % |

- **Kette.** Der Kettenkopf bleibt bis zum Commit gesperrt; je Mandant läuft ein Append nach dem anderen. Auf diesem
  Speicher endet das nahe 280 Aufträgen je Sekunde. Mit vier Fäden ist das mit einem Replikat erreicht.
- **Rechterelevant** hält die exklusive Zählersperre mit vier und acht Fäden rund 95 % der Laufzeit; das Warten auf sie
  liegt je Auftrag bei 12 bis 76 ms (p50).
- **Die Quote misst Reserve, nicht Durchsatz.** Vier Fäden in einem Replikat leisten nicht rechterelevant 278 Aufträge
  je Sekunde, das 3,5-Fache der Hauptreihe, bei Quote 0,99.
- Bei acht Fäden ist der Durchsatz niedriger und streut stark (ein Replikat 172 bis 287 je Sekunde); nicht untersucht.
- Die CPU-Auslastung ist nicht gemessen.

**Eingehalten:**

- SPEC-004 b): Die Übernahme ist festgeschrieben, bevor ein Auftrag verarbeitet wird. Eine zweite Sitzung liest vor
  jeder Auswertung `IN_PROGRESS`, `attempts` 1 und die neue `leaseVersion`; in allen Läufen ohne Abweichung. Gegenprobe
  ohne dieses Festschreiben: 10 Abweichungen bei 10 Bündeln, `FEHL`.
- SPEC-386 Nr. 6: Übernahme und Schreiben nehmen den Rechtezähler als erste Anweisung (geteilt, rechterelevant beim
  Schreiben erhöht), der Kettenkopf bleibt die letzte Sperre. Das folgt aus dem Code; geprüft ist nur der Stand des
  Zählers.

**Preis der Bündelung.** Eine Abweichung von der Spezifikation habe ich nicht gefunden, geprüft ist sie nicht am Port.
Stürzt ein Worker ab, zählt für jeden übernommenen, noch nicht verarbeiteten Auftrag ein Versuch; ein Auftrag, der den
Worker jedes Mal abstürzen lässt, kann so seine Nachbarn mit in die Quarantäne ziehen (`MAX_RECALC_ATTEMPTS`). Diese
Aufträge ruhen bis zum Ablauf der Lease, und die Lease muss das ganze Bündel decken oder verlängert werden. Absturz und
Lease-Ablauf sind nicht gemessen. Andere Bündelgrößen sind nicht gemessen.

## 9. Prüfung des Aufbaus

- Nach jedem Lauf geprüft: alle Aufträge `COMPLETED` mit `attempts` 1, jeder berechnete Wert gleich dem in SQL
  getrennt berechneten Soll, Objektversion genau 2, je Auftrag ein Ereignis und eine Outbox-Zeile, keine offenen
  Urheber, Kette lückenlos mit richtigen Hashes und passendem Kopf, Rechtezähler gleich der Zahl der
  rechterelevanten Änderungen, keine Fehler und keine Versionskonflikte. Alle 158 Läufe der drei Protokolle der Stufe 2
  und alle 64 aus `buendel.txt`: `OK`.
- **Gegenprobe** (in `stufen.txt`): falscher Wert, zweite wirksame Änderung, doppeltes Ereignis, verändertes
  Ereignis, fehlende Outbox-Zeile und offener Auftrag meldet die Prüfung jeweils als `FEHL`, den unveränderten Stand
  als `OK`.
- Die Gegenprobe kam nach der Hauptreihe in `Steuerung.kt` dazu; der Ablauf in `Worker.kt` und `Modell.kt` war für
  Hauptreihe und Stufen gleich.
- Ab `buendel.txt` zählt die Prüfung auch Aufträge, deren Übernahme vor der Verarbeitung nicht sichtbar war
  (`unsichtbar`); Gegenprobe in `buendel-gegenprobe.txt`.
- **Ohne Gegenprobe:** Prüfung der Lease, der Version, die Sperrreihenfolge, der Vorrang der Zählersperre und die
  Zeitmessung selbst.

## 10. Je Zusage

| Zusage | Hält sie im Prototyp? |
|---|---|
| [LH-QA-06](../../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung): 1,6 mit zwei Workern, 10000 Aufträge, Kette aktiv | **Nicht erreicht** bei Basisarbeit: 1,32 / 1,23 (10000 Aufträge), gebündelt höchstens 1,59 / 1,26 (2000 Aufträge, §8). Mit mehr Arbeit je Auftrag bedingt ja (§7) |
| [LH-QA-06](../../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung): ohne Ergebnisabweichung und doppelte wirksame Änderung | Ja in allen Läufen, aber nur auf dem Weg ohne Konflikt, Wiederholung und Absturz (§4) |
| [LH-QA-06](../../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung): Provisionierungsdauer | Nicht gemessen |
| [LH-QA-05](../../../../../spec/lastenheft.md#lh-qa-05--api-performance) | Nicht gemessen; Latenzen sind `slice-036` |
| [LH-QA-13](../../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) | Nur: Kette lückenlos bei zwei Schreibern. Prüfpunkte, Signaturen und Absicherung fehlen |
| [LH-FA-03](../../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) | Nur die Schritte eines Auftrags; Anlage, Wiederholung und Quarantäne fehlen |
| [LH-FA-06](../../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) | Nur: Ereignis atomar mit der Änderung. Keine Policy |
| [LH-FA-50](../../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) | Nur Kosten der Serialisierung über den Rechtezähler; weder Modell noch Abweisung |
| [LH-FA-51](../../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen), [LH-QA-40](../../../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung) | Nichts |

### Nicht haltende Zusage: Alternativen und Preis

Eine Zusage hält nicht: die Quote bei kleiner Arbeit je Auftrag. Basisarbeit; Aufträge je Sekunde mit einem und zwei
Replikaten. A bis C: 800 Aufträge, drei Läufe. D und E: 2000 Aufträge, fünf Läufe (§8).

| Alternative | nicht rechterelevant | rechterelevant | Preis |
|---|---|---|---|
| keine (Anker) | 1,29; 83 → 107 | 1,18; 78 → 92 | – |
| A: Übernahme und Abschluss mit `synchronous_commit=off` | **1,76**; 167 → 294 | 1,18; 147 → 173 | braucht eine Entscheidung, siehe unten |
| B: Abschluss in der schreibenden Transaktion | 1,42; 112 → 159 | 1,26; 97 → 122 | keine Abweichung von der Spezifikation gefunden; allein reicht es nicht |
| C: Übernahme und Abschluss ohne Zählersperre | nicht gemessen | 1,37; 78 → 107 | widerspricht SPEC-386 Nr. 6; reicht nicht |
| A und C zusammen | – | 1,36; 150 → 204 | beide Preise; reicht nicht |
| D: Bündel von 10 und B, ein Faden | 1,59; 175 → 279 | 1,26; 144 → 182 | Versuche der Nachbarn, Lease (§8); knapp nicht erreicht |
| E: D mit vier Fäden | 0,99; 278 → 274 | 1,04; 195 → 202 | höherer Durchsatz, keine Quote |

Bei B streuen die rechterelevanten Paare von 0,84 bis 1,28 (Fremdlast); die Zeile ist schwach.

- **Preis von A:** Nach einem Ausfall der Datenbank können die zuletzt bestätigten Übernahmen und Abschlüsse fehlen.
  Fällt die Datenbank vor der nächsten Ausleitung aus, zählt der Versuch nicht (SPEC-004 b) verlangt ihn persistiert);
  ein Absturz allein des Workers ändert nichts. Ein Auftrag mit verlorenem Abschluss läuft nach Ablauf der Lease erneut
  und muss dabei wirkungslos bleiben; das ist nicht geprüft. Der Port `UnitOfWork` bräuchte eine zweite Art des
  Commits. Das ist eine Entscheidung für Architect und Auftraggeber, keine Einstellung.
- **Nicht gemessen:** A zusammen mit D; andere Bündelgrößen; `commit_delay`; schnellerer Speicher; mehrere Mandanten.
- **Trigger von [ADR-0045](../../0045-aenderungen-zu-eigenen-gunsten.md):** Er verlangt erneute Prüfung, wenn die
  Serialisierung je Mandant die Zielwerte nach
  [LH-QA-06](../../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) verfehlen lässt. Der
  Prototyp legt das für rechterelevante Werte nahe. Eine feinere Sperre als je Mandant berührt zudem SPEC-386 Nr. 6.
  Die andere Möglichkeit ist die Festlegung, dass rechterelevante Neuberechnungen nicht zu den „parallelisierbaren
  Aufträgen“ zählen; dann gibt es für sie keine zugesagte Quote.
- **Trigger von [ADR-0023](../../0023-audit-aufbewahrung-und-manipulationserkennung.md):** Er greift, wenn die
  Lastmessung nach SPEC-203 die Mindest-Beschleunigung verfehlt und das Warten am Kettenkopf der größte Anteil der
  Schreibzeit ist. Im Prototyp trifft beides mit vier Fäden nicht rechterelevant zu (7,3 von 11,2 ms). Diese Messung ist
  nicht die nach SPEC-203; ob der Trigger gilt, entscheidet der Architect.
- **Benannte Lücke:** SPEC-203 Nr. 2 und SPEC-190 legen nicht fest: die Arbeit je Auftrag, ob der Wert rechterelevant
  ist, wie viele Aufträge ein Replikat zugleich bearbeitet und in wie vielen Mandanten die Aufträge liegen. Das
  Lastprofil in einem Mandanten nennt SPEC-203 Nr. 1, für Nr. 2 steht dazu nichts. Derselbe Prototyp liegt je nach den
  ersten drei Größen zwischen 0,85 und 1,98.

## 11. Restunsicherheit und offene Fragen

- **Arbeit je Auftrag:** unbekannt. Policy, Regeln, echter Vergleich und mehrere Urheber fehlen; sie entscheiden
  über das Ergebnis.
- **Speicher:** Commit-Latenz rund 3 ms auf diesem Rechner; der CI-Runner aus SPEC-188 kann anders liegen. Stufe 1 maß
  auf demselben Rechner 3,3 bis 7 ms.
- **Netz:** Umläufe sind hier sehr billig. Mit einer entfernten Datenbank wachsen Auswertung und schreibende
  Transaktion; rechterelevant wirkt Letzteres gegen die Quote.
- **Fremdlast:** nicht kontrolliert. Die Wiederholungen streuen in der Hauptreihe bis zum Faktor 1,7 in der Dauer; die
  Quoten nicht rechterelevant blieben dabei zwischen 1,30 und 1,34, rechterelevant zwischen 1,06 und 1,36.
- **Gleichzeitige Mutationen** von Nutzern desselben Mandanten konkurrieren um Zähler, Kettenkopf und Commit; nicht
  gemessen.
- **Zählersperre:** hier eine Advisory-Sperre mit Vorrang. Ein Adapter mit Zeilensperren verhält sich anders.
- **Fäden und Bündel:** gemessen sind 1, 4 und 8 Fäden bei Bündeln von 10 (§8); andere Größen nicht. Die Stufen in §7
  gelten für einen Faden und drei Commits.
- Das Risiko in §6 des Slice-Plans („1,6 verlangt rechnerisch höchstens 25 Prozent“) ruht auf dem Modell von Amdahl,
  das für eine Sperre nicht gilt (§5); an ihm lässt es sich nicht als eingetreten schließen.
- [ADR-0023](../../0023-audit-aufbewahrung-und-manipulationserkennung.md) nennt unter „Belege“ nur die Messung mit
  reinem SQL; ob sie sich auf diese Probe stützt, entscheidet der Architect.

## Nachtrag nach der Nachschau (2026-12-01)

Diese Punkte gehen den Aussagen weiter oben vor; nachgemessen wird nicht.

- **Nicht rechterelevant, gebündelt, ein Faden: nicht entschieden.** Die Quote der Mediane ist 1,595, drei von fünf
  Paaren erreichen 1,6, gemessen sind 2000 statt 10000 Aufträge unter Fremdlast. Der Abstand zur Schwelle ist kleiner
  als die Streuung. Für diese Werte ist
  [LH-QA-06](../../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) weder nachgewiesen noch
  widerlegt; für rechterelevante Werte ist die
  Quote verfehlt.
- Schon in diesem Zuschnitt begrenzt die Audit-Kette des Mandanten (zwei Replikate 279 Aufträge je Sekunde, serieller
  Anteil 0,92), nicht erst bei vier oder acht Fäden.
- Die gebündelten Reihen führen je Auftrag eine zusätzliche Prüfabfrage innerhalb der gemessenen Dauer aus.
- Den Stand, mit dem Hauptreihe, Stufen und Nachtrag liefen, hält allein Commit `1762d32`.
- Berichtigung und Nachmessung sind reviewt in `2026-12-01-slice-001-nachschau.md` (Archiv
  `docs/plan/planning/done/wave-001-geruest-und-gates/archive.zip`).


# Messbericht slice-001: Neuberechnung mit einem und zwei Workern

Beleg zu [`slice-001`](in-progress/slice-001-prototyp-leistung-autorisierung.md), Stufe 2. Gemessen ist ein
Wegwerf-Prototyp in Kotlin ohne Ports und ohne Policy-Modell des Frameworks. Er weist keine Zusage für das spätere
Produkt nach. Noch nicht reviewt.

**Datum:** 2026-12-01.
**Beleg:** [`docs/plan/adr/belege/0023/`](../adr/belege/0023/README.md), Unterverzeichnis `neuberechnung-kotlin-pg19/`.
**Protokolle:** [`hauptreihe.txt`](../adr/belege/0023/neuberechnung-kotlin-pg19/protokoll/hauptreihe.txt),
[`stufen.txt`](../adr/belege/0023/neuberechnung-kotlin-pg19/protokoll/stufen.txt),
[`nachtrag.txt`](../adr/belege/0023/neuberechnung-kotlin-pg19/protokoll/nachtrag.txt).
**Bezug:** [LH-QA-06](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung),
[LH-QA-05](../../../spec/lastenheft.md#lh-qa-05--api-performance),
[LH-FA-03.a](../../../spec/specification.md#lh-fa-03a--recalculation),
[ADR-0023](../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
[ADR-0045](../adr/0045-aenderungen-zu-eigenen-gunsten.md); SPEC-004, SPEC-123, SPEC-188, SPEC-190, SPEC-203 Nr. 2,
SPEC-386 Nr. 6 bis 9, SPEC-404, SPEC-440 Nr. 5. Vorlauf: [Stufe 1](messbericht-slice-001-stufe-1.md).

## 1. Ergebnis in Kürze

- **10000 Aufträge, zwei Worker: 1,6 wird bei der Basisarbeit nicht erreicht** – 1,32 für nicht rechterelevante und
  1,23 für rechterelevante Werte (Median aus je fünf Läufen).
- Der Kettenkopf allein ist rund 25 % serielle Zeit. Begrenzend sind **drei Commits je Auftrag** (rund 9 von 13 ms)
  und, rechterelevant, die exklusive Zählersperre.
- **Ob 1,6 hält, hängt an der Arbeit je Auftrag** (Sondierung mit weniger Aufträgen). Nicht rechterelevant: bei 5 ms
  Rechenlast knapp (1,61), bei 10 ms 1,87. Rechterelevant: bei 10 ms Auswertung außen an der Schwelle (1,58), bei
  20 ms 1,80, aber nur 1,53, wenn zugleich die schreibende Transaktion rund 10 ms dauert.
- Bei Basisarbeit erreicht allein eine Alternative 1,6, und nur nicht rechterelevant (1,76): Übernahme und Abschluss
  ohne synchrones Ausleiten. Rechterelevant hält keine gemessene.
- SPEC-203 Nr. 2 legt die Arbeit je Auftrag nicht fest: Ob das Gate besteht, hängt damit am Regelpaket und am Bestand
  des Datensatzes.

## 2. Messumgebung

| Merkmal | Wert |
|---|---|
| Datenbank | PostgreSQL 19.0, Image per Digest, 4 GB, kein Swap |
| Worker | zwei eigene JVMs (Temurin 21.0.13.1, Image per Digest), je `-Xmx512m`; Kotlin 2.2.20, JDBC 42.7.7 |
| CPU | Datenbank und beide Worker teilen per `cpuset` 3 vCPU (drei physische Kerne, SPEC-188); Steuerung eigener Kern |
| Haltbarkeit | `fsync=on`, `synchronous_commit=on`, `full_page_writes=on`, `wal_sync_method=fdatasync` |
| Isolation und Puffer | `read committed`, `shared_buffers=128MB`, `max_wal_size=1GB` |
| Netz | internes Docker-Netz auf einem Rechner; ein Umlauf liegt weit unter einer Millisekunde |
| Rechner | i9-13900H, 20 CPUs, **nicht frei**: Container anderer Projekte liefen mit, zeitweise fremde Lastschleifen |
| Last (1 min) | je Lauf vor- und nachher protokolliert; Hauptreihe 2,7 bis 21,4, Stufen 2,4 bis 14,2 |
| Bestand | 10000 Auftragsobjekte mit je 50 Gruppenbeziehungen, 500 Gruppen, 20 handelnde Identitäten, 100 Rollen |

Der Lastgenerator aus SPEC-188 entfällt: Die Aufträge liegen vor dem Lauf bereit. Der Rechner ist nicht der CI-Runner
aus SPEC-188.

## 3. Was nachgebildet ist

Je Auftrag drei Commits in der Reihenfolge der Sicht (Berechnung) und nach SPEC-386 Nr. 6:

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

Mit dem Anteil bei einem Worker sagt Amdahl (`2 / (1 + f)`) rund 1,6 voraus. Gemessen ist weniger: Die Kette ist
nicht der einzige serielle Teil (§6).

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
- Bei 20 ms Auswertung stauen sich die Commits der Übernahme nicht mehr (3,2 bis 3,5 statt rund 6 ms Übernahme).
- Eine höhere Commit-Latenz verschiebt die Schwellen vermutlich nach oben; gemessen ist das nicht.

## 8. Prüfung des Aufbaus

- Nach jedem Lauf geprüft: alle Aufträge `COMPLETED` mit `attempts` 1, jeder berechnete Wert gleich dem in SQL
  getrennt berechneten Soll, Objektversion genau 2, je Auftrag ein Ereignis und eine Outbox-Zeile, keine offenen
  Urheber, Kette lückenlos mit richtigen Hashes und passendem Kopf, Rechtezähler gleich der Zahl der
  rechterelevanten Änderungen, keine Fehler und keine Versionskonflikte. Alle 158 Läufe der drei Protokolle: `OK`.
- **Gegenprobe** (in `stufen.txt`): falscher Wert, zweite wirksame Änderung, doppeltes Ereignis, verändertes
  Ereignis, fehlende Outbox-Zeile und offener Auftrag meldet die Prüfung jeweils als `FEHL`, den unveränderten Stand
  als `OK`.
- Die Gegenprobe kam nach der Hauptreihe in `Steuerung.kt` dazu; `Worker.kt` und `Modell.kt` sind für beide gleich.
- **Ohne Gegenprobe:** Prüfung der Lease, der Version, der Vorrang der Zählersperre und die Zeitmessung selbst.

## 9. Je Zusage

| Zusage | Hält sie im Prototyp? |
|---|---|
| [LH-QA-06](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung): 1,6 mit zwei Workern, 10000 Aufträge, Kette aktiv | **Nein** bei der Basisarbeit: 1,32 (nicht rechterelevant), 1,23 (rechterelevant). Mit mehr Arbeit je Auftrag bedingt ja (§7) |
| [LH-QA-06](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung): ohne Ergebnisabweichung und doppelte wirksame Änderung | Ja in allen Läufen, aber nur auf dem Weg ohne Konflikt, Wiederholung und Absturz (§4) |
| [LH-QA-06](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung): Provisionierungsdauer | Nicht gemessen |
| [LH-QA-05](../../../spec/lastenheft.md#lh-qa-05--api-performance) | Nicht gemessen; Latenzen sind `slice-036` |
| [LH-QA-13](../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) | Nur: Kette lückenlos bei zwei Schreibern. Prüfpunkte, Signaturen und Absicherung fehlen |
| [LH-FA-03](../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) | Nur die Schritte eines Auftrags; Anlage, Wiederholung und Quarantäne fehlen |
| [LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) | Nur: Ereignis atomar mit der Änderung. Keine Policy |
| [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) | Nur Kosten der Serialisierung über den Rechtezähler; weder Modell noch Abweisung |
| [LH-FA-51](../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen), [LH-QA-40](../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung) | Nichts |

### Nicht haltende Zusage: Alternativen und Preis

Eine Zusage hält nicht: die Quote bei kleiner Arbeit je Auftrag. Gemessen bei Basisarbeit, 800 Aufträge,
drei Läufe; Aufträge je Sekunde mit einem und zwei Workern.

| Alternative | nicht rechterelevant | rechterelevant | Preis |
|---|---|---|---|
| keine (Anker) | 1,29; 83 → 107 | 1,18; 78 → 92 | – |
| A: Übernahme und Abschluss mit `synchronous_commit=off` | **1,76**; 167 → 294 | 1,18; 147 → 173 | siehe unten |
| B: Abschluss in der schreibenden Transaktion | 1,42; 112 → 159 | 1,26; 97 → 122 | weicht vom Ablauf der Sicht ab; reicht nicht |
| C: Übernahme und Abschluss ohne Zählersperre | nicht gemessen | 1,37; 78 → 107 | widerspricht SPEC-386 Nr. 6; reicht nicht |
| A und C zusammen | – | 1,36; 150 → 204 | beide Preise; reicht nicht |

Bei B streuen die rechterelevanten Paare von 0,84 bis 1,28 (Fremdlast); die Zeile ist schwach.

- **Preis von A:** Nach einem Ausfall der Datenbank können die zuletzt bestätigten Übernahmen und Abschlüsse fehlen.
  Fällt die Datenbank vor der nächsten Ausleitung aus, zählt der Versuch nicht (SPEC-004 b) verlangt ihn persistiert);
  ein Absturz allein des Workers ändert nichts. Ein Auftrag mit verlorenem Abschluss läuft nach Ablauf der Lease erneut
  und muss dabei wirkungslos bleiben; das ist nicht geprüft. Der Port `UnitOfWork` bräuchte eine zweite Art des
  Commits. Das ist eine Entscheidung für Architect und Auftraggeber, keine Einstellung.
- **Rechterelevant hält keine gemessene Alternative bei Basisarbeit.** Offen und nicht gemessen: Übernahme mehrerer
  Aufträge in einem Commit; `commit_delay`; schnellerer Speicher; eine feinere Sperre als je Mandant (berührt
  [ADR-0045](../adr/0045-aenderungen-zu-eigenen-gunsten.md)); oder die Festlegung, dass rechterelevante
  Neuberechnungen nicht zu den „parallelisierbaren Aufträgen“ zählen. Der Preis der letzten: für sie gibt es dann
  keine zugesagte Quote.
- **Benannte Lücke:** SPEC-203 Nr. 2 und SPEC-190 legen weder die Arbeit je Auftrag fest noch, ob der Wert
  rechterelevant ist. Derselbe Prototyp liegt je nach diesen beiden Größen zwischen 1,02 und 1,98.

## 10. Restunsicherheit und offene Fragen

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
- **Worker:** je Replikat ein Faden. Parallelität innerhalb eines Replikats ist nicht gemessen.
- [ADR-0023](../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) nennt unter „Belege“ nur die Messung mit
  reinem SQL; ob sie sich auf diese Probe stützt, entscheidet der Architect.

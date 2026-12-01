# Verifikation slice-036: Latenzen von Autorisierung und Audit im Lastprofil — 2026-12-01

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§3) und die
Spezifikation, nicht gegen den Diff; das hat das Review getan.

**Gegenstand:** `slice-036`, Commits `32faf4f` bis `eed1cc5` auf `main`, Stand `eed1cc5`. Der Gegenstand ist ein
Wegwerf-Prototyp mit Messbericht, kein Code des Frameworks. Eine Implementer-Datei liegt nicht vor; die Behauptung
sind DoD, Messbericht, Protokolle und die Commit-Folge.

**Maschinen:** Verifier auf `open-iam-w1`; Implementer und Reviewer liefen auf `open-iam-w2`. Ohne Anteil an Code,
Messung, Review oder ADR.

**Läufe:** Den Hauptlauf (rund 85 Minuten, 1.000.000 Objekte) habe ich nicht wiederholt. Gelaufen ist ein Probelauf
mit 20.000 Objekten in einem Klon außerhalb des Arbeitsbaums (Abschnitt Probelauf). Die Zahlen des Berichts sind gegen
die abgelegten Protokolle nachgerechnet.

**Modell:** claude-opus-5-5 · **Datum:** 2026-12-01

**Eingang:**

- Slice-Plan `slice-036` (§1, §2, §3, §6), Stand `eed1cc5`
- [Messbericht](../plan/adr/belege/0023/messbericht-slice-036.md), Beleg-Index `docs/plan/adr/belege/0023/README.md`,
  Protokolle `latenz-kotlin-pg19/protokoll/hauptlauf.txt` und `nachmessung.txt`, Quelltext unter
  `docs/plan/adr/belege/0023/latenz-kotlin-pg19/`
- Review [2026-12-01-slice-036.md](2026-12-01-slice-036.md) (F-1 bis F-14; er nennt noch den alten Pfad des Berichts)
- [LH-QA-05](../../spec/lastenheft.md#lh-qa-05--api-performance),
  [LH-QA-40](../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung),
  [LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) (soweit im Slice genannt),
  [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) e) und f)
- `SPEC-203` Nr. 1 und Nr. 7, `SPEC-385` Nr. 10, `SPEC-386` Nr. 4 bis 6, `SPEC-188`, `SPEC-189`, `SPEC-190`,
  `SPEC-284`, `SPEC-285`, `SPEC-123`, `SPEC-399` a), `SPEC-400` Anm. 4, `SPEC-404` Nr. 3; zur Einordnung der
  Reihenfolge `SPEC-440` Nr. 5
- [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
  [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md); Ablage nach
  [MR-001](../../harness/conventions/MR-001-belege-der-adrs.md)
- `AGENTS.md` §3

## Urteil

**Die beiden Liefer-Punkte der DoD sind belegt.** Jede Zahl in §1, §3, §5 und §6 des Berichts, die ich gegen die
Protokolle gehalten habe, stimmt; das Lastprofil entspricht `SPEC-189` in Bestand, Mischung, Rate, Dauer und
Verteilung, und jede Abweichung des Aufbaus von `SPEC-188` und `SPEC-203` Nr. 1 ist im Bericht benannt. Die
Policy-Entscheidung läuft im abgelegten Stand in der ändernden Transaktion unter dem Rechtezähler, wie `SPEC-385`
Nr. 10 und die Reihenfolge nach `SPEC-440` Nr. 5 es verlangen. Von den Befunden des Reviews sind zwölf behoben und
einer übergeben; F-5 ist zur Hälfte behoben (V-1). Kein Befund über LOW. Der Probelauf startet, lädt über die Ports,
liefert alle Größen des Berichts und räumt auf.

Vor der Closure: V-1 bis V-4 brauchen einen Ausgang, die Closure-Pflichten in §2 sind offen.

## DoD je Punkt

| DoD-Punkt | Urteil | Beleg |
|---|---|---|
| Latenzen im Lastprofil auf einem über die Ports geladenen Bestand: Mutation mit Vorteilsprüfung, Zielvergleich, Vorabberechnung und Zähler gegen `API_MUTATION_P95_MS`, Lesen gegen `API_READ_P95_MS`, Einzelentscheidung, Stapel, beide Listen | bestätigt | Tabelle Zahlen und Lastprofil unten; Ladeweg allein über `POST /v1/objects`, `/v1/relations`, `/v1/principal-links` (`hauptlauf.txt` Z. 14–36); Mutation in `Anwendung.kt` `aendern` und `pruefen` mit Zähler, Entscheidung, Vorabberechnung, Zielvergleich, Historie, Outbox, Kette; Abfragen in `nachmessung.txt` Z. 46–60 |
| Bericht nennt je Zusage, ob sie hält; für jede, die nicht hält, Alternative und Preis | bestätigt (Lücke V-3) | Bericht §7: [LH-QA-05](../../spec/lastenheft.md#lh-qa-05--api-performance) Lesen und Mutation, [LH-QA-40](../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung), [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) e), [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität), `SPEC-203` Nr. 1, je mit „im Prototyp“ und Einschränkung. Keine gemessene Zusage hält nicht. [LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) aus dem Bezug fehlt (V-3) |
| `make gates` grün | bestätigt | Exit 0 auf `eed1cc5` mit diesem Bericht (Tabelle Sensoren) |
| Review durchgeführt, Report liegt vor, kein Self-Review | bestätigt bis `a577cb9` | Report liegt vor, frischer Kontext; `97f6552` hat keinen Report (V-4) |
| Doku-Update, falls ein öffentlicher Vertrag berührt ist | bestätigt (nicht berührt) | Kein Vertrag berührt; `spec/` und `docs/plan/adr/0*.md` in keinem Commit geändert. Der Beleg-Index ist nachgezogen |
| Closure-Notiz mit Lerneintrag | offen bis Closure | §7 „offen bis zur Closure“ |
| Beobachtungs-Register fortgeschrieben oder „keine Beobachtung“ | offen bis Closure | — |
| Jedes Risiko aus §6 mit Ausgang | offen bis Closure | zwei Risiken, je „Ausgang: bei Closure“; der Bericht trägt Stoff für beide (Ladeweg 39 Minuten, §3; große Änderungen nicht gemessen, §8) |
| Drei Paarungen | offen bis Closure der Welle | — |

## Zahlen gegen die Protokolle

Gerundet wie im Bericht; „N“ meint `nachmessung.txt`, „H“ `hauptlauf.txt`.

| Aussage im Bericht | Protokoll | Ergebnis |
|---|---|---|
| §5 Nachmessung Lesen / Ändern, beide Läufe: n, p50, p95, p99, max | N Z. 23 f., 37 f. | trägt (alle 20 Werte) |
| §5 Hauptlauf, beide Läufe | H Z. 45 f., 58 f. | trägt (alle 20 Werte) |
| §5 Anteile am Server, beide Spalten, einschließlich Haltezeit 8,58 / 11,59 | N Z. 25, 39 | trägt |
| 90.000 Anfragen in 900 s, 100,0/s, Fehler 0, Mischung 90/10 | N Z. 18, 21 f., 32, 35 f. (81.015 + 8985) | trägt |
| Faktor 55 und 35 (200/3,61; 500/14,30) | — | trägt |
| Entscheidung unter dem Zähler: Median 0,7 ms langsamer | 10,64 − 9,96 (Client) | trägt |
| Client minus Server rund 1 ms bzw. 1,4 ms | 2,71 − 1,73; 10,64 − 9,27 | trägt |
| §1 rund 115 Befehle/s (bei p95 rund 85) | 1000/8,58 = 117; 1000/11,59 = 86 | Arithmetik trägt; Aussage siehe V-1 |
| §8 Zähler rund 9 % gehalten | 10 × 8,58 ms | Arithmetik trägt; Aussage siehe V-1 |
| Provisionierungsauftrag 9,9 bzw. 10,2 % | (3649 − 2761)/8985; (4683 − 3781)/8844 | trägt |
| Aufwand 38 bis 39 | N Z. 25 `pruefung:aufwand` (Werte/1000) | trägt |
| §6 Abfragen: n, p50 bis max, Treffer, 1085 Runden, 2170 = 2 × 1085, 217 = 1085/5, 5425 = 5 × 1085 | N Z. 46–60 | trägt (Treffer Objektliste Ändern bis 2002, Bericht „2000“) |
| §6 Hintergrund ohne Warmup: Lesen p95 4,0, Ändern p95 15,2 | N Z. 61 f.; n 81.167 + 8867 ≈ 900 s × 100/s | trägt |
| Stapel rund 40 Einzelentscheidungen | 90,96/2,16 = 42 | trägt |
| §3 Ladeschritte, Raten, 2147 s, 466/s, 73 s, 111 s, 8977/s, 2349 s | H Z. 15–36 | trägt |
| §3 Stand 1.011.120 / 1.051.180 / 2.041.120 / 1.031.120, 2,8 GB | H Z. 35; Objekte = 10⁶ + 1000 + 100 + 10.000 + 20 | trägt |
| `verifyChain` 2.041.120 (4,4 s) und 2.115.278 (4,8 s) | H Z. 34; N Z. 34, 41 | trägt; „nach jedem Lauf“ siehe V-2 |
| §2 Last 1,5/1,7 und 1,0/2,4, Einstellungen der Datenbank, Zuteilung | H Z. 2–11, 85; N Z. 2–11, 65 | trägt |
| Hauptlauf rund 85 Minuten | 09:03:34 bis 10:28:11 | trägt |

## Lastprofil gegen `SPEC-189` und `SPEC-203` Nr. 1

| Vorgabe | Prototyp | Stand |
|---|---|---|
| 1.000.000 Objekte zu je 10 Attributen | `Bestand.objektEigenschaften`: neun gespeicherte plus `gesperrt` (berechnet); `OBJEKTE=1000000` (Protokoll Z. 3) | konform |
| 90 % Lesen, 10 % Schreiben | `Last.kt` `zufall.nextInt(10) != 0`; gemessen 90,0 / 10,0 % | konform |
| 100 Requests/s, 15 min nach Warmup | Takt 10 ms, offen; 900 s nach 120 s Warmup und `pg_prewarm` | konform |
| gleichverteilt über alle Objekte | `zufallsObjekt`: gleichverteilt über die Objekte ohne Sperrkennzeichen (99 %) | Abweichung benannt (Bericht §3) |
| jede zehnte Mutation erzeugt einen Provisionierungsauftrag | `zielrelevant` an 10 % der Objekte; 9,9 / 10,2 % | konform |
| Policy aus `PERF_POLICY_PROFILE` (`SPEC-400` Anm. 4) | 1000 Einheiten in 10 Bäumen 1 + 3 + 12 + 84, 100 Gruppen in zwei Ebenen, 10.000 Identitäten, 20 Rollenregeln, E1/E2, V1/V2, zwei Bedingungen; Anfragen nur von berechtigten Principals | konform; V2 nur beim Ändern, benannt (Bericht §3) |
| ein Mandant | ein Mandant | konform |
| Umgebung `SPEC-188` | VM mit 8 vCPU, `cpuset` 3 + 1, kein CI-Runner | Abweichung benannt (§2, §8) |
| Kette mit Prüfpunkten, Aufträge und Ereignisse vor dem Warmup verarbeitet | ohne Prüfpunkte; Neuberechnung verarbeitet, Outbox nicht | Abweichung benannt (§4, §7) |
| Bericht nennt Commit-Latenz und Wartezeit am Kettenkopf | §5 Tabelle | konform |
| Protokoll nennt die Zusammensetzung des Modells (auch `SPEC-399` a)) | allein der Bericht §3 nennt sie | V-6 |

## Entscheidungs-Konformität

| Entscheidung bzw. Regel | Ergebnis |
|---|---|
| `SPEC-385` Nr. 10 (Lesestand in der ändernden Transaktion vor ihrem ersten Schreiben) | gehalten im abgelegten Stand: `aendern` nimmt Zähler, Mandantensatz und `commandId` (`beginnen`), dann Objektzeile `FOR UPDATE` und `erlauben` in derselben Verbindung ohne Commit, dann Version, Prüfung, Schreiben. Das entspricht `SPEC-440` Nr. 5 a) bis g). Der Hauptlauf lief mit dem früheren Stand (eigene Lesetransaktion); der Bericht §4 sagt es |
| `SPEC-386` Nr. 6 (Zähler als erste Anweisung, Sperrreihenfolge) | gehalten: exklusiv bei Stufe, geteilt sonst; Reihenfolge Zähler, Mandant, `commandId`, Objekt, Kettenkopf; Neuberechnung exklusiv. Rechtezähler im Lauf „nicht“ unverändert (N Z. 33 f.) |
| `SPEC-386` Nr. 4 und Nr. 5, `SPEC-404` Nr. 3 | als Teilmenge nachgebildet; Aufwand als Konstantenzählung, im Bericht §4 benannt |
| `SPEC-123`, [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) | Kette mit SHA-256 über Inhalt und Vorgänger, Kettenkopf als letzte Sperre, `verifyChain` in SQL; ohne Prüfpunkte und Signaturen (benannt) |
| [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) | Prüfung auf eigene Vorteile in der Transaktion unter dem exklusiven Zähler; Abweisung im Lauf nicht ausgelöst (Profil setzt `stufe` 0 bis 98, nie gesperrt), benannt |
| `SPEC-284`, `SPEC-285` (`FAIL` ab Zielwert) | `Last.kt` `< 200.0` bzw. `< 500.0` |
| [MR-001](../../harness/conventions/MR-001-belege-der-adrs.md), Regeln der Ablage | gehalten: Bericht als `messbericht-*.md` unter `0023/`; Images per Digest; `trap` räumt auf; zwei Stände im Beleg-Index benannt |
| `AGENTS.md` §3.2 Suppression | gehalten: kein `@Suppress`/`@SuppressWarnings` im Prototyp |
| §3.3 `git mv` | gehalten: `eb5234a` reiner Move (R100), Verweise in `eed1cc5` |
| §3.5 Accepted-ADRs, Spec-Straten | gehalten: kein Commit des Slice berührt `spec/` oder eine ADR-Datei |
| §3.1 gepinnte Werkzeuge | gehalten: Maven-, Temurin- und PostgreSQL-Image je per Digest; Kotlin- und Bibliotheksversionen fest in `pom.xml` |
| Kennungen in Commits | gehalten: jeder Commit nennt `slice-036`, die Inhalts-Commits zusätzlich `LH-*`, `ADR-*` oder `MR-*` |

## Plan gegen Code

| Plan §3 | Code | Stand |
|---|---|---|
| Prototyp in Kotlin unter `latenz-kotlin-pg19/`, Maven-Image, Compose, Digests; kein Gradle-Projekt | wie geplant | konform |
| Driving Ports: Objekt anlegen mit Relation, lesen, ändern mit Version, Relation, Einzelentscheidung, Stapel, beide Listen; signiertes Token | `Anwendung.bedienen`: alle acht, RS256 je Aufruf; zusätzlich `/v1/principal-links` für den Ladeweg | konform |
| Umgebung 3 + 1 Kerne | `compose.yaml` `cpuset` | konform |
| Bestand allein über die Ports | `Last.laden`; `schema.sql` legt nur Mandant, Zähler und Kettenkopf an | konform |
| Modell 20 + 2 + 2 + 2 | `Anwendung.entscheiden`, `Bestand` | konform |
| Mutation: Zähler, Prüfung vorher/nachher, Zielvergleich, Vorabberechnung, Version, Outbox, Kette, jede zehnte Provisionierung | `aendern`, `pruefen`, `abschliessen` | konform; dazu `commandId` und Versionshistorie aus F-3 |
| Läufe je 15 Minuten nach Warmup, relevant, nicht relevant, Abfragen | Nachmessung: alle drei 900 s nach 120 s | konform (Hauptlauf Abfragen 600 s, benannt) |
| Bericht nennt Nachgebildetes und Nicht-Nachgebildetes | Bericht §4 | konform |
| Messbericht unter `docs/plan/adr/belege/` | nach `eb5234a` unter `0023/` | konform |
| nicht in §3: Neuberechnungs-Faden, `/intern/*` (Vorwärmen, Messwerte, Stand, Versionen, Kettenprüfung, Pflege) | Messwerkzeug und Verarbeitung der Aufträge nach `SPEC-203` Nr. 1 | von §1 nicht ausgeschlossen |

§1 ist eingehalten: keine Skalierung mit Workern, kein produktiver Code.

## Befunde des Reviews

| Befund | Urteil | Beleg |
|---|---|---|
| F-1 (MEDIUM) Laderate als Obergrenze | behoben | §8 rechnet mit der gemessenen Haltezeit (`zaehler-halten`, N Z. 25), nicht mit der Laderate; der Zusammenhang zur Laderate ist umgekehrt benannt. Rest siehe V-1 |
| F-2 (MEDIUM) Entscheidung vor der Transaktion | behoben | `Anwendung.kt` `aendern`; Nachmessung mit diesem Stand; §4 „Zwei Stände“ |
| F-3 (MEDIUM) Nicht Nachgebildetes unvollständig | behoben bzw. benannt | `commandId` beim `PATCH` (`X-Command-Id`, `INSERT INTO befehl`) und `objekt_historie` gebaut; Versionserhöhung der Neuberechnung (`SPEC-440` Nr. 2 a)) in §4 benannt, samt Folge „kein Versionskonflikt“ |
| F-4 (MEDIUM) Urteil ohne „im Prototyp“ | behoben | §7 [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) und `SPEC-203` Nr. 1 mit „im Prototyp“, Prüfpunkte und Outbox genannt |
| F-5 (LOW) „3 %“ nicht ableitbar | zur Hälfte behoben | Rechnung steht (10 × 8,6 ms); die exklusiven Haltungen der Neuberechnung, die F-5 nennt, fehlen weiter (V-1) |
| F-6 (LOW) vier Zahlen | behoben | 2.041.120 / 2.115.278 mit Zeitpunkt, 38 bis 39, 9,9 / 10,2 %, Rollen als eigene Zeile |
| F-7 (LOW) Kurzfassung zu weit | behoben | §1 trennt Beziehungsweg und Rolle, nennt eine Liste und eine Richtung |
| F-8 (LOW) Wirkrichtung | behoben | §8 „die Laderate sinkt und die Haltezeit des Zählers steigt“ |
| F-9 (LOW) Warmup im Hintergrund | behoben | `Last.kt` `messAb`; Nachmessung n = 90.034 für 900 s |
| F-10 (LOW) Abfragen 600 s statt 900 s | behoben | Nachmessung `abfragen:900:120` (N Z. 42), wie §3 |
| F-11 (LOW) zwei Kommentare | behoben | `Anwendung.kt` `anlegen` und `Last.kt` Abfragen beschreiben den Code |
| F-12 (INFO) Nebenlast nur im Bericht | übergeben (ausgewiesen) | §2 sagt „Nicht im Protokoll“ und nennt Zeiten; für mich nicht nachprüfbar |
| F-13 (INFO) Aufwand als Konstanten | behoben | §4 „Aufwand der Prüfung“ |
| F-14 (INFO) V2 nur beim Ändern | behoben | §3 Modelltabelle |

## Befunde

| ID | Schwere | Befund | Quelle | Pfad | Fehlerbild |
|---|---|---|---|---|---|
| V-1 | LOW | §8 „rund 9 % der Zeit gehalten (10 × 8,6 ms)“ und die Obergrenze „rund 115 rechterelevante Befehle je Sekunde (Kehrwert der Haltezeit p50)“ zählen nur die Änderungen. Den exklusiven Zähler nimmt auch die Neuberechnung, die jede Änderung der Stufe auslöst: Im Lauf `relevant-2` stieg der Zähler um 14.614 bei 8985 Änderungen, also 5629 Bündel (6,3 je Sekunde). Ihre Haltezeit misst der Prototyp nicht (`neuberechnen` ruft `abschliessen` nicht). Die Obergrenze liegt darunter, um einen ungemessenen Anteil; der Kehrwert des Medians statt des Mittelwerts verschiebt sie in dieselbe Richtung. | `SPEC-386` Nr. 6, Review F-5 | Bericht §8 · „Bei 10 rechterelevanten Änderungen je Sekunde ist der exklusive Zähler rund 9 % der Zeit gehalten“; `Anwendung.kt` · `neuberechnen` | Wer die Grenze je Mandant plant, nimmt 115/s für Änderungen samt Neuberechnung |
| V-2 | LOW | §5 „`verifyChain` ist nach jedem Lauf `OK`“ — die Abfragen-Phase, der dritte Lauf mit rund 8900 rechterelevanten Änderungen und ihren Neuberechnungen, prüft die Kette nicht (`Last.abfragen` ohne `pruefen`; keine Zeile `KETTE` danach, in beiden Protokollen). §8 „Warten auf Zähler und Kettenkopf bleibt unter 1 ms p95“ gilt für die beiden Profilläufe; im Abfragen-Lauf der Nachmessung ist `zaehler-warten` p95 1,023 ms. | `SPEC-203` Nr. 1 | Bericht §5 · „`verifyChain` ist nach jedem Lauf `OK`“; §8 · „bleibt unter 1 ms p95“; N Z. 63 | Aussage weiter als der Beleg |
| V-3 | LOW | Der Slice nennt [LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) im Bezug; Bericht §7 sagt nicht, dass sie hier nicht gemessen ist (Provisionierungsdauer nach `SPEC-203` Nr. 3: Aufträge werden nicht verarbeitet; Skalierung: `slice-001`). Die DoD fragt je Zusage. | DoD §2 Punkt 2 | Bericht §7; Slice-Kopf `Bezug:` | Eine Zusage aus dem Bezug ohne Zeile; wer §7 liest, weiß nicht, ob sie geprüft ist |
| V-4 | LOW | `97f6552` (Entscheidung in der Transaktion, `commandId`, Historie, Haltezeit, Nachmessung, Bericht neu) hat keinen Review-Report; der Report deckt den Stand bis `a577cb9`. Diese Verifikation prüft die Befunde, eine Nachschau ersetzt sie nicht. | DoD §2 „Review durchgeführt“ | `docs/reviews/` | Ob eine Nachschau nötig ist, entscheidet der Planner |
| V-5 | INFO | Der Review-Report nennt die Commits `4014a8d`, `aceaf7f`, `6dba6e5` und `4b2151d`; keiner existiert in diesem Repository (nach einem Rebase auf `main`). Seine Zeilenverweise treffen `ce11337` wörtlich (`Anwendung.kt` Z. 399–406, 461, 659; `Last.kt` Z. 305, 339). | Zitier-Form des Reports | Review-Kopf · „Stand `6dba6e5`“ | Gegenstand des Reviews nur über den Inhalt auffindbar |
| V-6 | INFO | Die Protokolle nennen Zuteilung, Bestandsgröße und Datenbank, nicht die Zusammensetzung von Modell und Bestand und nicht den Commit des gemessenen Stands; beides steht allein im Bericht bzw. im Beleg-Index („erster Stand“ ohne Kennung; er entspricht `ce11337`). | `SPEC-203` Nr. 1, `SPEC-399` a) | `lauf.sh` Kopf der Ausgabe | Für einen Wegwerf-Prototyp ohne Gate kein Mangel; für `make performance-test` vorzumerken |
| V-7 | INFO | Die 39 Minuten Ladeweg stammen vom ersten Stand. Der abgelegte schreibt bei jeder Anlage zusätzlich eine Zeile `objekt_historie`; mit 1.000.000 Objekten ist er nicht geladen worden, der Probelauf unten belegt ihn mit 20.000. | Bericht §3, §7 `SPEC-203` Nr. 1 | Beleg-Index „Zwei Stände“ | Wiederholbarkeit der Ladung des abgelegten Stands nur im Kleinen gezeigt |

## Probelauf

Klon von `eed1cc5` im Scratchpad dieser Sitzung (nicht im Arbeitsbaum), Verzeichnis `latenz-kotlin-pg19/`:
`OBJEKTE=20000 bash lauf.sh <protokoll> laden:16 lauf:probe:relevant:60:10 abfragen:60:5`. Exit 0 nach 10 min 41 s,
einschließlich Holen der Images per Digest und der Maven-Abhängigkeiten (auf `open-iam-w1` zum ersten Mal). Das
Protokoll ist nicht abgelegt.

**Nebenlast:** Auf `open-iam-w1` liefen währenddessen Gradle-Läufe einer anderen Sitzung ohne Bindung an Kerne; die
Last (1 min) stieg von 12,0 auf 20,4 bei 8 Kernen. Die Werte unten sind deshalb nur auf Plausibilität zu lesen, nicht
mit dem Bericht zu vergleichen.

| Größe des Berichts | Probelauf | Einordnung |
|---|---|---|
| Kopf: Rechner, Zuteilung `0,1,2` / `3`, Datenbank 19.0, sieben Einstellungen | vorhanden, gleiche Werte | wie `hauptlauf.txt` |
| Ladeweg über die Ports je Schritt mit Dauer, Rate, Latenzen | 20.000 Objekte in 201 s (100/s), gesamt 448 s, Fehler 0 | langsamer als 466/s; Nebenlast |
| Neuberechnung, Pflege, `verifyChain` nach dem Laden | 20.000 Aufträge in 2,0 s; `OK` über 81.120 Ereignisse | Ereignisse = 2 × Objekte + 41.120 wie im Hauptlauf |
| Stand | 31.120 Objekte (20.000 + 11.120), 51.580 Relationen, 51.120 Outbox | trägt dieselbe Struktur wie §3 |
| Lauf: 6000 Anfragen in 60,0 s (99,9/s), 5363 Lesen, 637 Ändern, Fehler 0 | Lesen p50/p95 5,0 / 9,1 ms; Ändern 18,0 / 36,5 ms; `PASS` / `PASS` | das 1,7- bis 2,6-Fache der Nachmessung |
| Anteile am Server mit `zaehler-halten`, `zaehler-warten`, `kopf-warten`, `commit`, Policy, Prüfung | alle vorhanden; Haltezeit p50/p95 14,0 / 31,2 ms, Warten am Zähler p95 10,7 ms | unter Nebenlast wächst die Haltezeit, wie §8 vermutet |
| Provisionierungsaufträge | 65 bei 637 Änderungen (10,2 %) | wie §4 |
| Rechtezähler | +1016 bei 637 Änderungen: 379 Bündel der Neuberechnung | bestätigt den Befund V-1 |
| `verifyChain` nach dem Lauf | `OK` über 82.600 Ereignisse | — |
| Abfragen: 235 Runden, zehn Abfragearten, Treffer, Abgleich Liste gegen Einzelentscheidung | alle zehn mit n und Perzentilen, Fehler 0, `abweichungen_liste_einzel=0` (1175 Stichproben) | Treffer skalieren mit dem Bestand (Objektliste Ändern 40, Lesen 4000) |
| `verifyChain` nach den Abfragen | keine Zeile `KETTE` | bestätigt den Befund V-2 |

**Aufräumen:** `docker ps -a`, `docker volume ls` und `docker network ls` vor und nach dem Lauf gleich (vorher keine
Container und keine Volumes); kein Container mit `s036` im Namen. Der `trap` von `lauf.sh` hat abgebaut. Die drei
Images bleiben im lokalen Cache. Der Klon ist danach sauber (`git status` leer).

## Sensoren

`make gates` lief im Arbeitsbaum auf `main` (`eed1cc5`, sauber bis auf diesen Bericht), Gradle mit `taskset -c 4-7`.
Die Container des Probelaufs startet der Docker-Daemon; `taskset` begrenzt sie nicht.

| Befehl | Exit | Maßgebliche Ausgabe |
|---|---|---|
| `make docs-check` (erster Entwurf dieses Berichts) | 2 | sechs Befunde `id-unlinked` in diesem Bericht; behoben |
| `OBJEKTE=20000 bash lauf.sh … laden:16 lauf:probe:relevant:60:10 abfragen:60:5` (Klon) | 0 | Abschnitt Probelauf |
| `taskset -c 4-7 make gates` | 0 | `environment-check: grün — 5/5` und `15/15`; `build-tools-verify` sechs Werkzeuge; `baseline-verify: v7.0.0 OK — 55 Dateien`; `d-check: 281 Datei(en) geprüft, 0 Befund(e)`; `architecture-check: Exit 0`; `architecture-fixtures: 41 Fixture(s), alle wie erwartet`; `compose-pin-check: 7 Image-Zeile(n) geprueft`; `BUILD SUCCESSFUL`; Dauer 19 min 18 s unter Nebenlast |
| `make docs-check` (dieser Bericht, endgültig) | 0 | `d-check: 281 Datei(en) geprüft, 0 Befund(e)` |

Kein Gate fährt den Prototyp (Regeln der Ablage); `make gates` belegt hier, dass der Slice das Repository nicht rot
macht, nicht die Messung. Während des Gate-Laufs legte eine andere Sitzung im selben Arbeitsbaum
`docs/reviews/2026-12-01-slice-004-nachtrag.md` an (unversioniert, nicht Gegenstand).

## Nicht geprüft

- Der Hauptlauf und die Nachmessung selbst; ob die Protokolle genau aus den genannten Ständen stammen, ist nur über
  den Inhalt plausibel (Messreihen wie `zaehler-halten` gibt es erst im abgelegten Stand, `VERSIONEN` ebenso).
- Die Nebenlast auf `open-iam-w2` (F-12) und der Datenträger.
- Die Gegenrichtung von Liste und Einzelentscheidung und die übrigen drei Listen (der Bericht sagt es selbst).
- Ob `SPEC-203` Nr. 1 „hält im Prototyp“ das richtige Wort ist, wo zwei Bedingungen der Nummer (Prüfpunkte,
  verarbeitete Outbox) fehlen; der Bericht nennt beide in derselben Zeile, das Urteil darüber gehört dem Planner.

## Übergabe

An den Planner: V-1 bis V-3 sind Korrekturen am Bericht (Neuberechnung in Haltezeit und Obergrenze oder als Grenze
benannt; „nach jedem Lauf“ und „unter 1 ms“ auf die Profilläufe begrenzt; eine Zeile zu
[LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung)). Über V-4 entscheidet
der Planner. V-5 bis V-7 brauchen keinen Ausgang im Slice. Die Closure-Pflichten in §2 sind offen bis Closure.

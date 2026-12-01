# Verifikation slice-043: Skalierungsmessung der Neuberechnung — 2026-12-01

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§1, §3, §6
samt der Planänderung beim Anspruch) und die Spezifikation, nicht gegen den Diff; das haben Review und Nachschau getan.

**Gegenstand:** die Commits mit `slice-043` von `4d6c584` (Plan vor dem Code) bis `62f66fd` (Nachschau), Messaufbau
und Messbericht auf dem Stand `90da1c7`, geprüft auf `origin/main` `62f66fd` im Arbeitsbaum `open-iam-verif-043`
(losgelöst). Eine Implementer-Datei liegt nicht vor; die Behauptung ist die DoD, der Messbericht mit seinen fünf
Protokollen und die Commit-Folge.

**Modell:** claude-opus-5-5 · **Datum:** 2026-12-01 · Rechner open-iam-w3. Implementer lief auf w2 (Subagent),
Review und Nachschau auf w1.

**Vorbehalt:** Verifier auf w3; w3 hat die gemessene Warteschlange in `slice-040` gebaut. An Plan, Messaufbau, Bericht
und Review von `slice-043` hat w3 keinen Anteil. Während dieser Verifikation baute auf demselben Rechner ein anderer
Lauf (`slice-044`) mit Docker und Gradle; jede Zeit aus den Proben unten ist deshalb kein Messwert. Der Hauptlauf mit
10.000 Aufträgen ist nicht wiederholt.

**Eingang:**

- Slice-Plan `docs/plan/planning/in-progress/slice-043-skalierungsmessung-der-neuberechnung.md` (§1, §2, §3 mit
  „Fortgeschrieben vor dem Code“ und „nach der Messung“, §4, §6)
- [Messbericht](../plan/adr/belege/0023/messbericht-slice-043.md), Protokolle unter
  `docs/plan/adr/belege/0023/skalierung-slice-043/protokoll/`, [README der Belege](../plan/adr/belege/0023/README.md)
- Reviews [2026-12-01-slice-043.md](2026-12-01-slice-043.md) und
  [2026-12-01-slice-043-nachschau.md](2026-12-01-slice-043-nachschau.md)
- [LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung),
  [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität)
  (Scope)
- `SPEC-203` Nr. 1 (Absatz Messbestand) und Nr. 2 a) bis e), `SPEC-188`, `SPEC-190`, `SPEC-386` Nr. 6, `SPEC-510` bis
  `SPEC-512`
- Erprobt (Proposed): [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) und
  [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) (je Re-Evaluierungs-Trigger); Accepted:
  [ADR-0063](../plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 3;
  [MR-001](../../harness/conventions/MR-001-belege-der-adrs.md)
- `AGENTS.md` §3 (3.1 bis 3.7)

## Urteil

**Die drei Liefer-Punkte, `make gates` und das Review sind bestätigt, gemessen an der Planänderung beim Anspruch.**
Der Messaufbau entspricht `SPEC-203` Nr. 2 a) bis e) bis auf den zweiten Lauf nach b), den §1 vor dem Code (Autor
18:42, Messaufbau 18:54:00, Probe ab 18:54:06) mit Grund und Startbedingung ausschließt; c) ist mit einem Mandanten
gehalten, und die beiden Mandanten-Risiken in §6 tragen dazu „entfallen“. Gemessen ist der Code aus `slice-040`:
Kein Commit des Slice berührt `blf/`, `iam/` oder `referenzanwendung/src/main/`, und eine doppelte Wirkung im Produkt
(M2) macht die Prüfung rot. Die Gegenprobe ist tragend: Eine Prüfung, die ein zweites Ereignis des Zurückschreibens
hinnimmt (M1), macht sie rot.

**Zahlen:** Jede Zahl des Berichts aus den Protokollen, die ich nachgerechnet habe, stimmt auf die angegebene Stelle
(Mediane, Quoten, Paare, Streuung, alle 40 Zellen in §5, Verteilung, Mittel der seriellen Spanne, Obergrenze,
Nebenlast).

**Kein Befund bricht die DoD oder eine Zusage in einer Weise, die vor der Closure einen Ausgang verlangt (kein HIGH,
kein MEDIUM).** Ein LOW-Befund betrifft den Wortlaut „Protokoll jeder Zuteilung“ (V-1); er verändert keine Zahl. Die
übrigen sind Stand und Hinweis an Planner und Closure.

## DoD je Punkt

| DoD-Punkt | Urteil | Beleg |
|---|---|---|
| Ein `make`-Target baut die Messung auf und fährt sie: Messbestand über die Driving Ports, 10.000 Aufträge aus der dauerhaften Warteschlange, Kette aktiv, Größen nach der Festlegung, Umgebung nach `SPEC-188` mit Protokoll jeder Zuteilung | bestätigt (Rest V-1, V-2) | `make skalierungsmessung` in `repo.mk`; Probe P0 Exit 0. Bestand über `RuleCatalogPort` und `ObjectCommandPort` (`Steuerung.laden`), Mandant über `TenantRegistry` (kein Driving Port; Bericht §10). Aufträge aus `blf_recalculation_job`, Übernahme über `SKIP LOCKED`; `RecalculationWorker(port)` mit den Vorgaben 1 Faden und 1 s, `Basiskomposition` mit `claimSize` 16; `uebernahmen=626` bei 10.000. Kette: `kettenglieder=20002`, jeder Hash nachgerechnet. Abweichungen von `SPEC-188` und vom Absatz Messbestand stehen in Bericht §2 und §10, wie §3 Ansatz es zulässt. Steuerungs-Container ohne Zeile `ZUTEILUNG` (V-1) |
| Je Konfiguration fünf Läufe; Bericht nennt Median, Quote, seriellen Anteil, Ergebnisgleichheit, doppelte wirksame Änderungen, Restbestand | bestätigt | `hauptlauf.txt` 2 × 5 Läufe je Verbindungsquelle, `nachmessung.txt` 5 + 5; Bericht §4, §5, §7, §8; jeder Lauf `pruefung=OK`, `restbestand=0`, Digest gleich in allen Läufen eines Bestands; nachgerechnet (Zahlen-Abgleich) |
| Messbericht unter `docs/plan/adr/belege/0023/`, schlägt Folge für [LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) und die Trigger von [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) und [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) vor; dem Menschen vorgelegt | bestätigt, „vorgelegt“ offen (V-7) | Bericht §9; Zeile im README der Belege mit Herkunft je Protokoll ([MR-001](../../harness/conventions/MR-001-belege-der-adrs.md)). Die Vorschläge sind durch die Messung gedeckt (Abschnitt Vorschläge) |
| `make gates` grün | bestätigt | Exit 0 in 47 s auf `62f66fd`, vor dem Bericht; ebenso danach (Sensoren) |
| Review durchgeführt, Report liegt vor, kein Self-Review | bestätigt | Report (Stand `f916b34`) und Nachschau (Stand `90da1c7`) auf w1, Implementer w2; F-1 bis F-7 geschlossen, F-9 aufgenommen. Offen bis Closure: F-8, F-10, F-11, N-1 |
| Doku-Update, falls ein öffentlicher Vertrag berührt ist | bestätigt | `harness/README.md` Zeile `make skalierungsmessung` unter den Werkzeugen mit Bindung, README der Belege; `tail`, `awk`, `mktemp`, `uname`, `id` im Inventar |
| Closure-Notiz mit Lerneintrag | offen bis Closure | §7 „Offen.“ |
| Beobachtungs-Register fortgeschrieben oder „keine Beobachtung“ | offen bis Closure | `BEO-ALL/messaufbau-legt-offene-entscheidung-fest` in §8 gesichtet; die Verbindungsquelle ist danach nebeneinander gemessen statt gewählt |
| Jedes Risiko aus §6 mit Ausgang | offen bis Closure | zwei „entfallen“ mit `SPEC-203` Nr. 2 c) als Grund, drei „bei Closure“ |
| Drei Paarungen | offen bis Closure der Welle | — |

**Messaufbau gegen `SPEC-203` Nr. 2 (Frage 1):**

| Punkt | Festlegung | Gemessen | Urteil |
|---|---|---|---|
| Kopf von Nr. 2 | derselbe Datensatz mit einem und zwei Workern, 10.000 Aufträge, Kette aktiv, je fünf Läufe, Median; Ergebnisabweichung oder doppelte wirksame Änderung ist `FAIL` | Kopie des Bestands je Lauf (`CREATE DATABASE … TEMPLATE`), Replikate abwechselnd, Median nach `SPEC-190`; `Pruefung` prüft beide Fälle | gehalten |
| a) parallelisierbar | allein nicht rechterelevante Werte, Rechtezähler geteilt | `display_name` nicht rechterelevant; Rechtezähler fehlt im Code (§6, Bericht §10) | gehalten, Abweichung benannt |
| b) Datensatz | 10.000 unabhängige Aufträge, je ein Objekt, ein Urheber; zweiter Lauf rechterelevant | 10.000 Identitäten aus `anlage-<i>`, je ein Auftrag, Urheber `admin-1`; zweiter Lauf als Folge-Slice (§1) | gehalten wie die Planänderung ihn fasst; Folge-Slice ohne Datei (V-6) |
| c) Mandanten | einer | `t-messung`, `SELECT tenant_id FROM blf_tenant` ist `single()` | gehalten |
| d) Arbeit je Auftrag | Regel des ausgelieferten Pakets; Zeit außerhalb und innerhalb je Konfiguration | `Basiskomposition.anzeigename()`, Bericht §5 beide Zeilen | gehalten |
| e) Worker | Grundeinstellung, Bericht nennt Fäden und Übernahme | 1 Faden, 16, 1 s (`SPEC-510` bis `SPEC-512`), Bericht §3 | gehalten; Fäden allein aus dem Code belegt (V-2) |

## Zahlen-Abgleich (Frage 2)

Nachgerechnet mit einem eigenen Skript aus `hauptlauf.txt`, `nachmessung.txt`, `probe.txt` und
`probe-nach-review.txt`; Rundung auf die Stelle des Berichts.

| Größe | Protokoll | Bericht |
|---|---|---|
| Vorrat: Median 1 / 2 Replikate, Quote | 34,727 / 18,208 s, 1,9072 | 34,73 / 18,21 s, 1,91 |
| Vorrat: Paare | 1,878 · 1,886 · 1,907 · 1,920 · 1,942, 5 ab 1,6 | 1,88 / 1,91 / 1,94, 5 von 5 |
| je Transaktion: Median, Quote, Paare | 216,987 / 106,391 s, 2,0395; 1,996 bis 2,096 | 216,99 / 106,39 s, 2,04; 2,00 bis 2,10 |
| Nachmessung: Median, Quote, Paare | 35,439 / 18,370 s, 1,9292; 1,860 / 1,902 / 2,011 | 35,44 / 18,37 s, 1,93; 1,86 / 1,90 / 2,01 |
| Aufträge je Sekunde (Median) | 288,0 / 549,2; 46,1 / 94,0; 282,2 / 544,4 | ebenso |
| Streuung der Läufe | Vorrat 34,343–35,157 und 17,983–18,491 s; je Transaktion 212,998–220,492 und 104,554–108,717 s; Nachmessung bis 36,645 bzw. 19,270 s | ebenso |
| §5, 40 Zellen (Median der Lauf-p50, Mittel außerhalb, Anteil seriell) | z. B. Vorrat 1: 8,20 · 2,63 · 1,49 · 0,09 · 0,43 · 0,60 · 1,03 · 0,598 · 0,322 | alle 40 gleich |
| Verteilung auf zwei Replikate (V-4 aus `slice-040`) | Vorrat 4976/5024 bis 4992/5008, je Transaktion 4992/5008 bzw. 5008/4992; Summe stets 10.000, jede Zahl Vielfaches von 16, gleich `verarbeitet_je_replikat` | ebenso |
| Mittel der seriellen Spanne `anteil_seriell` × Dauer / Aufträge | Hauptlauf Vorrat 1,090–1,134 ms, Nachmessung 1,039–1,140 ms | 1,09 bis 1,13 bzw. 1,04 bis 1,14 ms |
| Obergrenze (Kehrwert) | Hauptlauf 881–918/s (Median der zehn Läufe 895), mit Nachmessung 877–963/s | rund 900 bzw. rund 880 bis 960 |
| Kopf gehalten mit zwei Replikaten | `anteil_seriell` Median 0,606 | 61 % |
| Nebenlast | `FREMDE_CONTAINER 0` in jedem Lauf; Kerne 0, 5, 6, 7 höchstens 4 % (Kern 0) in Hauptlauf und Nachmessung; Kern 4 (Steuerung) bis 16 % | höchstens 4 %, Kern 0 |
| Auslastung Kerne 1 bis 3 | Vorrat 35 % / 63 %, je Transaktion 43 % / 76 % | ebenso |
| Probe 1000 | Vorrat 1,1265 (291,7 / 328,5 je s), je Transaktion 1,6833 | 1,13 (292 / 329), 1,68 |

Die Vergleichszahlen zu `slice-001` (§11) stimmen mit dessen Messbericht überein (1,32; 1,59; 175 / 279; 3,03 und
2,98 ms; 92 %).

## Rot-Belege (bewusstes Brechen, Frage 3)

Jede Mutation vorübergehend im Arbeitsbaum, danach mit `git checkout --` zurückgesetzt; `git status` war danach leer,
auch unter `stempel/`. Gelaufen ist je Mutation
`make skalierungsmessung PROTOKOLL=<Scratchpad> AUFTRAEGE=200 LAEUFE=1 VARIANTEN=VORRAT`; danach ist der Klassenpfad
mit `gradle.sh messung` aus dem unveränderten Stand neu gebaut. Das Protokoll trägt bei jeder Mutation
`COMMIT 62f66fd… (Arbeitsbaum geaendert)`.

| ID | Zusage | Mutation | Ergebnis |
|---|---|---|---|
| M1 | Gegenprobe deckt „genau ein Ereignis des Zurückschreibens“ | `Pruefung.kt`: `count { it.second != 1 }` → `count { it.second > 2 }` (Prüfung nimmt ein zweites Ereignis hin) | rot: beide Läufe `pruefung=OK`, `GEGENPROBE zweites Ereignis des Zurueckschreibens: … FALSCH`, `13 von 14`, `ENDE … status=1`; `make` Exit 2 (V-3) |
| M2 | Messung misst das Produkt, eine doppelte Wirkung ist `FAIL` | `ObjectComponent.writeBack`: `write(…)` doppelt (zweites Ereignis und zweite Outbox je Zurückschreiben, im echten Weg) | rot: beide Läufe `pruefung=FEHL befunde=zurueckschreiben_nicht_1=200;outbox=600 statt 400`; Gegenprobe 13 von 14 (der unveränderte Stand ist nun selbst falsch); `status=1` |
| M3 | Erkennung des Zurückschreibens an der Sperre am Kettenkopf (Kopplung in `Verbindungen.kt`) | `sql.contains("FOR UPDATE")` → `"FOR NO KEY UPDATE"` | rot: `steuerung: NoSuchElementException: null`, `Lauf VORRAT-1-r1 nicht ausfuehrbar (Exit 2)` (V-4) |

**Eigene Probe P0** (unverändert, wie die Nachschau):
`make skalierungsmessung PROTOKOLL=<Scratchpad> AUFTRAEGE=1000 LAEUFE=1 VARIANTEN=VORRAT` — Exit 0 in 37 s. `COMMIT
62f66fd…` ohne Vermerk, `NETZ … internal=true`, Zuteilung Datenbank und Replikate per Digest auf `cpuset=1,2,3`,
`LADEN … auftraege_offen=1000 kettenglieder=1002 weg=RuleCatalogPort,ObjectCommandPort`, beide Läufe `pruefung=OK`,
`kettenglieder=2002`, `uebernahmen=63` bzw. 64, Verteilung 488/512, `GEGENPROBE 14 von 14 richtig`, `QUOTE 0.990`,
`ENDE … status=0`. Unter Nebenlast: `FREMDE_CONTAINER 2` (Keycloak und PostgreSQL von `slice-044`), Kerne außerhalb der
Zuteilung bis 84 %, Last 3,7 bis 4,9; die Quote ist kein Messwert. Das Image `eclipse-temurin@sha256:d77e090a…` lag
auf w3 nicht vor und kam beim Start aus dem Netz (Grenze im Skriptkopf).

## Befunde

| ID | Schwere | Befund | Quelle | Pfad | Fehlerbild |
|---|---|---|---|---|---|
| V-1 | LOW | Der Container der Steuerung (Analogon des Lastgenerators) hat keine Zeile `ZUTEILUNG`: Sein `cpuset` steht nur in `KERNE … steuerung=4`, Image und Speicher (`mem_limit: 2g`) nicht. Bericht §2 sagt „Jede Zuteilung (Image, `cpuset`, Speicher je Container) … stehen im Protokoll“; DoD Punkt 1 und `SPEC-188` verlangen das Protokoll jeder Zuteilung. Auf keine Zahl wirkt es. | DoD §2 Punkt 1; `SPEC-188` letzter Satz | `tools/repo/skalierungsmessung.sh` · `steuerung()` (Z. 66–68), `zuteilung` nur für Datenbank und Replikate (Z. 87, 125) | Wortlaut „jede Zuteilung“ für einen Container nicht gehalten |
| V-2 | INFO | Fäden je Replikat (`SPEC-511`) stehen in keinem Protokoll; belegt allein durch den Code (`RecalculationWorker(port)` ohne Argument). Die Übernahme ist ableitbar (`uebernahmen=626` bei 10.000). Für das spätere Release-Gate (`PERF-GATE-03` „andere Zuteilung“) wäre die Zeile nötig. | `SPEC-203` Nr. 2 e) | `referenzanwendung/src/messung/kotlin/io/github/pt9912/openiam/referenzanwendung/messung/Replikat.kt` · `RecalculationWorker(port)` (Z. 36) | Größe der Messung nur aus dem Code belegt |
| V-3 | INFO | `make skalierungsmessung` endet bei einem Befund (Skript Exit 1) mit Exit 2 von `make` (`Error 1`), gleich wie bei „nicht ausführbar“. Unterscheidbar nur im Protokoll (`ENDE … status=1` gegen Abbruchzeile) oder im direkten Aufruf des Skripts; dessen Kopf verspricht 0/1/2, was die Nachschau am Skript bestätigt hat. Werkzeug, kein Gate. | Kopf `tools/repo/skalierungsmessung.sh` (Exit 0/1/2) | `repo.mk` · `skalierungsmessung:` (Z. 114–116) | Exit-Code des Targets trennt Befund und Abbruch nicht |
| V-4 | INFO | Bricht die Kopplung an `FOR UPDATE` (M3), endet der Lauf als `NoSuchElementException: null`. Rot, aber ohne Ursache; der Kommentar sagt, die Transaktion zähle dann als `SONSTIGE`, nicht, dass der Lauf daran scheitert. | `AGENTS.md` §3.7 (Kopplung) | `Verbindungen.kt` · Kopplungs-Kommentar (Z. 70–72); `Steuerung.kt` · `schreiben.maxOf` (Z. 185) | Fehlerpfad ohne benannte Ursache |
| V-5 | INFO | Der Vorschlag, `SPEC-203` Nr. 2 e) um die Verbindungsquelle zu ergänzen, ist gedeckt (46 gegen 288 Aufträge je Sekunde bei ähnlicher Quote). Die Lücke gehört aber der Komposition, nicht nur der Skalierung: Dieselbe Verdrahtung trägt `SPEC-203` Nr. 1 (Latenz). Wo die Festlegung steht, entscheidet der Planner. | Bericht §9 | `docs/plan/adr/belege/0023/messbericht-slice-043.md` · „`SPEC-203` Nr. 2 e) um die Verbindungsquelle“ | Spec-Lücke enger gefasst als ihre Wirkung |
| V-6 | INFO | Der Folge-Slice für den rechterelevanten Lauf (laut Auftrag `slice-049`) liegt nicht in `open/`; §1 sagt „Nummer bei Closure“. Wie Review F-11. | Plan §1 | `docs/plan/planning/open/` | Folge-Slice benannt, ohne Datei |
| V-7 | INFO | „dem Menschen vorgelegt“ hat im Repository keinen Beleg; es ist ein Akt, kein Artefakt. Die Closure-Notiz nennt die Entscheidung zu [LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) und den beiden Triggern. | DoD §2 Punkt 3 | Slice §7 | DoD-Teil ohne Artefakt |
| V-8 | INFO | Hauptlauf und Nachmessung liefen vor `037dd0c` (`governance` im Hash), die Variante je Transaktion vor `slice-042`; auf dem abgegebenen Stand liegen nur Proben mit 1000 Aufträgen. Bericht §8 und README der Belege nennen das. | Bericht §8 | `skalierung-slice-043/protokoll/` | Hauptmessung nicht auf dem Endstand |

Offen aus Review und Nachschau, nicht Gegenstand: F-8 (Struktur-ID in Commit-Nachricht), F-10 (ein Feldname für zwei
Statistiken), N-1 (Fall „Fehler eines Workers“ ohne Replikat).

## Vorschläge des Berichts (Frage 5)

| Vorschlag | Gedeckt? |
|---|---|
| [LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) unverändert, kein Change Request | ja: Quote 1,91 / 1,93 / 2,04, jedes Paar ab 1,6, ohne Abweichung, doppelte Wirkung und Restbestand in 30 Läufen; das Lastenheft beschränkt die Quote schon auf parallelisierbare Aufträge. Der Bericht hält die Grenzen (anderer Rechner, Rechtezähler, Prüfpunkte, Commit-Latenz) neben dem Urteil |
| `SPEC-203` Nr. 2 e) um die Verbindungsquelle ergänzen | ja, als benannte Spec-Lücke; Ort V-5 |
| Trigger von [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) nicht eingetreten | ja: Der Trigger verlangt beides, verfehlte Quote **und** Warten am Kettenkopf als größten Anteil; keins tritt ein (Warten 0,09 von 2,63 ms, kleinster Anteil) |
| Trigger von [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) offen lassen | ja: Die ADR meint die Serialisierung über den Rechtezähler (Titel, Nr. 5), und der fehlt im Code |
| Folge-Slice nach `SPEC-203` Nr. 2 b) | ja, mit Startbedingung `SPEC-386` Nr. 6; Datei fehlt (V-6) |

## Plan gegen Code

| Plan §3 | Code | Stand |
|---|---|---|
| Quellsatz `messung`: Replikat, Steuerung, Zeitmessung an der JDBC-Verbindung, Code aus `slice-040` über `Basiskomposition` | `Replikat.kt`, `Steuerung.kt`, `Pruefung.kt`, `Verbindungen.kt`; Proxy am Aufrufer, `Basiskomposition` je Replikat | konform |
| `build.gradle.kts`: Quellsatz und Klassenpfad-Task; `make test` übersetzt, fährt nichts | `messung`, `messungJar`, `messungKlassenpfad`; `compileMessungKotlin` im Gate-Lauf, `referenzanwendung` ohne Testquellen | konform |
| `gradle.sh messung` ohne Netz | `--offline --dependency-verification strict :referenzanwendung:messungKlassenpfad` | konform |
| `skalierungsmessung.sh`, `compose-messung.yaml`: Digest, `cpuset`, internes Netz, Protokoll jeder Zuteilung und der Last | wie geplant; Netz `internal: true`, kein Port | konform (V-1) |
| `repo.mk`, `harness/README.md`: Target unter den Werkzeugen | Block am Ende von `repo.mk`, „KEIN Gate“, nicht in `GATE_CHECKS`; Zeile unter „Werkzeuge“ | konform (V-3) |
| Belege unter `docs/plan/adr/belege/0023/` | Bericht, fünf Protokolle, README mit Herkunft je Protokoll | konform |
| Größen a) bis e), Probe zuerst, beide Verbindungsquellen nebeneinander | `probe.txt` vor `hauptlauf.txt` (18:54–18:55 bzw. 18:55–19:29), beide Varianten | konform |
| Fortgeschrieben nach der Messung: Nachmessung Vorrat auf `b5c7d7b`, Korrekturen F-1 bis F-7 | `nachmessung.txt`, Commits `b8dbbce` bis `90da1c7` | konform |

Gebaut und nicht im Plan: nichts. Weggelassen und nicht in §1 oder §3: nichts gefunden.

## Entscheidungs-Konformität

| Entscheidung bzw. Regel | Ergebnis |
|---|---|
| Accepted [ADR-0063](../plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) | gehalten: drei Images per Digest (`compose-pin-check: 11 Image-Zeile(n)`), Kopplung des Temurin-Images an den Pin `jdk21` im Kopf der Compose-Datei; Werkzeuge des Skripts im Inventar (`environment-check` 28/28) |
| Accepted [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 3 | gehalten: Die Messung läuft allein über ihr Target, nie im Test-Task; `referenzanwendung:test` ist `NO-SOURCE`, kein Stempel für die Referenzanwendung |
| Proposed [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md), [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) | Trigger richtig gelesen (Vorschläge) |
| `AGENTS.md` §3.1 gepinnte Werkzeuge | gehalten (siehe [ADR-0063](../plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md)) |
| §3.2 Suppression | gehalten: kein `@Suppress` unter `referenzanwendung/src/messung/` |
| §3.4 Sicht, Decken-Regel | nicht berührt: Kein Commit des Slice ändert `spec/`; die Festlegung `ec86c43` liegt vor dem Anspruch `31f2590` und nennt keinen Slice |
| §3.5 Accepted-ADRs | gehalten: unter `docs/plan/adr/` nur `belege/0023/` geändert |
| §3.6 Gates | gehalten: keine Schwelle, kein Eintrag in `GATE_CHECKS` |
| §3.7 Kommentare | gehalten in den gelesenen Dateien; Rest V-4 |

## Sensoren

Arbeitsbaum `open-iam-verif-043` auf `62f66fd`. Der Rechner trug während aller Läufe den Lauf von `slice-044`.

| Befehl | Exit | Maßgebliche Ausgabe |
|---|---|---|
| `make gates` (vor dem Bericht) | 0 (47 s) | `environment-check: grün` 5/5 und 28/28; `baseline-verify: v7.0.0 OK — 55 Dateien`; `d-check: 397 Datei(en) geprüft, 0 Befund(e)`; `compileMessungKotlin` gelaufen; `stempel: 22 von 24 stempelbaren Einheiten uebernommen`, Stichprobe `test-blf-policy-jdk21` und `test-open-iam-connector-keycloak-jdk25` `PASS`; `compose-pin-check: 11 Image-Zeile(n) geprueft`; `gesamt: 0 Befund(e)`; `architecture-fixtures: 19 Beispiele`; `stempel-check: Selbstprobe und Stempel gueltig` |
| P0 `make skalierungsmessung … AUFTRAEGE=1000 LAEUFE=1 VARIANTEN=VORRAT` | 0 (37 s) | Abschnitt Rot-Belege |
| M1 bis M3 (je 200 Aufträge) | 2, 2, 2 | Tabelle Rot-Belege |
| Nachrechnung aus den vier Protokollen mit 10.000 bzw. 1000 Aufträgen | — | Tabelle Zahlen-Abgleich |
| `make docs-check` mit diesem Bericht | 0 | `d-check: 398 Datei(en) geprüft, 0 Befund(e)` |
| `make gates` mit diesem Bericht, Mutationen zurückgesetzt | 0 (23 s) | `d-check: 398 Datei(en) geprüft, 0 Befund(e)`; `stempel: 22 von 24 … uebernommen`, Stichprobe `test-blf-policy-jdk25` und `test-open-iam-connector-keycloak-jdk21` `PASS`; `compose-pin-check: 11 Image-Zeile(n)`; `gesamt: 0 Befund(e)`; `stempel-check: Selbstprobe und Stempel gueltig` |

## Nicht geprüft

- Der Hauptlauf mit 10.000 Aufträgen und 2 × 5 Läufen, auch nicht auf dem abgegebenen Stand (V-8); Auftrag des
  Operators wegen der Last.
- Die Variante je Transaktion unter einer Mutation; M1 bis M3 liefen allein mit Vorrat.
- Ein Lauf auf dem CI-Runner nach `SPEC-188`.
- Ob ein `RecalculationWorker` mit zwei Fäden im Protokoll auffiele; nach dem Code nicht (V-2), nicht gefahren.

## Übergabe

An den Planner: Kein Befund verlangt vor der Closure einen Ausgang nach der DoD. V-1 ist entweder mit einer Zeile
`ZUTEILUNG` für die Steuerung zu schließen oder in Bericht §2 zu benennen; V-5 bis V-7 gehören zur Closure (Ort der
Spec-Lücke, Datei des Folge-Slice, Entscheidung des Menschen zu
[LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) und den Triggern). V-2 bis V-4
und V-8 sind Stand und Hinweis.

**Nach dem Schreiben dieses Berichts:** `make docs-check` und `make gates` je Exit 0 auf `62f66fd` plus diesem
Bericht; Mutationen zurückgesetzt, `git status` zeigt allein diesen Bericht.

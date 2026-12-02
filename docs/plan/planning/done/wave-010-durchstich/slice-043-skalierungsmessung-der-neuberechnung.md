# Slice slice-043: Skalierungsmessung der Neuberechnung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** wave-010-durchstich

**Bezug:** [LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) (Scope),
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität)
(Scope), [ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md)

**Berührte Spec-Stellen:** `SPEC-203` · `SPEC-188` · `SPEC-190` · `SPEC-004`

**Verantwortlich:** Claude Code auf open-iam-w2 (Zweig `slice-043`)

**Autor:** Claude Code. **Datum:** 2026-12-01.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die dauerhafte Neuberechnung aus `slice-040` ist nach `SPEC-203` Nr. 2 mit einem und mit zwei
Worker-Replikaten gemessen, und der Messbericht legt die Folge für
[LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) zur Entscheidung vor.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Festlegen, was `SPEC-203` Nr. 2 offen lässt: Zahl der Mandanten und Verteilung der Aufträge auf sie, Arbeit je
  Auftrag, Rechterelevanz der Werte, Fäden je Replikat — ein anderer Vorgang. Die Spezifikation legt es fest, bevor
  dieser Slice startet (§4); der Messaufbau wählt es nicht.
- Entscheidung über die Folge für
  [LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) und über die
  Re-Evaluierungs-Trigger von [ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) und
  [ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) — ein anderer Vorgang; der Mensch entscheidet, der
  Bericht schlägt vor, und die Closure der Welle verlangt die Entscheidung.
- Änderungen an Worker, Warteschlange oder Audit-Kette, um die Quote zu erreichen — ein anderer Vorgang; das Ergebnis
  dieses Slice ist der Bericht. Was er nahelegt, wird ein Folge-Slice.
- Das Release-Gate der Leistungsmessung mit seinen Gate-Fällen (`SPEC-203`) — `wave-008-release`; dieser Slice misst
  einmal und blockiert nichts.
- Leistung (`SPEC-203` Nr. 1) und Provisionierungsdauer (Nr. 3) — `wave-008-release`; beide brauchen Lastprofil und
  Fake-Zielsystem, die der Durchstich nicht baut.
- Latenz bei großem Bestand — `slice-036`.
- Der zweite Lauf nach `SPEC-203` Nr. 2 b), dessen Aufträge rechterelevante Werte zurückschreiben, samt dem getrennten
  Ausweis nach a) — Folge-Slice, Nummer bei Closure. `slice-040` führt den Rechtezähler als benannt statt gebaut;
  ohne ihn serialisiert ein solcher Auftrag an nichts, und die Zahl gäbe einen Durchsatz aus, den das Produkt mit
  Rechtezähler nicht hat. Der Folge-Slice startet, wenn der Rechtezähler (`SPEC-386` Nr. 6) gebaut ist.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Ein `make`-Target baut die Messung auf und fährt sie: Messbestand über die Driving Ports (`SPEC-203` Nr. 1,
      Absatz Messbestand), 10.000 Neuberechnungsaufträge aus der dauerhaften Warteschlange von `slice-040`, Audit-Kette
      aktiv, Mandanten und übrige Größen nach der Festlegung aus §4, Umgebung nach `SPEC-188` mit Protokoll jeder
      Zuteilung.
      Beleg: `make skalierungsmessung` (`8407018`), Messaufbau `4ac1f35`; Verifikation DoD-Zeile 1 und Probe P0
      (Exit 0, `pruefung=OK`, `GEGENPROBE 14 von 14 richtig`); Abweichungen vom Messbestand in Bericht §2 und §10
      (Review F-9). Offen V-1 und V-2 (§7).
- [x] Je Konfiguration, ein und zwei Worker-Replikate, fünf Läufe; der Bericht nennt Median, Quote gegen
      `SCALING_MIN_SPEEDUP` (`SPEC-190`), den seriellen Anteil der Kette, Ergebnisgleichheit, doppelte wirksame
      Änderungen und den Restbestand der Warteschlange
      ([LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung)).
      Beleg: Protokolle `hauptlauf.txt` (`fa0400a`) und `nachmessung.txt` (`058bcca`) unter
      `docs/plan/adr/belege/0023/skalierung-slice-043/protokoll/`; Bericht §4, §5, §7, §8; Verifikation
      Zahlen-Abgleich (jede nachgerechnete Zahl auf die Stelle des Berichts, alle 40 Zellen in §5).
- [x] Der Messbericht liegt unter `docs/plan/adr/belege/0023/` (MR-001) und schlägt die Folge für
      [LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) und für die Trigger von
      [ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) und
      [ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) vor; er ist dem Menschen vorgelegt.
      Beleg: `docs/plan/adr/belege/0023/messbericht-slice-043.md` §9 (`058bcca`, nach dem Review `d91f770`,
      `90da1c7`), Zeile im `README.md` der Belege mit Herkunft je Protokoll
      ([MR-001](../../../../harness/conventions/MR-001-belege-der-adrs.md)); Verifikation, Abschnitt Vorschläge.
      Vorgelegt am 2026-12-01 über den Gruppenkanal an den Operator, als Vorschläge 1 bis 5 in §7 (V-7).
      Entschieden am 2026-12-02: Der Operator hat keine Gegenentscheidung getroffen und das Weitermachen freigegeben,
      nach seiner Vorgabe „mit euren Empfehlungen weitermachen“; damit gelten die Vorschläge 1 bis 5 aus §7.
- [x] `make gates` grün. Beleg: Verifikation (Exit 0 zweimal auf `62f66fd`); Closure-Lauf (§7).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review.
      Beleg: `docs/reviews/2026-12-01-slice-043.md` (w1, Stand `f916b34`) und Nachschau
      `docs/reviews/2026-12-01-slice-043-nachschau.md` (w1, Stand `90da1c7`; F-1 bis F-7 geschlossen); Implementer w2,
      Verifikation w3 (`ec28795`).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist. Beleg: Zeile `make skalierungsmessung` unter den
      Werkzeugen in `harness/README.md` (`8407018`), Werkzeuge des Skripts in `tools/repo/environment-inventory.txt`
      (`b8dbbce`), `README.md` der Belege (`90da1c7`); Verifikation DoD-Zeile Doku-Update.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine Beobachtung“ in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) prüft die Closure der Welle.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| Messaufbau: Skript unter `tools/repo/`, Compose-Datei mit Digest-Pin | neu | Umgebung nach `SPEC-188`, [ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) |
| `repo.mk`, `harness/README.md` | update | Target mit seiner Zeile; ein Werkzeug, kein Gate |
| Messbericht unter `docs/plan/adr/belege/0023/` | neu | Ergebnis und Vorschlag zur Folge |

Fortgeschrieben vor dem Code (Schritt 4):

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `referenzanwendung/src/messung/` (Quellsatz `messung`): Replikat, Steuerung, Zeitmessung an der JDBC-Verbindung | neu | Code aus `slice-040` über `Basiskomposition` und ihre Driving Ports, kein Prototyp; gemessen wird von außen, Worker, Warteschlange und Kette bleiben unverändert |
| `referenzanwendung/build.gradle.kts` | update | Quellsatz `messung` und ein Task, der seinen Klassenpfad ablegt; `make test` übersetzt ihn wie `durchstich` und fährt nichts |
| `tools/repo/gradle.sh` | update | Aufruf `messung`: baut den Klassenpfad ohne Netz |
| `tools/repo/skalierungsmessung.sh`, `referenzanwendung/compose-messung.yaml` | neu | Datenbank, Replikate und Steuerung per Digest, feste Kerne per `cpuset`, internes Netz ohne Ausgang; Protokoll jeder Zuteilung und der Rechnerlast |
| `repo.mk`, `harness/README.md` | update, je ein angehängter Block | Target `skalierungsmessung` mit seiner Zeile unter den Werkzeugen |
| `docs/plan/adr/belege/0023/`: Messbericht, Protokolle in eigenem Unterverzeichnis, Zeile im `README.md` | neu bzw. update | [MR-001](../../../../harness/conventions/MR-001-belege-der-adrs.md) |

- **Tests:** gemessen wird an den Akzeptanzkriterien von
  [LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) (Quote, keine
  Ergebnisabweichung, keine doppelte wirksame Änderung, Restbestand). Ein Lauf gegen PostgreSQL in Docker gehört in
  einen eigenen Task bzw. ein eigenes Target, nie in `test`
  ([ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 3); die Messung ist ein Werkzeug, kein
  Gate. Die Prüfung nach jedem Lauf bekommt eine Gegenprobe: Ein verfälschter Stand muss `FEHL` ergeben.
- **Größen nach `SPEC-203` Nr. 2:** a) und b) 10.000 unabhängige Identitäten, je ein Auftrag, ein Urheber, kein
  rechterelevanter Wert; c) ein Mandant; d) die Regel `display_name` des Pakets `anzeigename`, ohne die Prüfung auf
  Vorteile, die `slice-040` benennt statt baut; e) ein Faden je Replikat, 16 Aufträge je Übernahme, 1 s Wartezeit
  (`SPEC-510` bis `SPEC-512`). Der Bestand entsteht einmal über `ObjectCommandPort` und wird je Lauf aus einer Kopie
  der Datenbank wiederhergestellt (`SPEC-203` Nr. 1, Absatz Messbestand). Ein und zwei Replikate abwechselnd, je fünf
  Läufe; zuerst eine Probe mit 1000 Aufträgen. Der zweite Lauf nach Nr. 2 b) mit rechterelevanten Werten entfällt
  hier (§1). Je Replikat zählt der Bericht die abgeschlossenen Aufträge; das zeigt, dass beide arbeiten (V-4 der
  Verifikation von `slice-040`).
- **Offen gelassen und nebeneinander gemessen:** woher ein Replikat seine Verbindungen nimmt. Die Referenzanwendung
  hat dafür keine Festlegung, der Durchstich öffnet je Transaktion eine. Gemessen werden beide: eine Verbindung je
  Transaktion und ein fester Vorrat je Replikat.

Fortgeschrieben nach der Messung:

- Probe und Hauptlauf liefen vor dem Rebase des Zweigs auf `slice-042`. Weil `slice-042` den gemessenen Weg berührt
  (jedes Schreiben fragt den Prozesskern), ist die Variante mit Vorrat nach dem Rebase mit 10.000 Aufträgen und je
  fünf Läufen nachgemessen; die Variante je Transaktion nicht. Der Messbericht nennt die Stände (§8 dort): Probe und
  Hauptlauf auf der Basis `4717a74`, Nachmessung auf `b5c7d7b`, die Probe nach dem Review auf `238388c`.
- Nach dem Review (`docs/reviews/2026-12-01-slice-043.md`): Werkzeuge im Inventar (F-1), abgeleitete Zahlen mit ihrer
  Grundlage (F-2), Gegenprobe je Befund (F-3), Herkunft der Protokolle (F-4), Probe auf dem Stand nach dem Review
  (F-5), Kommentar zu `laden` (F-6), Exit-Codes des Skripts (F-7).

Ansatz:

- Gemessen wird der Code aus `slice-040`, kein Prototyp. Was `slice-001` am Prototyp fand, steht im Bericht als
  Vergleich, nicht als Vorgabe.
- Lässt die Spezifikation nach der Festlegung aus §4 noch eine Größe offen, nennt der Bericht sie als offen und misst
  ihre Varianten nebeneinander, statt eine zu wählen (`BEO-ALL/messaufbau-legt-offene-entscheidung-fest`).
- Die Umgebung nach `SPEC-188` und die tatsächliche stehen im Bericht nebeneinander. Eine Abweichung macht den Lauf
  nicht ungültig, aber auch nicht zum Lauf des Release-Gates.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-040` liegt in `done/`, und `spec/specification.md` auf `main` legt für die
Skalierungsmessung (`SPEC-203` Nr. 2, `SPEC-190`) fest: Zahl der Mandanten und Verteilung der Aufträge auf sie, Arbeit
je Auftrag, ob die Werte rechterelevant sind, und Fäden je Worker-Replikat. Das ist die benannte Spec-Lücke aus der
Closure von `slice-001`, erweitert um die Mandanten, die die Welle verlangt.

**Rückführungen:**

- `in-progress` → `next`: Aufbau und zweimal fünf Läufe passen nicht in einen Lauf; der Aufbau wird ein eigener Slice
  davor.
- Zurück nach `open` (aus `in-progress`): Die Umgebung nach `SPEC-188` ist nicht herstellbar, oder die Warteschlange
  aus `slice-040` trägt zwei Replikate nicht.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Skalierungszusage hält auch mit mehreren Mandanten nicht (übernommen aus `slice-040`) — **Ausgang: entfallen.**
  `SPEC-203` Nr. 2 c) legt die Messung auf einen Mandanten fest und misst die Last mehrerer nicht; die Zusage wird
  hier mit einem Mandanten gemessen.
- Mehrere Mandanten verteilen die Appends auf mehrere Kettenköpfe und heben die Quote, ohne dass ein einzelner Mandant
  sie erreicht; der Bericht weist dann eine Quote aus, die kein Mandant hat — **Ausgang: entfallen.** Mit einem
  Mandanten nach `SPEC-203` Nr. 2 c) gibt es einen Kettenkopf, und die Quote ist die dieses Mandanten.
- Der Rechtezähler fehlt (`slice-040`, benannt statt gebaut); auch der parallelisierbare Lauf nimmt ihn deshalb nicht
  geteilt (`SPEC-203` Nr. 2 a)). Für die Serialisierung parallelisierbarer Aufträge ist das gleichwertig, weil
  geteilte Sperren einander nicht ausschließen; es fehlen aber die Kosten der Sperre selbst, und der Bericht führt es
  als Abweichung — **Ausgang:** eingetreten: `slice-049` (§7).
- Der Messaufbau legt fest, was die Spezifikation offen lässt
  (`BEO-ALL/messaufbau-legt-offene-entscheidung-fest`) — **Ausgang:** entfallen (Begründung in §7).
- Die Messumgebung weicht von `SPEC-188` ab, und der Bericht ist mit der Messung des Release-Gates nicht vergleichbar
  — **Ausgang:** eingetreten: Folge ist die Messung des Release-Gates in `wave-008-release` (§7).

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

- **Was hat funktioniert:** Gemessen ist der Code aus `slice-040` über die `Basiskomposition`, kein Prototyp. Die Quote
  von [LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung)
  hält auf diesem Rechner in beiden Verbindungsquellen: 1,91 (Vorrat), 2,04 (je Transaktion), nach dem Rebase 1,93;
  jedes Paar ab 1,6, ohne Ergebnisabweichung, doppelte wirksame Änderung und Restbestand in 30 Läufen (Bericht §1, §9;
  Verifikation Zahlen-Abgleich). Die Sichtung aus §8 trug: Die Verbindungsquelle, die die Spezifikation offen lässt,
  ist nebeneinander gemessen statt gewählt, und erst so ist sichtbar, dass dieselbe Quote 46 oder 288 Aufträge je
  Sekunde bedeuten kann. Die Gegenprobe ist tragend: M1 und M2 der Verifikation machen sie rot.
- **Closure-Lauf:** Rechner w2, Stand `0801526` mit dieser Notiz und den Belegen im Register, ohne die Datei von
  `slice-049`. `make docs-check` Exit 0 (`d-check: 444 Datei(en) geprüft, 0 Befund(e)`); `make gates` Exit 0 in 55 s,
  Last vorher 0,3: `environment-check` 5/5 und 28/28, `baseline-verify: v7.0.0 OK`, `stempel: 23 von 25 stempelbaren
  Einheiten uebernommen`, Stichprobe `test-blf-catalog-jdk25` und `test-blf-persistence-postgresql-jdk21` `PASS`,
  `compose-pin-check: 11 Image-Zeile(n) geprueft`, `gesamt: 0 Befund(e)`, `stempel-check: Selbstprobe und Stempel
  gueltig`; `stempel/` unverändert.
- **Was ging anders als geplant:**
  - Die Obergrenze der Kette stand zunächst aus dem p50 der seriellen Spanne (rund 1000 je Sekunde), obwohl aus dem
    Protokoll das Mittel folgt (rund 900); die Gegenprobe deckte sieben Verfälschungen und hieß vollständig (Review
    F-2, F-3). Korrigiert in `cf76d24`, `b9a493c` und `d91f770`; die Nachschau rechnet 877 bis 962 je Sekunde nach,
    ihre Probe ergibt `GEGENPROBE 14 von 14 richtig`.
  - Ein Werkzeug des Skripts (`tail`) stand in keinem Inventar (F-1, HIGH); korrigiert in `b8dbbce`, Mutation der
    Umgebung in der Nachschau rot.
  - Hauptlauf und Nachmessung liefen auf Ständen vor dem Endstand; auf dem abgegebenen Stand liegen allein Proben mit
    1000 Aufträgen (V-8; Bericht §8, `README.md` der Belege).
  - Der Lauf mit rechterelevanten Werten nach `SPEC-203` Nr. 2 b) fiel vor dem Code aus dem Slice (§1, `4d6c584`).
- **Reviews:** `docs/reviews/2026-12-01-slice-043.md` (w1, Stand `f916b34`; 1 HIGH, 2 MEDIUM, 5 LOW, 3 INFO),
  Nachschau `docs/reviews/2026-12-01-slice-043-nachschau.md` (w1, Stand `90da1c7`; F-1 bis F-7 geschlossen, 1 INFO),
  Verifikation `docs/reviews/2026-12-01-slice-043-verifikation.md` (w3, Stand `62f66fd`; DoD bestätigt, 1 LOW,
  7 INFO). Implementer w2. Finding-Klassen im Register (unten).
- **Vorlage an den Menschen** (2026-12-01, Gruppenkanal, an den Operator; Entscheidung in §2, DoD-Punkt 3):
  1. [LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) unverändert,
     kein Change Request.
  2. Folge-Slice `slice-049`: Messlauf mit rechterelevanten Werten nach dem Bau des Rechtezählers.
  3. Benannte Spec-Lücke: Die Verbindungsquelle der Replikate fehlt in `SPEC-203` Nr. 2 e) und Nr. 1 (V-5); eine
     Spec-Änderung zieht sie nach.
  4. Trigger von [ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md)
     für diese Messung bestätigt, für das Release-Gate weiter scharf.
  5. Trigger von [ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) offen bis
     `slice-049`.
- **Steering-Loop-Eintrag:** Geschärfte Regel, vorgeschlagen für den Lese-Schritt der Closure von
  `wave-010-durchstich`: Ein Messbericht leitet keine Zahl ab, die er messen kann; jede abgeleitete Zahl nennt ihre
  Grundlage, das Feld des Protokolls und die Rechnung. F-2 hier (Obergrenze aus dem p50, das Mittel folgte aus dem
  Protokoll) und F-1 aus `slice-036` (Obergrenze aus der Laderate statt aus der Haltezeit) sind dieselbe Form.
  Auslöser: `BEO-ALL/aussage-ueber-den-messumfang-hinaus` (`slice-001`, `slice-036`, `slice-043` — 3×). Als Zielort
  vorgeschlagen: die Ablage-Regeln in `docs/plan/adr/belege/README.md`; wählen muss der Lese-Schritt. Dazu die
  **benannte Spec-Lücke** aus Vorschlag 3: Ohne Verbindungsquelle in `SPEC-203` misst das Gate mit derselben Quote
  einen Durchsatz zwischen 46 und 288 Aufträgen je Sekunde, und dieselbe Verdrahtung trägt die Latenz nach Nr. 1
  (V-5). Kein Zielort und kein Herkunfts-Anker: Verkörpert ist mit diesem Slice nichts
  (`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln).
- **Beobachtungs-Register (`../observations/`):**
  - `evidence/slice-043.md` in `BEO-ALL/struktur-id-in-commit-message` (F-8: `4d6c584` nennt `SPEC-203` zweimal) —
    **3×, erreicht mit diesem Slice die Schwelle**; Stand `offen` bis zum Lese-Schritt der Closure von
    `wave-010-durchstich`.
  - `evidence/slice-043.md` in `BEO-ALL/aussage-ueber-den-messumfang-hinaus` (F-2, F-3, V-1) — **3×, erreicht mit
    diesem Slice die Schwelle**; Stand `offen` bis zum Lese-Schritt, Vorschlag im Steering-Loop-Eintrag.
  - `evidence/slice-043.md` in `BEO-ALL/auslassung-ohne-benennung` (F-9: Prüfung der Kette und Outbox vor dem Lauf
    fehlten in der Liste der Abweichungen) — 6×, schon über der Schwelle; Stand `offen` bis zum Lese-Schritt.
  - `evidence/slice-043.md` in `BEO-ALL/tragende-stelle-ohne-fall` (N-1: Lesen von `fertig-<n>` und Befund
    `abgebrochen` ohne Fall) — 7×, schon über der Schwelle; Stand `offen` bis zum Lese-Schritt.
  - `evidence/slice-043.md` in `BEO-ALL/korrektur-erzeugt-neue-luecke` (N-1 aus der Korrektur `cf76d24`, die
    `befundeDesLaufs` und den Fall „Fehler eines Workers“ einführt) — 17×, Stand bleibt `verkörpert`; wie bei
    `slice-044`: Die Regel steht im Abschnitt Spec-Review des Reviewer-Skills, dieses Auftreten ist ein Code-Slice.
  - `BEO-ALL/werkzeug-eines-skripts-ohne-inventar/` neu angelegt (F-1), mit `evidence/slice-004.md` nachgetragen
    (Review F-7 dort, von seiner Closure an die Welle übergeben, nicht eingetragen) — 2×.
  - `BEO-ALL/beleg-und-gelaufener-stand-getrennt/` neu angelegt (F-4, F-5), mit `evidence/slice-001.md` nachgetragen
    (Nachschau N3 dort) — 2×.
  - `BEO-ALL/kommentar-beschreibt-nicht-den-code/` neu angelegt (F-6, V-4), mit `evidence/slice-036.md` nachgetragen
    (Review F-11 dort) — 2×.
  - `BEO-ALL/exit-code-trennt-befund-und-abbruch-nicht/` neu angelegt (F-7, V-3) — 1×.
  - Geprüft und nicht zitiert: `BEO-ALL/messaufbau-legt-offene-entscheidung-fest` — nicht eingetreten, die
    Verbindungsquelle ist in beiden Varianten gemessen und als offen benannt (Risiko 4 unten); bleibt 1×.
    `BEO-ALL/messung-unter-fremdlast` — fremde Container, Last und Kerne stehen in jedem Lauf; Proben unter Nebenlast
    heißen „kein Messwert“ (Review, Negativbefund Fremdlast). `BEO-ALL/werkzeugfehler-statt-befund` — gestrichen, und
    F-7 ist die umgekehrte Richtung (Werkzeugfehler als Erfolg). `BEO-ALL/uebergebener-befund-ohne-traeger` — jeder
    weiter offene Befund unten hat Trigger und Träger. `BEO-ALL/plan-tabelle-neben-dem-code` — die Verifikation fand
    zwischen §3 und Code nichts (Abschnitt Plan gegen Code). V-2, V-5 bis V-7, F-10 haben keine Klasse; je einmal
    beobachtet, benannt unter den Befunden.
  - Über der Schwelle stehen mit diesem Slice neu `struktur-id-in-commit-message` (3×) und
    `aussage-ueber-den-messumfang-hinaus` (3×), weiter `auslassung-ohne-benennung` (6×) und
    `tragende-stelle-ohne-fall` (7×), dazu die verkörperte `korrektur-erzeugt-neue-luecke` (17×). Den Lese-Schritt
    löst die Closure von `wave-010-durchstich` aus.
- **Folge-Slices:** `slice-049` (Skalierungsmessung mit rechterelevanten Werten) — eine Datei in `open/`
  (Vorschlag 2). Start, wenn der Rechtezähler (`SPEC-386` Nr. 6) gebaut ist.
- **Befunde je Ausgang:**
  - F-1 bis F-7 — **geschlossen** (Nachschau, Tabelle „Stand je Befund“, mit eigener Probe je Befund).
  - F-8 (LOW) — **Übergabe an die Closure von `wave-010-durchstich`:** Die Nachricht von `4d6c584` liegt auf `main`
    und bleibt; das Register steht mit diesem Slice bei 3× (oben). Den Hook-Kandidaten, der `SPEC-*` und `ARC-*` in
    der Commit-Nachricht abweist, hat die Closure von `slice-046` schon der Closure von `wave-001-geruest-und-gates`
    übergeben; die Welle, die zuerst schließt, liest ihn.
  - F-9 (INFO) — **geschlossen:** Bericht §10 „Mandant und Messbestand“ nennt die fehlende Prüfung der Kette vor dem
    Lauf und die unverarbeitete Outbox (`d91f770`).
  - F-10 (INFO) — **weiter offen** mit Trigger: der nächste Eingriff in `Steuerung.kt` des Quellsatzes `messung`,
    erwartet mit `slice-049` (dort §3); dann trägt das Mittel je Lauf einen anderen Feldnamen als der Median der
    Lauf-p50.
  - F-11 (INFO), V-6 (INFO) — **geschlossen** mit `slice-049` in `open/` (Vorschlag 2).
  - N-1 (INFO) — **weiter offen** mit Trigger: der nächste Eingriff in die Gegenprobe, erwartet mit `slice-049`, der
    die Zählung der Ereignisse für den zweiten Bestand anpasst; → Register (oben).
  - V-1 (LOW) — **weiter offen** mit Trigger: der nächste Eingriff in `tools/repo/skalierungsmessung.sh`, erwartet mit
    `slice-049`; dann bekommt die Steuerung ihre Zeile `ZUTEILUNG`. Auf keine Zahl wirkt es (Verifikation).
  - V-2 (INFO) — **weiter offen** mit demselben Trigger: Die Fäden je Replikat kommen ins Protokoll; spätestens das
    Release-Gate braucht die Zeile.
  - V-3 (INFO) — **weiter offen** mit demselben Trigger: `make skalierungsmessung` trennt Befund und Abbruch nicht im
    Exit-Code; → Register (oben).
  - V-4 (INFO) — **weiter offen** mit Trigger: der nächste Eingriff in `Verbindungen.kt` oder `Steuerung.kt`; der
    Kopplungs-Kommentar nennt dann den Abbruch des Laufs; → Register (oben).
  - V-5 (INFO) — **geschlossen:** Der Ort der Spec-Lücke ist entschieden, `SPEC-203` Nr. 2 e) und Nr. 1 (Vorschlag 3,
    Steering-Loop-Eintrag); die Spec-Änderung selbst ist übergeben (unten).
  - V-7 (INFO) — **geschlossen** mit dieser Notiz: Vorlage an den Menschen oben, Entscheidung in §2, DoD-Punkt 3.
  - V-8 (INFO) — **geschlossen:** Bericht §8 und `README.md` der Belege nennen den Stand jedes Protokolls; die
    Verifikation führt den Befund als Stand und Hinweis.
- **Übergeben an die Closure von `wave-010-durchstich` — hier nicht entschieden:**
  1. Die Entscheidung des Menschen zu den Vorschlägen 1 bis 5 liegt vor (§2, DoD-Punkt 3); die Welle übernimmt sie
     in ihren vierten Closure-Punkt.
  2. Die Spec-Änderung zur Verbindungsquelle (Vorschlag 3), als eigener Commit an `spec/`.
  3. Trigger-Audit von [ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) und
     [ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) nach den Vorschlägen 4 und 5.
  4. Lese-Schritt für `struktur-id-in-commit-message` (F-8) und `aussage-ueber-den-messumfang-hinaus` (Vorschlag
     im Steering-Loop-Eintrag), beide 3× mit diesem Slice.
- **Risiken aus §6:**
  1. Mehrere Mandanten halten die Zusage nicht — **entfallen** (Begründung in §6: `SPEC-203` Nr. 2 c)).
  2. Mehrere Kettenköpfe heben die Quote — **entfallen** (Begründung in §6: ein Mandant, ein Kettenkopf).
  3. Rechtezähler fehlt — **eingetreten:** Die Kosten der Sperre fehlen in der Messung, der Lauf nach `SPEC-203`
     Nr. 2 b) fehlt ganz (Bericht §10). Folge-Slice `slice-049` (Vorschlag 2) misst beide Bestände mit gebautem
     Rechtezähler.
  4. Messaufbau legt fest, was die Spezifikation offen lässt — **entfallen:** nicht eingetreten. Die einzige nach §4
     offene Größe, die Verbindungsquelle, ist in beiden Varianten gemessen; der Bericht wählt keine (§10
     „Verbindungsquelle“) und nennt die Lücke als Spec-Lücke (§9). Für `slice-049` steht das Risiko dort neu in §6.
  5. Messumgebung weicht von `SPEC-188` ab — **eingetreten:** virtuelle Maschine mit 8 vCPU statt des CI-Runners mit
     4 vCPU, kein eigener Lastgenerator (Bericht §2, §10). Jedes Urteil des Berichts gilt „auf diesem Rechner“, und
     Vorschlag 4 hält den Trigger für das Release-Gate scharf. Folge ist die Messung des Release-Gates in
     `wave-008-release` (Roadmap, Spalte „Wichtigste Slices“); eine Slice-Kennung hat sie noch nicht, weil Slices erst
     bei der Eröffnung einer Welle entstehen. Kein Carveout: Kein Gate ist rot, keine Zusage gesenkt.
- **Drei Paarungen:** prüft die Closure der Welle.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/messaufbau-legt-offene-entscheidung-fest` (1×), als Risiko
in §6.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

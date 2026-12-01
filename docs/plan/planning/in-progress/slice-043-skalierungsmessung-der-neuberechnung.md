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

- [ ] Ein `make`-Target baut die Messung auf und fährt sie: Messbestand über die Driving Ports (`SPEC-203` Nr. 1,
      Absatz Messbestand), 10.000 Neuberechnungsaufträge aus der dauerhaften Warteschlange von `slice-040`, Audit-Kette
      aktiv, Mandanten und übrige Größen nach der Festlegung aus §4, Umgebung nach `SPEC-188` mit Protokoll jeder
      Zuteilung.
- [ ] Je Konfiguration, ein und zwei Worker-Replikate, fünf Läufe; der Bericht nennt Median, Quote gegen
      `SCALING_MIN_SPEEDUP` (`SPEC-190`), den seriellen Anteil der Kette, Ergebnisgleichheit, doppelte wirksame
      Änderungen und den Restbestand der Warteschlange
      ([LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung)).
- [ ] Der Messbericht liegt unter `docs/plan/adr/belege/0023/` (MR-001) und schlägt die Folge für
      [LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) und für die Trigger von
      [ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) und
      [ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) vor; er ist dem Menschen vorgelegt.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review.
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine Beobachtung“ in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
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
  als Abweichung — **Ausgang:** bei Closure.
- Der Messaufbau legt fest, was die Spezifikation offen lässt
  (`BEO-ALL/messaufbau-legt-offene-entscheidung-fest`) — **Ausgang:** bei Closure.
- Die Messumgebung weicht von `SPEC-188` ab, und der Bericht ist mit der Messung des Release-Gates nicht vergleichbar
  — **Ausgang:** bei Closure.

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

Offen.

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

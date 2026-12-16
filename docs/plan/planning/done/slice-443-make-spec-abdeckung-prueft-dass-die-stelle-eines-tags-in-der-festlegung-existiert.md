# Slice slice-443: `make spec-abdeckung` prüft, dass die Stelle eines Tags in der Festlegung existiert

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md) — Werkzeug-Slice ohne eigene Untergrenze, wie
slice-371 und slice-407 (§4 der Welle); er zählt nicht gegen das WIP-Limit in §5 der Welle, weil er weder
`tools/repo/coverage/untergrenzen.txt` noch `SPEC-539` schreibt.

**Bezug:** [ADR-0113](../../adr/0113-existenz-von-stellen-in-abdeckungstags-pruefen.md) (`Accepted`) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Nr. 1 und Nr. 6; ist
`Accepted` und wird nicht überschrieben, eine Änderung kommt als Folge-ADR) ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) (Herkunft der Ergebnisse, bleibt
unberührt) · [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) (Nr. 4 a), Stempelprüfung).

**Berührte Spec-Stellen:** `SPEC-545` Anm. 12 Nr. 1 a) bis c), Nr. 4, Nr. 5 und Nr. 6 samt Historie.
Der E2E-Pfadabgleich folgt `SPEC-542` Anm. 10 Nr. 7 und `SPEC-513` Anm. 6 Satz 3.

**Verantwortlich:** Codex (Implementer, Zweig `slice-443-umsetzung`).

**Autor:** Claude (Planner, aus der Nachschau der Slices 334, 418, 420, 423 und 424). **Datum:** 2026-12-13.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `make spec-abdeckung` meldet einen Tag `@spec SPEC-<NNN> Nr. <k> [<x>)]`, dessen Nummer oder Buchstabe in der
Gliederung der Festlegung nicht steht, als Befund `stelle-nicht-definiert` mit `pfad:zeile`. Heute nennt der Tag nur
eine Kennung, und das Werkzeug prüft allein die Kennung: Der Freitext hinter ihr gehört nicht zum Schlüssel der Matrix
(`SPEC-545` Anm. 12 Nr. 1 c)), und die Stelle ist Grenze 1 des Sensors und der ADR (Bedeutung des Tags). Der Anlass sind
falsche Stellennummern, die erst die Nachschau eines Reviews fand: `Nr. 3 f)` statt `Nr. 2 g)` in slice-334, zwei
Funde in slice-420 (F-4, F-5), einer in slice-424 (F-9) und einer in slice-418 (F-3). Eine tote Nummer oder ein toter
Buchstabe ist mechanisch prüfbar und braucht kein Review.

**Reihenfolge im Slice:** Auf die [Entscheidung in §7](#entscheidung-und-übergabe) folgen Werkzeug und Selbsttest.

**Fragen des Planners für die Entscheidung:**

1. **Gliederung der Festlegung:** was `Nr. k` und `x)` benennen. Vorschlag: `Nr. k` ist ein Absatz am Zeilenanfang der
   Form `k. ` im Abschnitt der `SPEC-<NNN>` (bis zur nächsten Überschrift), `x)` ein Punkt `- x)` darunter; ein
   Unterpunkt `(m)` hinter dem Buchstaben wird nicht geprüft. Offen: die Festlegungen eines Werkzeugs mit `Anm. n`
   (Tags der Form `SPEC-545 Anm. 12 Nr. 3 b)`), Abschnitte, in denen die Buchstaben ohne Nummer stehen, und Abschnitte
   ohne Gliederung.
2. **Reihenfolge der Befunde:** Ein Tag mit toter Kennung meldet nur `nicht-definiert`; ob ein Tag mit toter Nummer
   und totem Buchstaben einen Befund oder zwei trägt, legt die Festlegung fest.
3. **Geltung für Kennungen außerhalb von `SPEC-`:** Vorschlag: nicht geprüft; ein Freitext hinter `LH-FA-<NN>` (etwa
   `Nr. 9`) benennt keine Stelle in einer Gliederung, die das Werkzeug liest.
4. **Fallliste und Matrix:** ob die Tags der Befunde wie bei den anderen Befunden aus beiden entfallen (`SPEC-545`
   Anm. 12 Nr. 4 und der Sensor, Exit 1) und ob sich die Ausgabe ohne Befund byte-gleich hält. Vorschlag: ja, beides.

**Nicht geprüft wird, ob der Satz an der Stelle den Fall trägt** — das bleibt Grenze 1 und das Review.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Urteil, ob ein Satz den Fall trägt — Grenze 1 der ADR ist permanent; ein Werkzeug kann Wortlaut nicht gegen
  Verhalten lesen, und eine Prüfung der Existenz täuschte sonst eine Prüfung der Bedeutung vor.
- Keine Änderung an Testquellen — Tags mit toter Stelle, die der Lauf im Bestand findet, korrigiert der
  Nachtag-Slice des Moduls oder ein Folge-Slice, den der Planner dann schneidet (§4, Rückführung); dieser Slice
  bliebe sonst ein Test-Slice mit einem Werkzeug-Gegenstand.
- Kein Nachtaggen und kein strenger Modus — beides tragen die Nachtag-Slices und der Re-Evaluierungs-Trigger der ADR
  (`BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung`); die Aufnahme der Matrix in `make gates` ist eine eigene
  Entscheidung.
- Kein Ergebnis für Integration und E2E — das trägt
  [slice-432](../in-progress/slice-432-ergebnis-der-integrations-und-e2e-faelle-in-die-matrix-aufnehmen.md).
  Beide Slices ändern dasselbe Werkzeug und teilen den Start-Trigger in §4.
- Keine Änderung des Lastenhefts und keine Änderung der Untergrenzen — die Matrix ist ein Werkzeug der Entwicklung,
  und `tools/repo/coverage/untergrenzen.txt` bleibt unverändert.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Entscheidung: Die Antworten zu den vier Fragen stehen in [§7](#entscheidung-und-übergabe).
      [ADR-0113](../../adr/0113-existenz-von-stellen-in-abdeckungstags-pruefen.md) ist `Accepted` und steht im
      Index. Die Fassung von `SPEC-545` Anm. 12 Nr. 1 c) und Nr. 4 bis 6 samt Historienzeile ist übernommen.
- [x] Werkzeug: `tools/repo/spec-abdeckung.sh` meldet `stelle-nicht-definiert` nach der Entscheidung. Der Selbsttest
      (`make spec-abdeckung-selbsttest`) trägt je Zelle des Zustandsraums in §3 ein Beispiel mit gestelltem Baum und
      genauer Befundmenge, und jede Mutation der Prüfung aus §3 ist in `MUTATIONEN` und macht mindestens ein Beispiel
      rot. Bei einer Eingabe ohne Befund bleiben Fallliste, Matrix und Exit byte-gleich zum Stand davor.
- [x] Beschreibung: `harness/sensors/spec-abdeckung.md` (Grenze 1, Ausgabe und Ausgänge, Beispiele) und die Zeile des
      Targets in `harness/README.md` §Sensors tragen die neue Prüfung im selben Commit wie das Werkzeug; die Zeile nennt
      keine Zahl, die kein Lauf gegen den Bestand hält.
- [x] Satztabelle (§7): Jeder Satz der zitierten Stellen — `SPEC-545` Anm. 12 Nr. 1 a) bis c), Nr. 4, Nr. 5 und Nr. 6 in
      der neuen Fassung und Grenze 1 und 5 des Sensors — steht mit seinem Ausgang: Zelle mit Fall, Probe mit Träger
      oder Ausnahme mit Grund.
- [x] Zustandsraum: §3 nennt je Eingang seine Stände und, wo die Festlegung eine Rangfolge setzt, die Paare; die Fälle
      des Selbsttests folgen aus dieser Matrix, nicht aus Einzelbeispielen.
- [x] Bestand: `make spec-abdeckung` am Stand nach dem letzten Merge von `main` meldet kein `stelle-nicht-definiert`
      (§4, Rückführung, falls es eines meldet).
- [x] Kein Stempel entsteht neu: `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen
      Stempel, belegt in §7 ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)); der Diff berührt
      keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7 (keine Datei unter `referenzanwendung/`, nicht der Rahmen nach
      `SPEC-513` Anm. 6 Satz 3, keines der Skripte der E2E-Targets), also fährt die Closure kein E2E-Target.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

Die Liefer-Punkte sind die ersten drei: Entscheidung, Werkzeug, Beschreibung; Satztabelle, Zustandsraum, Bestand und die
Prüfung von Stempel und E2E-Auslösern belegen sie.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `docs/plan/adr/` (Folge-ADR), `docs/plan/adr/README.md` | neu, update | [ADR-0113](../../adr/0113-existenz-von-stellen-in-abdeckungstags-pruefen.md) begrenzt die Änderung an [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) auf die Stellenprüfung und ihre Verweise |
| `spec/specification.md` (`SPEC-545` Anm. 12 Nr. 1 c), Nr. 4, Nr. 5, Nr. 6, Historie) | update | Befund `stelle-nicht-definiert` und Gliederung, die das Werkzeug liest; ohne ADR- oder Slice-Kennung |
| `tools/repo/spec-abdeckung.sh` | update | Gliederung der Festlegung lesen (`gueltig(k)` und `def[]` kennen heute nur die Kennung), Stelle aus dem Freitext lesen, Befundzeile `B pfad zeile stelle-nicht-definiert <Kennung und Stelle>` |
| `tools/repo/spec-abdeckung/beispiele.sh` | update | je Zelle des Zustandsraums ein gestellter Baum (`b_nicht_definiert` und `b_randformen` sind die Nachbarn) |
| `tools/repo/spec-abdeckung-selbsttest.sh` | update | Mutationen der Prüfung in `MUTATIONEN` |
| `harness/sensors/spec-abdeckung.md` | update | Grenze 1 (die Stelle ist geprüft, der Satz nicht), Ausgabe und Ausgänge (neuer Grund), Beispiele |
| `harness/README.md` §Sensors | update | Zeile von `make spec-abdeckung-selbsttest`; keine Zahl aus dem Bestand ohne Lauf |
| `docs/developer/spec-abdeckung.md` | update, nur bei Änderung der Ausgabe | die Matrix bleibt bei Bestand ohne Befund byte-gleich und wird dann nicht neu erzeugt |

Gelesen wurden `SPEC-121` Nr. 4 (Exit), `SPEC-185` Anm. 2, `SPEC-222` Nr. 5, `SPEC-454` Nr. 12 und `SPEC-542`
Anm. 10 Nr. 8 (Gliederung) sowie Grenze 1 und 5 des [Sensors](../../../../harness/sensors/spec-abdeckung.md).

- **Ansatz:** Das Werkzeug liest die Gliederung wie die Erkennung von `make umzugsbilanz` die Fälle liest: zeilenweise
  am Text, mit `awk`, ohne Parser (`SPEC-545` Anm. 12 Nr. 4). Keine neue Abhängigkeit, kein Docker, kein Gradle.
- **Zustandsraum der Prüfung** — die Fälle des Selbsttests folgen aus den Ständen je Eingang; wo die Festlegung eine
  Rangfolge setzt, stehen die Paare:

| Eingang | Stände |
|---|---|
| Kennung | `SPEC-<NNN>` mit Abschnitt unter einer Überschrift · `SPEC-<NNN>` mit Anm.-Bindung aus Tabellenzelle · `SPEC-<NNN>` allein mit Tabellenzeile ohne solche Bindung · tot (`nicht-definiert`) · `LH-…` · Katalog-Kennung |
| Gliederung der Festlegung | nummeriert mit Buchstaben · nummeriert ohne Buchstaben · nur Buchstaben ohne Nummer · `- (x)` · linksbündige Buchstabenliste nach Tabelle unter Nummer · ohne Gliederung · Marker im Codeblock, Zitat oder in Tabellenzelle (zählt nicht) · gleiche Nummer oder Anmerkung in zwei Abschnitten · Anmerkung mit und ohne Nummern |
| Stelle im Freitext | keine · `Nr. k` · `Nr. k x)` · `Nr. k x) (m)` · `x)` allein · `Nr. j und Nr. k` · `Nr. j und Nr. k x)` · `Nr. j bis k` · `x) bis y)` · `Anm. n` · `Anm. n Nr. k x)` · Liste mit Komma, `und` oder ausgelassenem `Nr.` · Bereich mit vorhandenen Enden und Lücke in der Mitte · absteigend (`Nr. 2 bis 1`) · Wechsel des Nummernkontexts (`Nr. 2 a) bis Nr. 3 b)`) · Freitext hinter der Stelle (`Nr. 2 Prüfung nicht abschaltbar`, `Nr. 4 a) Status nicht ermittelbar`) |
| Lage des Tags | KDoc über mehrere Zeilen · einzeiliges `/** @spec … */` · mehrere Tags an einem Fall · Tag der Klasse und Tag des Falls mit derselben Kennung, verschiedener Stelle |
| Stelle gegen Gliederung | Nummer da, Buchstabe da · Nummer da, Buchstabe tot · Nummer tot, Buchstabe da unter anderer Nummer · beide tot · Buchstabe unter Nummer, die keine Buchstaben trägt · Anmerkung in anderem Abschnitt oder ohne Bindung · gültiges Klassen-Tag und fehlerhaftes Fall-Tag derselben Kennung und umgekehrt |

- **Paare mit Rangfolge:** Je Tag-Zeile hat der erste zutreffende Grund Vorrang. Ein leerer Tag ergibt
  `ohne-kennung`, auch wenn das KDoc kein Ziel hat. Ein Tag mit Kennung ohne Ziel ergibt `ohne-ziel`, auch bei
  toter Kennung. Eine gebundene tote Kennung ergibt `nicht-definiert`. Bei einem gebundenen Tag mit definierter
  Kennung steht ein `stelle-nicht-definiert` für die erste fehlende Stelle oder den ersten gescheiterten Bereich.
  Exit 2 geht vor Exit 1.
- **Gegenproben mit genauer Befundmenge:** Ein KDoc mit `/** @spec */` ohne Ziel meldet allein `ohne-kennung`.
  Ohne Ziel meldet `@spec SPEC-999 Nr. 8 z)` allein `ohne-ziel`; derselbe Tag an einem Testfall meldet allein
  `nicht-definiert`. Ein gestellter Abschnitt definiert die Nummern 1 bis 3 sowie `Nr. 2 a)` und `Nr. 3 b)`.
  `Nr. 2 bis 1` und `Nr. 2 a) bis Nr. 3 b)` ergeben je einmal `stelle-nicht-definiert` für den ganzen
  Bereich. Ein eigener Baum definiert nur die Nummern 1 und 3 und erwartet für `Nr. 1 bis 3` genau denselben
  Grund. Die drei fehlerhaften Tags entfallen jeweils aus Fallliste und Matrix.
- **Mutationen der Prüfung** (jede mit mindestens einem roten Beispiel, Zahl und Namen stehen in §7):
  die Prüfung der Nummer entfällt · die Prüfung des Buchstabens entfällt · der Buchstabe wird gegen jede Nummer der
  Festlegung statt gegen die genannte gelesen · bei `Nr. j und Nr. k` wird nur die erste Nummer geprüft · eine Nummer
  in einem umzäunten Block zählt · die Gliederung einer Nachbar-Festlegung wird mitgelesen (Abschnittsgrenze
  verschoben) · eine Kennung ohne Stelle erhält einen Befund · ein Tag mit totem `SPEC-` meldet beide Gründe. Die
  Gegenproben halten außerdem die Anm.-Bindung über ihre Tabellenzeile, die drei Fehlerfälle eines Bereichs und
  die Prüfung der Tags vor der Zusammenführung von Klasse und Fall.
- **Beleg des Anlasses:** Die Funde der Nachschau (slice-334, slice-418, slice-420, slice-424) sind Stellen, die in der
  Gliederung der Festlegung so nicht stehen, eine Nummer oder ein Buchstabe unter der falschen Nummer. Je ein
  gestelltes Beispiel bildet diese beiden Formen nach; die Fundstellen selbst sind in den Closure-Notizen der Slices
  nachzulesen und werden hier nicht wiederholt.
- **Lesart der Stelle:** Die vom Architect geprüften Formen und ihr Ausgang stehen im
  [Bestandsabgleich](#bestandsabgleich). Der Implementer hält den endgültigen Leser gegen den dann aktuellen Bestand.


### Implementierungsweg und Prüfungen

Der Abgleich auf `4de439d32` findet unter den aktiven Plänen allein in Slice 443 einen Schreibpfad des Werkzeugs.
Die vorhandene Definitionserkennung liefert zusätzlich die Abschnittsbindung und Marker für Anmerkung, Nummer
und Buchstabe. Die Bindungsprüfung liest diese Marker am gebundenen Tag vor dem Sammeln der Klassen- und Fall-Tags.
Das Orakel bleibt der Wortlaut von `SPEC-545` Anm. 12 Nr. 1 c) und Nr. 4. Die beiden Sensorzeilen gelten für den
Bestandslauf und den Selbsttest. Die Ausgaben und die Stempel bleiben bei befundfreiem Bestand bytegleich.

| Selbsttest | Zustände und erwarteter Ausgang |
|---|---|
| `voll`, `katalogtabellen` | Vollmatrix und Fallliste mit Stellenangabe wie bisher; gleiche Kennung und gleicher Freitext, nachdem auch die gestellte Spezifikation die unveränderten Stellen definiert |
| `stellen_gueltig` | Freie, nummerierte und geklammerte Buchstaben, linksbündige Liste nach einer Tabelle, Liste und Bereiche innerhalb eines Kontexts; Anmerkung mit und ohne Nummer, Tabellenbindung in Code-Span, Überschrift hat Vorrang, Freitext und numerische Unterpunkte bleiben erhalten |
| `stellen_fehlen` | Tote Nummer, toter Buchstabe, Buchstabe aus anderer Nummer, Gliederungsmarker in Zaun, Zitat, Tabelle und Nachbarabschnitt; je Tag genau die erste fehlende Komponente; Kennung ohne Stelle, Lastenheft und Katalog zählen weiter |
| `stellen_anmerkungen` | Hinweis ohne passende Anmerkung oder Abschnittsbindung, Marker hinter anderer Anmerkung bzw. ohne Anmerkungsangabe, Tabelle ohne eigene Bindung; gleicher Anmerkungsname in Nachbarabschnitt erweitert den Kontext nicht |
| `stellen_bereiche` | Absteigende Grenzen, Wechsel des Nummernkontexts, Lücken innen und an Enden, Ebenenwechsel, fehlende spätere Stelle der Folge; ganze gescheiterte Spanne in genau einem Befund |
| `stellen_vorrang` | Eine gültige Zeile der Klasse oder des Falls zählt trotz zweiter fehlerhafter Zeile derselben Kennung; leeres und verwaistes KDoc sowie tote Kennung behalten ihren ersten Grund |
| `ohne_herkunft` | Ein sonst gebundener Tag mit fehlender Stelle erzeugt bei Exit 2 keine Befundzeile und keine Ausgabe-Datei |

Die Bezugs-ADRs führen für diesen Werkzeug-Slice keine Lastenheftanforderung. Von den Liefer-Punkten bleiben
Existenzprüfung, Selbsttest und beide Sensorbeschreibungen hier. Testquellkorrekturen, neue Stufenberichte und die
Zuordnung zum Wortlaut behalten die Träger oder Grenzen aus §1. Keine neue Ausgabeform und kein weiteres Gate.

- **Zaunprobe:** Der Selbsttest auf `e3c1cc08d` liefert Exit 2 von Make nach 103 s. Die 33 gestellten Beispiele
  stimmen, und 73 Varianten machen ein Beispiel rot. `nummer-im-zaun` überlebt. Die Variante liest unmittelbar
  vor `tools/repo/spec-abdeckung.sh` Zeile 135 einen linksbündigen Nummernmarker aus einem aktiven Zaun. Der
  gestellte Fall `stellen_fehlen` setzt `5.` mit zwei Leerzeichen. Das Beispiel stellt `5.` linksbündig in
  einen eigenen Codezaun. Der gebundene Tag auf Zeile 17 des Kotlin-Eingangs muss genau
  `stelle-nicht-definiert: SPEC-120 Nr. 5` melden. `codezaun_am_listenmarker` belegt zusätzlich die Öffnungsform
  am Listenmarker.

### Nacharbeit zur Formgrenze des Markers

Die unabhängige Prüfung auf `a194e5c9c` bezeichnet in `30901b943` drei Übergänge derselben Zustandsklasse. Die
Gegenprobe `stellen_formgrenzen` verwendet definierte Abschnitte mit eigener Nummernfolge vor und unter `Anm. 1`.
Jeder Tag steht an einem eigenen Fall. Der Lauf vergleicht die genaue Befundmenge und den unveränderten Freitext
aller gültigen Tags sowie ihre Zählung in der Matrix.

| Review | Eingang und Orakel nach `SPEC-545` Anm. 12 Nr. 1 c) und Nr. 4 | Mutation |
|---|---|---|
| F-1 | Satzzeichen, Anführungszeichen und Ellipse begrenzen vollständige Nummern, Buchstaben und Anmerkungen. Fehlende Marker melden genau den Stellenbefund. Angrenzende Buchstaben und `_` sind Wortfortsetzungen. Die bisherige Behandlung expliziter und übernommener Dezimalanfänge bleibt im Vergleich belegt. | Nummer oder Buchstabe nur mit alter Satzzeichenmenge lesen, oder ihre Wortgrenze jeweils weglassen |
| F-2 | Auf `Anm. 1` folgen erste Nummer oder freier Buchstabe direkt, nach Komma oder `und`; Gliederung und Befund bleiben unter `Anm. 1`. Anmerkung allein und Anmerkung mit einer Prosa-Fortsetzung zählen. | Komma beziehungsweise `und` nach Anmerkung auslassen |
| F-3 | Auf Buchstabe oder Nummer folgen optional Unterpunkte `(1)`, `(0)` und `(01)` vor `und`, Komma oder `bis`. Jeder spätere erkennbare Marker wird geprüft. Ein ausgeschriebener Klammerzusatz beginnt den übrigen Freitext. | Unterpunkte wieder auf positive Zahlen ohne führende Null begrenzen |

Die Satzzuordnung in §7 führt die Fälle bei Markergrenze, Anmerkungsanfang, Trennwörtern und Unterpunkten nach.
Die Änderung betrifft weiterhin nur den Freitextbeginn. Der Befundvorrang und die Verknüpfung von Klassen- und
Fall-Tags verwenden dieselben Ausgänge aus §3.

Der rote Selbsttest auf `a0332b039` endete nach 234 s mit Exit 2 von Make. Bei 38 Tags meldete der Leser
zwei der 20 erwarteten Befunde. Die Fallliste nahm 18 fehlerhafte Tags zusätzlich auf. Der gesetzte Marker vor
Satzzeichen, die Folgestelle nach Anmerkung und der Unterpunkt mit Null stehen jeweils im beobachteten Diff.

Die Zusatzproben verbinden Anmerkung und numerischen Unterpunkt vor Komma oder `und`. Ohne Trennwort beginnt
mit dem Unterpunkt die Fortsetzung im Freitext. `Anm. 1 bis Nr. 999` und `Anm. 1 (01) bis a)` haben zwei
lesbare Grenzen auf verschiedenen Ebenen. Der Befund nennt den ganzen gescheiterten Bereich. Dieselbe Regel
hält `Anm. 9 bis Nr. 1` bei fehlender erster Grenze. `Anm. n` steht am Anfang des strukturierten Freitexts.
Die Fortsetzungen `bis Anm. 9` und `bis Abschnitt Nr. 999` bleiben Freitext. Die Gegenmutation behandelt die
Ebenenmischung als Freitext. Der erweiterte Fall erwartet 25 Stellenbefunde und 22 akzeptierte Tags.

#### Vollständige Wortgrenze nach Nachschau

Die unabhängige Nachschau `0e54e9423` beobachtet in F-4 dieselbe Formklasse wie F-1. Die bisherige
Zeichenliste lässt den Befund bei U+203C hinter dem Buchstaben und U+202F hinter der Zahl aus. Der vollständige
Marker endet vor einem Zeichen außerhalb der Unicode-Klasse aus Buchstaben und Zahlen sowie dem Unterstrich.
Ein solches Wortzeichen direkt hinter der Stelle schließt die Erkennung dieses Markers aus.

Allein der AWK-Schritt für die Zusammenführung wertet diese Klasse in `C.UTF-8` aus. Die Werkzeugsprache und die
Einlesung von Kennung und Gliederung bleiben einschließlich Sortierung und Matrixerzeugung in `C`. `C.UTF-8` steht
bereits in der Laufumgebung nach `SPEC-513`. Der Abstand im Inneren der Marker und die dezimalen Randfälle folgen
weiter ihren bisherigen Regeln. Der Bestandsvergleich hält die beiden Ausgaben bytegenau.

`stellen_formgrenzen` ergänzt U+203C und U+202F hinter vorhandenen und fehlenden Markern, U+3002 als weitere
Interpunktion, die volle Ziffernfolge vor Satzzeichen und direkt anschließende nicht-ASCII-Wortzeichen. Die
Fallliste enthält jede gültige Zeile im Original. Die Gegenmutation setzt die Zusammenführung zurück auf `C`.
Die bestehenden Varianten mit enger Satzzeichengrenze bleiben als Gegenproben erhalten.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Kein Slice in `in-progress/` ändert `tools/repo/spec-abdeckung.sh`,
`tools/repo/spec-abdeckung/` oder `SPEC-545` Anm. 12; das tut auch
[slice-432](../in-progress/slice-432-ergebnis-der-integrations-und-e2e-faelle-in-die-matrix-aufnehmen.md), und beide schärfen
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) mit einer Folge-ADR. Geprüft wird am
Start mit `git grep -l 'spec-abdeckung' -- docs/plan/planning/in-progress/`; wer zuerst startet, schließt zuerst, der
zweite zieht seinen Plan nach dem Merge gegen den neuen Stand der Datei nach. Der Slice startet mit dem Lauf des
Architects; der Implementer beginnt erst, wenn die Entscheidung in §7 steht.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Gliederung der Festlegungen lässt sich nicht
  zeilenweise lesen, weil die Stelle in zwei oder mehr Formen des Bestands (Abschnitt mit `Anm. n`, Buchstaben ohne
  Nummer) je einen eigenen Leser brauchen; dann teilt der Planner nach der Form der Gliederung. Die Zahl der Formen
  steht in §7.
- `in-progress` → `open` (blockiert): `make spec-abdeckung` meldet am Bestand mindestens ein `stelle-nicht-definiert`.
  Dann nennt §7 die Dateien und Zeilen, der Planner schneidet einen Folge-Slice, der die Tags korrigiert (oder ordnet
  sie dem Nachtag-Slice des Moduls zu), und dieser Slice schließt nach seinem Merge. Eine Matrix mit Befund wird nicht
  committet (Sensor, Grenze 4).

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Entscheidung steht (Spezifikation und, falls verlangt, Folge-ADR auf `Accepted`), `make spec-abdeckung-selbsttest`
und `make gates` sind auf dem Stand grün, der nach `main` geht, `make spec-abdeckung` meldet am Bestand kein
`stelle-nicht-definiert`, und die Satztabelle in §7 hat für jeden Satz einen Ausgang. Der Lerneintrag benennt, ob die
Regel 3 in §5 der Welle („`make spec-abdeckung` prüft allein Form und Existenz der Kennung“) nach der Closure so
weiterhin stimmt: Sie verlangte vom Reviewer das Lesen der Stellennummer gegen den Wortlaut; sie gilt künftig für die
Frage, ob der Satz den Fall trägt, nicht für die Existenz der Stelle. Die Wellenzeile zieht der Planner bei der
Closure dieses Slice nach.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Gliederung des Bestands umfasst mehrere Formen. **Ausgang: eingetreten.** Das Review des
  Zeilenlesers fand drei Fortsetzungsformen, bei denen eine spätere Stelle der Prüfung entging. §7
  belegt die reproduzierten Befunde und ihre Abdeckung durch die korrigierten Gegenproben.
- Der aktuelle Tagbestand kann fehlende Stellen enthalten. **Ausgang: entfallen.** Die Schlussmessung
  in §7 liefert keine Formbefunde und hält die Matrix und Fallliste bytegleich zur Referenz.
- Die Schreibpfade des Werkzeugs sind mit Slice 432 gekoppelt. **Ausgang: entfallen.** Der Pfadabgleich
  für den letzten Merge bestätigt die unveränderte Werkzeugbasis. Slice 432 war weiterhin offen.
- Der fachliche Bezug eines Tags benötigt die Assertion im Test. **Ausgang: entfallen.** Grenze 1 des
  Sensors und die Satztabelle binden diese Prüfung an das Review.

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

### Entscheidung und Übergabe

Der Mensch hat Option B am 2026-12-15 angenommen. Die Freigabe steht in der Geschichte von
[ADR-0113](../../adr/0113-existenz-von-stellen-in-abdeckungstags-pruefen.md#geschichte). Die beschlossene Fassung
von `SPEC-545` Anm. 12 Nr. 1 c) und Nr. 4 bis 6 behandelt `stelle-nicht-definiert` als Formbefund mit Exit 1.
Der Implementer übernimmt Werkzeug, Selbsttest und Sensor-Beschreibung.

1. **Gliederung:** Ein Zeilenleser adressiert Abschnitt, Anmerkung, Nummer und gegebenenfalls Buchstabe. Eine
   unnummerierte Buchstabenliste hat einen leeren Nummernkontext. Die Beispiele in der folgenden Tabelle halten die
   unterschiedlichen Schreibweisen. Ein Tabellenverweis auf `Anm. n` bindet allein die benannte Anmerkung des
   eigenen Abschnitts. `Anm. n` kann ohne `Nr.` auflösen. Die Form `(m)` ist als numerischer Unterpunkt Freitext.
2. **Vorrang:** §3 hält den ersten zutreffenden Befund pro Tag-Zeile fest. Bei einem gebundenen Tag mit gültiger
   `SPEC`-Kennung meldet der Lauf einmal `stelle-nicht-definiert` für den ersten gescheiterten Bestandteil.
   Ein Bereich mit zwei erkennbaren Grenzen gehört zur Stellenfolge. Abstieg, ein Wechsel des Nummernkontexts
   und eine Lücke zwischen gültigen Grenzen ergeben je einen Befund für den Bereich.
3. **Geltung:** Die Stellenprüfung gilt für `SPEC`-Kennungen. Der Freitext zu Lastenheft und Katalog bleibt in der
   Fallliste. Ein `Nr.` im weiteren Fließtext ist kein Prüfgegenstand, ebenso eine dezimale Aufzählung in einer
   Tabellenzelle, ein Marker im Zitat oder im Codeblock.
4. **Ausgaben:** Der fehlerhafte Tag entfällt aus Fallliste und Matrix. Eine gültige zweite Zeile derselben Kennung
   trägt weiter. `@spec SPEC-441 Nr. 2 c) Zusatz` zählt mit demselben Schlüssel und Freitext wie zuvor. Der Selbsttest
   vergleicht den vollständigen Inhalt beider Ausgaben bei einem Bestand ohne Befund mit dem bisherigen Soll.

#### Bestandsabgleich

Stand `f93c6f9eb`, `git grep -n -E '@spec[[:space:]]+SPEC-[0-9]+' -- '*.kt' '*.java'`, eingegrenzt auf Zeilen mit
`/**` oder `*` vor dem Tag unter `src/`. Der textuelle Abgleich erfasste 2.101 Kandidatenzeilen. Einen strukturierten
Beginn tragen 1.882 davon: 1.768 mit Nummer, 110 mit freiem Buchstaben und vier mit einer Anmerkung allein. Zwei
Nummernstellentags beginnen mit einer Anmerkung. Die Stellenfolgen enthalten 204 Listentrenner und 13 Bereiche.
Der Abgleich prüfte die aufgelösten Kennungen, Anmerkungen, Nummern, Buchstaben und Bereiche gegen die Gliederung;
er fand bei der unten beschriebenen Lesart keine fehlende Stelle. Die tatsächliche Bindung an Klasse und Fall und
Exit des Werkzeugs misst der Implementer mit `make spec-abdeckung`.

| Vorkommen | Ausgang des Abgleichs |
|---|---|
| `SPEC-441 Nr. 2 g)` | Die Zahl steht am Anfang eines Absatzes, der Buchstabe in der folgenden Liste dieser Nummer. |
| `SPEC-041 d), e) und i)` | Freie Buchstaben vor einer Nummer innerhalb derselben Überschrift; alle drei existieren. |
| `SPEC-222 Nr. 5 d)` | `StoredAuditVerifierTest.kt` mit drei Tag-Zeilen. Die Spezifikation verwendet `- (d)` unter der Nummer. |
| `SPEC-454 Nr. 12 b)` | `EngineContractsTest.kt`. Die linksbündige Buchstabenliste folgt auf die Katalogtabelle unter Nummer 12. |
| `SPEC-185 Anm. 2` | Vier Tag-Zeilen. Die Definition in §3 enthält eine eigene Zelle `Anm. 2`; die Anmerkung in §3 löst auf. |
| `SPEC-542 Anm. 10 Nr. 8 a)` | Zwei Tag-Zeilen. Die Definition in §7 führt `Anm. 10`; Nummer und Buchstabe liegen in dieser Anmerkung. |
| `SPEC-256 Nr. 2 bis Nr. 4, Nr. 9 und Nr. 10` | Der Bereich und die zusätzlichen Nummern existieren innerhalb derselben Überschrift. |
| `SPEC-440 Nr. 5 e) bis h)` | Die vier Buchstaben stehen alle unter Nummer 5. |
| `SPEC-123 a) und Manipulationserkennung a) (1)` | `a)` ist eine freie Stelle. Der benannte Teilabschnitt ist Prosa und bleibt eine Review-Frage. |

Die vier Kandidaten aus `SPEC-222` und `SPEC-454` fielen bei der engeren Form aus dem Planvorschlag auf. Sie lösen mit
Klammerbuchstaben und dem Nummernkontext über eine Tabelle hinweg auf. Sowohl die Überschrift als auch die
Tabellenbindung nutzen denselben Abschnitts- und Anmerkungszustand. Die Rückführung wegen separater Leser greift
daher nicht. Der Bestandslauf und die Satzzuteilung folgen in diesem Abschnitt.


#### Selbsttest und Gegenproben

`make spec-abdeckung-selbsttest` auf `62a00933a` endete nach 229 s mit Exit 0. Die 33 gestellten Beispiele stimmen;
alle 74 Mutationen wurden rot. `voll` hält die bisherige vollständige Matrix und Fallliste mit gültigen Stellen.
Seit der Implementierungsbasis `4de439d32` kamen auf `main` bis `615c79822` allein Plan- und Review-Dokumente hinzu.
Der Merge `e2ee0a33` übernimmt sie mit bytegleichen Werkzeugen, Fixtures, Sensoren und Bestands-Eingängen.

| Mutation der Stellenprüfung | Rotes Beispiel |
|---|---|
| `stelle-ohne-nummernpruefung` | `stellen_anmerkungen` |
| `stelle-ohne-buchstabenpruefung` | `stellen_bereiche` |
| `buchstabe-ohne-nummernkontext` | `stellen_bereiche` |
| `folge-nur-erste-stelle` | `stellen_bereiche` |
| `nummer-im-zaun` | `stellen_fehlen` |
| `stelle-aus-nachbarabschnitt` | `stellen_anmerkungen` |
| `kennung-ohne-stelle-meldet-befund` | `disabled` |
| `tote-kennung-meldet-stelle` | `stellen_vorrang` |
| `numerischer-zusatz-bricht-stellenfolge` | `stellen_bereiche` |
| `tabellenbindung-ohnedieselbe-anmerkung` | `stellen_anmerkungen` |
| `nummernbereich-absteigend` | `stellen_bereiche` |
| `buchstabenbereich-absteigend` | `stellen_bereiche` |
| `buchstabenbereich-ohne-nummernkontext` | `stellen_bereiche` |
| `nummernbereich-nur-grenzen` | `stellen_bereiche` |
| `buchstabenbereich-nur-grenzen` | `stellen_bereiche` |
| `stelle-mit-befund-zaehlt` | `stellen_anmerkungen` |


#### Bestandslauf und Stempel

- `make -j2 stempel-check spec-abdeckung` lief auf `6a2e2f9e4` nach 85 s mit Exit 0. Die veröffentlichte Basis
  ist `615c79822`. Die neuen Prüf-Eingänge gegenüber ihr sind Stellenleser und Fixtures. Testquellen, Stempel und
  die gespeicherte Matrix sind bytegleich zur Basis. `make spec-abdeckung` meldet 2.065 Fälle mit Kennung,
  511 Festlegungen ohne Nachweis und 0 Formbefunde.
- `cmp` ergibt für Fallliste und Matrix jeweils Exit 0 gegen den 421-Abschluss. Der alte Leser in `fa162cc6d`
  wurde dort am unveränderten Testbestand verifiziert. Die Fallliste trägt vor und nach der Stellenprüfung
  SHA-256 `fd45c708fb8392448f9fd8e1bd432b31c36cd4d41988843781b79fef6d5592b7`, die Matrix
  SHA-256 `ae5f6d8dfdcef0a0d0cc746cbea8ca528230c391b070ad92910dd8864693c4c1`.
- Die festen Stichproben `test-blf-engine-jdk21` und `test-open-iam-access-jdk21` liefen jeweils mit `PASS`.
  46 weitere Test-Einheiten wurden übernommen. `make stempel-check` meldet gültige Stempel und für die
  drei Integrations- und die zwei DDL-Einheiten keinen Hinweis. Der Diff ändert keinen Stempel.
- Der Pfadabgleich nach `SPEC-542` Anm. 10 Nr. 7 ergibt keinen E2E-Auslöser. Werkzeug, gestellte Fälle und ihre
  Beschreibung liegen außerhalb der Referenzanwendung und des E2E-Rahmens.

Der Bestandsbeleg gilt für den geprüften Stand. Nach einer Zusammenführung mit geändertem Tag-Bestand folgt
vor dem Abschluss der Bestandslauf auf dem zusammengeführten Stand.

#### Nacharbeit der Formgrenzen

Der Selbsttest auf `4b54a9df0` endete nach 297 s mit Exit 0. Die 34 Beispiele stimmen; jede der 82 Mutationen
macht ein Beispiel rot. `stellen_formgrenzen` prüft 25 genaue Zeilenbefunde und 22 akzeptierte Tags mit ihrem
vollen Freitext und der erwarteten Matrixzeile. Die rote Gegenprobe mit dem unveränderten Leser steht in §3.
Die acht Varianten unten belegen die Korrekturen der drei Review-Befunde.

| Mutation der Formgrenze | Rotes Beispiel |
|---|---|
| `zahl-nur-alte-satzzeichen` | `stellen_formgrenzen` |
| `buchstabe-nur-alte-satzzeichen` | `stellen_formgrenzen` |
| `zahl-ignoriert-wortgrenze` | `stellen_formgrenzen` |
| `buchstabe-ignoriert-wortgrenze` | `stellen_formgrenzen` |
| `anmerkung-ohne-komma` | `stellen_formgrenzen` |
| `anmerkung-ohne-und` | `stellen_formgrenzen` |
| `anmerkungsbereich-als-freitext` | `stellen_formgrenzen` |
| `unterpunkt-ohne-null` | `stellen_formgrenzen` |

#### Vollständige Unicode-Wortgrenze

Die Nachschau `0e54e9423` weist die fehlenden Befunde hinter U+203C und U+202F mit einem ausgeführten Aufruf
nach. Der getrennte Fixture-Commit `b2af39316` verankert den erweiterten Sollbaum. Auf `3d17e24cc` prüft
`stellen_formgrenzen` 32 genaue Befunde und 34 vollständige Ausgaben. Die Variante `wortgrenze-ohne-utf8` setzt
allein die Zusammenführung zurück auf `C` und prüft die Unicode-Wortfortsetzung. Die beiden bisherigen Varianten
für enge Satzzeichengrenzen bleiben erhalten. Die Gegenproben mit `Nr. 777.5` und `Nr. 1 und 777.5` tragen weiterhin
die alte Unterscheidung zwischen expliziter und übernommener Nummer.

`make -j2 gates spec-abdeckung` endete auf `3d17e24cc` nach 318 s mit Exit 0. Die veröffentlichte Basis ist
`d6b34d7a`. Beide festen Unit-Stichproben bestanden. Der Selbsttest meldet 34 Beispiele und 83 rote Mutationen.
Der Bestandslauf meldet 2.094 Fälle mit Kennung, 511 Festlegungen ohne Nachweis und 0 Formbefunde. Fallliste und
Matrix sind per `cmp` bytegleich zu den Ausgaben von Slice 347 auf `2cb6c8937`. Die Nacharbeit ändert gegenüber
`d6b34d7a` die Werkzeugauswertung, gestellte Fälle und ihre Dokumentation. Tag-Quellen und Stempel sind bytegleich.
`make stempel-check` meldet gültige Stempel. Die drei Integrations- und zwei DDL-Einheiten haben keinen Hinweis.

### Satztabelle der Stellenprüfung

Die Zellen bezeichnen Beispiele in `tools/repo/spec-abdeckung/beispiele.sh` ohne Präfix `b_`. Als Probe zählt
`make spec-abdeckung-selbsttest` mit den gestellten Eingängen und `make spec-abdeckung` über den Bestand.

| Stelle | Satz oder Teilzusage | Ausgang und Träger |
|---|---|---|
| Nr. 1 a) | Kennungen und Form der ersten Katalogspalte | `voll`, `katalogtabellen`, `nicht_definiert` |
| Nr. 1 a) | Tabellenbeginn nach horizontaler Einrückung | `katalogtabellen` mit Leerzeichen, Tabulator und Mischung |
| Nr. 1 a) | Keine Kennungsdefinition in Zitat und Codezaun | `katalog_im_beispiel`, `codezaun_am_listenmarker` |
| Nr. 1 a) | Codezaun am Zeilenbeginn und hinter Listenmarker | `katalog_im_beispiel`, `codezaun_am_listenmarker`, `zaunmarke_nach_text` |
| Nr. 1 a) | Eigene passende Schließmarke mit möglicher Einrückung | `codezaun_am_listenmarker`, `zaunmarke_nach_text` |
| Nr. 1 a) | Definition über Überschrift im Lastenheft oder über Überschrift/Tabellenzeile der Spezifikation | `voll`, `nicht_definiert`, `katalogtabellen` |
| Nr. 1 b) | Drei Kriterien allein nach der passenden Kennungsform | `kriterium`, `vereinigung` |
| Nr. 1 c) | Freitext vollständig in der Fallliste | `voll`, `stellen_gueltig` |
| Nr. 1 c) | Kennung und Kriterium als Matrixschlüssel | `vereinigung`, `katalogtabellen`, `stellen_vorrang` |
| Nr. 1 c) | Strukturprüfung für gebundene definierte Spec-Tags | `stellen_fehlen`, `stellen_vorrang` |
| Nr. 1 c) | Stelle als Anmerkung, Nummer oder Buchstabe | `stellen_gueltig`, `stellen_anmerkungen` |
| Nr. 1 c) (1) | Anmerkung am Anfang, danach Nummer und Buchstabe | `stellen_gueltig` mit Anmerkung allein und Anmerkung mit Nummer und Buchstabe; `stellen_formgrenzen` mit direktem Anschluss oder Trennwort |
| Nr. 1 c) (1) | Nummer als Beginn ohne Anmerkung und Absatz für ihren Buchstaben | `stellen_gueltig`, `stellen_fehlen` |
| Nr. 1 c) (1) | Freier Buchstabe | `stellen_gueltig` vor der ersten Nummer, `stellen_fehlen` mit fehlender freier Stelle |
| Nr. 1 c) (1) | Positive Dezimalzahlen ohne führende Null, Kleinbuchstaben | `stellen_gueltig` mit hohen Zahlen und Buchstaben, `stellen_fehlen` mit `Nr. 01` im Freitext |
| Nr. 1 c) (1) | Markergrenze gegenüber Unicode-Wortfortsetzung und Unterstrich | `stellen_formgrenzen` mit U+203C, U+202F, U+3002, ASCII- und weiteren Unicode-Buchstaben sowie nachgestellten Ziffern |
| Nr. 1 c) (1) | Komma und `und` trennen Stellen | `stellen_gueltig`, `stellen_bereiche`, `stellen_formgrenzen` nach Anmerkung |
| Nr. 1 c) (1) | `bis` bildet einen Bereich aus zwei erkennbaren Grenzen | `stellen_gueltig`, `stellen_bereiche` mit Prosa nach `bis` und ganzen fehlerhaften Bereichen |
| Nr. 1 c) (1) | Nach der ersten Nummer gibt es Nummern mit oder ohne `Nr.` | `stellen_gueltig`, `stellen_bereiche` |
| Nr. 1 c) (1) | Folgebuchstabe übernimmt die vorherige Nummer | `stellen_bereiche` mit falschem `c)` unter Nummer 1 |
| Nr. 1 c) (1) | Numerischer Unterpunkt bleibt Freitext und kann vor Trennwort stehen | `stellen_gueltig`, `stellen_bereiche` mit später fehlendem `d)`; `stellen_formgrenzen` hält `(0)` und `(01)` nach Nummer, Buchstabe und Anmerkung |
| Nr. 1 c) (1) | Erste nicht strukturierte Fortsetzung beginnt den übrigen Freitext | `stellen_gueltig` mit Fließtext und späterem `Nr.`, `stellen_bereiche` mit `bis Text`; `stellen_formgrenzen` mit Dezimal-, Wort- und Anmerkungsfortsetzungen |
| Nr. 1 c) (2) | Überschrift begrenzt den Abschnitt bis zur folgenden Überschrift | `stellen_fehlen` mit Unterabschnitt und Nachbar-Festlegung |
| Nr. 1 c) (2) | Anmerkungsmarker begrenzt den Teil bis zur nächsten Anmerkung oder Überschrift | `stellen_anmerkungen` mit Nummern im vorigen und folgenden Teil und fremder Anmerkung |
| Nr. 1 c) (2) | Ohne Anmerkung im Tag gilt der Teil vor der ersten Anmerkung | `stellen_anmerkungen` mit fehlender Nummer, die erst nach der ersten Anmerkung steht |
| Nr. 1 c) (2) | Tabellenzelle bindet genau bezeichnete Anmerkung in demselben Abschnitt | `stellen_gueltig` mit nackter Zelle und Code-Span, `stellen_anmerkungen` mit gleichnamiger Anmerkung im fremden Abschnitt, Zusatz und maskiertem Trennzeichen |
| Nr. 1 c) (2) | Tabellenbindung verlangt Angaben im Tag; ohne Bindung bleibt die Kennung ohne Gliederung | `stellen_anmerkungen` mit fehlender Angabe, `stellen_fehlen` mit Kennung aus reiner Tabellenzeile |
| Nr. 1 c) (3) | Nummer beginnt am Zeilenanfang und endet mit Nummer, Anmerkung oder Überschrift | `stellen_gueltig`, `stellen_fehlen`, `stellen_anmerkungen` |
| Nr. 1 c) (3) | Aufzählung mit Buchstabe bleibt bei ihrer Nummer, auch nach Tabelle und linksbündig | `stellen_gueltig` mit `b)` in Klammer nach der Tabelle |
| Nr. 1 c) (3) | Buchstabe vor erster Nummer gehört zur freien Liste | `stellen_gueltig`, `stellen_fehlen` |
| Nr. 1 c) (3) | Gliederungsmarker in Tabellenzeilen, Zitaten und Codezäunen bleiben unberücksichtigt | `stellen_fehlen`, Zaunformen in `codezaun_am_listenmarker` |
| Nr. 1 c) (4) | Jede Stelle muss in Abschnitt, Anmerkung und Nummer existieren | `stellen_fehlen`, `stellen_anmerkungen`, `stellen_bereiche` |
| Nr. 1 c) (4) | Grenze auf gleicher Ebene und nicht vor dem Beginn im Nummernkontext | `stellen_bereiche` mit zwei Ebenen, Wechsel der Nummer, Abstieg bei Zahlen und Buchstaben; `stellen_formgrenzen` zur Ebenenmischung mit Anmerkung |
| Nr. 1 c) (4) | Jede Grenze und jedes Zwischenglied existieren | `stellen_bereiche` mit beiden vorhandenen Grenzen und Zwischenlücken sowie fehlenden Enden |
| Nr. 1 c) (4) | Erkennbare Grenzen bleiben Teil der Stellenfolge | `stellen_bereiche` mit Fortsetzung nach vollständigem Bereich |
| Nr. 1 c) (4) | Abstieg, Kontextwechsel und fehlendes Glied melden den gescheiterten Bereich | `stellen_bereiche` mit gesamter Spanne im Befund |
| Nr. 1 c) (4) | Bestehende Anmerkung genügt ohne nachfolgende Stelle | `stellen_gueltig` mit beiden direkten Anmerkungen und reiner Tabellenbindung |
| Nr. 1 c) (4) | Prosa und Freitext von Lastenheft und Katalog bleiben unbewertet | `stellen_fehlen` mit gültigem Freitext und toter Stelle außerhalb einer Spec-Kennung |
| Nr. 1 c) (4) | Prüfung je Tag vor der Zusammenführung | `stellen_vorrang` mit guter Klasse/fehlerhaftem Fall und umgekehrt |
| Nr. 4 | Exit 0, 1, 2 und Exit 0 auch mit unbelegten Festlegungen | `voll`, `stellen_fehlen`, `ohne_herkunft` |
| Nr. 4 | Erster Formgrund pro Tag-Zeile | `stellen_vorrang`, `ohne_kennung`, `nicht_definiert`, `ohne_ziel` |
| Nr. 4 | Pfad, Zeile, Kennung und erste fehlende Stelle oder ganzer Bereich | `stellen_fehlen`, `stellen_bereiche`, `stellen_anmerkungen`, `stellen_formgrenzen` jeweils mit genauer Befundmenge |
| Nr. 4 | Fehlerhafte Zeile entfällt, gültige gleiche Kennung zählt | `stellen_vorrang` und `stellen_fehlen` mit Fallliste und Matrix-Soll |
| Nr. 4 | Fehlende Herkunft, fehlende/unlesbare Vertragsberichte und fehlende Spec-Datei | `ohne_herkunft`, `ohne_vertragsherkunft`, `ohne_bericht`, `bericht_fremder_kopf`, `bericht_ohne_ergebnis`, `bericht_ohne_eintrag`, `ohne_lastenheft`, `ohne_spezifikation` |
| Nr. 4 | Exit 2 vor Exit 1 | `ohne_herkunft` und `werkzeug_scheitert` ohne Fallliste und Matrix |
| Nr. 4 | Inventarwerkzeuge, zeilenweise Erkennung | Probe mit dem Selftest-Target; `DEFINITIONEN`, `TAGS` und `ZUSAMMEN` lesen über `awk` |
| Nr. 5 | Gestellte Bäume, Soll für Fallliste, Matrix, Befunde, Ausgänge und Art | Selbsttest; `voll` enthält Unit, Contract, Integration und E2E |
| Nr. 5 | Abschnittsgrenze, Nummer, Anmerkung, Folge, Bereich und Rangfolge | `stellen_fehlen`, `stellen_anmerkungen`, `stellen_bereiche`, `stellen_vorrang`, `stellen_formgrenzen` |
| Nr. 5 | Byte-gleiche Ausgabe für gültige Stellen | `voll` mit der bisherigen Soll-Matrix und Fallliste, Bestandslauf im Abschlussbeleg |
| Nr. 5 | Mutationsliste mit mindestens einem roten Beispiel je Mutation | Selbsttest mit Protokoll der mutierten Gegenproben |
| Nr. 5 | Selbsttest ohne Docker, Netz, Gradle, Stempel und Bestandsleseweg | Probe der Target-Bindung; gestellte Dateien werden für jeden Aufruf in einem Wegwerfbaum geschrieben |
| Nr. 6 und Grenze 1 | Zuordnung zum Wortlaut und beabsichtigter Bezug bei wiederholtem Buchstaben bleiben Review | Ausnahme durch die Aufgabengrenze der Existenzprüfung; Bindung in Grenze 1 |
| Nr. 6 und Grenze 1 | Prüfung der Existenz auf den beschriebenen Gliederungsebenen | `stellen_gueltig`, `stellen_fehlen`, `stellen_anmerkungen` |
| Nr. 6 | Unit-Ergebnis je Einheit, auch bei Annahmeabbruch im Rumpf | `herkunft` hält den Eingang je Einheit; der Rumpf liefert keinen Ergebnisdatensatz |
| Nr. 6 und Grenze 1 | Klassen-Tag gilt für jeden Fall seiner Klasse | `voll` und `vereinigung` |
| Nr. 6 | Integration und E2E ohne gewertetes Ergebnis | `voll` mit getaggten Fällen beider Arten |
| Nr. 6 | Matrix ist Commit-Stand, außerhalb des Bestands-Gates | Bindung im Sensorindex, `spec-abdeckung-selbsttest` liest gestellte Bäume |
| Nr. 6 | Matrix und Tags ändern die Hauptquellenabdeckung nicht | Probe des Werkzeug-Diffs und der Target-Bindung: Abdeckung liest weiterhin die Messdaten aus `make test` |
| Nr. 6 | Zeilenleser für Klasse, Fall, Annotation und Klammern | `randformen`, `klasse_mit_annotationen`; Schlüsselwörter und Klammern im Text folgen dem Textleser |
| Nr. 6 und Grenze 5 | Tabellenzeilen und Gliederung zeilenweise, Marker außerhalb von Zitat/Zaun/Tabelle | `katalog_im_beispiel`, `stellen_fehlen` |
| Grenze 5 | Codezaun am Zeilenbeginn oder Listenmarker und passende eigene Schließmarke | `codezaun_am_listenmarker`, `zaunmarke_nach_text` |
| Grenze 5 | Nur erste Tabelle unter der Werkzeugüberschrift liefert Werkzeugfestlegungen | `voll` und Mutation `werkzeug-als-ohne-nachweis` |

### Gelieferte Nachweise

- **Entscheidung:** Die in §7 dokumentierte Annahme von Option B steht in
  [ADR-0113](../../adr/0113-existenz-von-stellen-in-abdeckungstags-pruefen.md). `SPEC-545` Anm. 12 Nr. 1 c)
  und Nr. 4 bis 6 beschreibt die betroffenen Gliederungsebenen, den Befund und die Grenzen.
- **Werkzeug:** `make spec-abdeckung` prüft Anmerkung, Nummer, Buchstabe und Bereiche am strukturierten Beginn
  gebundener `SPEC`-Tags in ihrem Abschnitt. Die erste fehlende Stelle ergibt `stelle-nicht-definiert` mit Pfad
  und Zeile. Der betreffende Tag entfällt aus Fallliste und Matrix. Eine gültige Zuordnung derselben Kennung zählt.
- **Gegenproben:** Die Satztabelle oben bindet die Vertragsstellen an konkrete Beispiele. Nach dem Erstbericht
  belegen die zusätzlichen Fälle Satzzeichen, Folgen nach Anmerkungen und numerische Unterpunkte. Der alte Leser
  verfehlte auf `a0332b039` 18 der 20 erwarteten Befunde. Der Unicode-Fallblock beobachtet 32 Befunde und 34
  unveränderte Freitexte. Auf `3d17e24c` bestanden alle 34 Beispiele. Alle 83 Mutationen wurden erkannt.
- **Bestand und Stempel:** Der unabhängige Lauf auf `c949e3ee1` meldet 2.094 Fälle mit Kennung,
  511 Festlegungen ohne Nachweis und keinen Formbefund. Fallliste und Matrix stimmen bytegleich mit den
  gesicherten Referenzen von Slice 347 und des Implementers überein. Alle drei Integrations- und beide
  DDL-Generatorstempel tragen den passenden Eingang.
- **Rollenbelege:** [Review](../../../reviews/2026-12-15-slice-443-review.md) in `30901b943`,
  [erste Nachschau](../../../reviews/2026-12-15-slice-443-review-nachschau.md) in `0e54e9423`,
  [zweite Nachschau](../../../reviews/2026-12-15-slice-443-review-nachschau-r2.md) in `c949e3ee1` mit
  Formkorrektur `da702b5d` und [Verifikation](../../../reviews/2026-12-15-slice-443-verifikation.md) in
  `b8c536e1f`. F-1 bis F-4 sind geschlossen. Für V-1 nennt der Plankopf zusätzlich die beiden Spec-Stellen
  für den E2E-Pfadabgleich.
- **Gates:** Das Vollgate des Implementers auf `3d17e24c` endete nach 318 s mit Exit 0. Das Vollgate
  auf `02f7a1474` endete nach 317 s mit Exit 0. Beide festen Unit-Stichproben PASS.
  Der Pfadabgleich nach `SPEC-542` Anm. 10 Nr. 7 ergibt keinen E2E-Auslöser. Die Wellen-Closure trägt ihre E2E-Läufe.

### Steering Loop und verbleibende Träger

- **Steering-Loop-Eintrag:** Die mechanische Prüfung hält die Existenz einer strukturierten Stelle. Das Review
  liest den zitierten Wortlaut gegen das beobachtete Testergebnis. Die Selbsttestproben setzen die Ziffer im Zaun
  linksbündig und prüfen die Wortgrenze nach einem vollständigen Marker. Die Unicode-Klassifikation gehört
  zum Tagleser. Der Leser nutzt dieselben Unterpunktgrenzen vor den Trennwörtern in der Folge und nach
  der eröffnenden Anmerkung.
- liegt in: `docs/plan/planning/wave-011-testabdeckung.md §5 Regel 3`
- **Beobachtungs-Register:** Die Formgrenze ist im Register belegt.
  [BEO-ALL/waechter-zusage-gilt-am-rand-nicht](../observations/BEO-ALL/waechter-zusage-gilt-am-rand-nicht/evidence/slice-443.md)
  hält die nachgewiesenen Satzzeichenfälle. Die Beobachtung
  `BEO-ALL/test-belegt-nicht-was-sein-name-sagt` bleibt für den Wortlaut und das tatsächlich beobachtete Verhalten
  beim Review. Die Nachschau trägt die in diesem Slice aufgelösten Formbefunde.
- **Weitere Träger:** Die Matrix-Auswertung der weiteren Teststufen folgt in
  [slice-432](../in-progress/slice-432-ergebnis-der-integrations-und-e2e-faelle-in-die-matrix-aufnehmen.md).
  Die Form und die Verlinkung der Kennungen von Vertragsfällen tragen Slice 450 und Slice 451. Die Stempelbindung
  des Selbsttests trägt Slice 464.
- **Drei Paarungen:** Die Wellen-Closure prüft Anker, Folge-Slices und Register.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt
Spezifikation, eine mögliche ADR und das Werkzeug `make spec-abdeckung` dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-13 durchgegangen. Treffer:
`BEO-ALL/test-belegt-nicht-was-sein-name-sagt` — ein Tag ist dieselbe Behauptung wie ein Name; dieser Slice prüft die
Existenz der Stelle, nicht die Bedeutung, und lässt die Beobachtung offen;
`BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung` — die Prüfung schafft keinen strengen Modus, Exit 1 bleibt wie bei
den anderen Befunden.

Alle berührten Sub-Areas GF.

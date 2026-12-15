# Slice slice-451: `make spec-abdeckung` prüft Fallkennungen im Code gegen die Spezifikation und verlinkt die Matrix

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md) — Werkzeug-Slice ohne eigene Untergrenze, wie
[slice-443](../done/slice-443-make-spec-abdeckung-prueft-dass-die-stelle-eines-tags-in-der-festlegung-existiert.md) und
slice-371 (§4 der Welle); er zählt nicht gegen das WIP-Limit in §5 der Welle, weil er weder
`tools/repo/coverage/untergrenzen.txt` noch `SPEC-539` schreibt.

**Bezug:** [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Nr. 1 und Nr. 5;
`Accepted`, eine Schärfung kommt als Folge-ADR des Architect-Slice) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ·
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität).

**Berührte Spec-Stellen:** `SPEC-545` Anm. 12 Nr. 1 a), Nr. 2 b), Nr. 3 b), Nr. 4, Nr. 5 und Nr. 6 in der Fassung nach
[slice-450](../in-progress/slice-450-kennungen-der-vertragsfaelle-und-form-der-matrix-der-festlegungen-entscheiden.md) (hier nur
gelesen, nicht geändert) · `SPEC-121` Nr. 4 (Exit, unverändert gelesen) · `SPEC-286` (Zeilenlänge der Matrix, gelesen).

**Verantwortlich:** —

**Autor:** Claude (Planner, aus der Frage des Nutzers vom 2026-12-14, ob falsche Kennungen im Testcode vergeben
werden können). **Datum:** 2026-12-14.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Nach der Entscheidung von
[slice-450](../in-progress/slice-450-kennungen-der-vertragsfaelle-und-form-der-matrix-der-festlegungen-entscheiden.md) meldet das
Werkzeug jede Fallkennung im Code, die die Spezifikation nicht führt (oder, nach Frage 5 dort, jede Zeile der
Spezifikation ohne Fall, jede Teilnummer mit Lücke, jede Doppelung ohne Erlaubnis), als Befund mit `pfad:zeile`, und
die Matrix `docs/developer/spec-abdeckung.md` trägt je Kennung den Link, den die Entscheidung festlegt. Heute prüft
niemand, ob `PSEUDO-E2E-009.10` in der Spezifikation steht: Vom Bestand haben 231 von 265 Kennungen im Code keine
Tabellenzeile (Messung in §1 von slice-450), und `make spec-abdeckung` liest die `ruleId` eines Vertragsfalls ohne
Definition (`SPEC-545` Anm. 12 Nr. 2 b)).

**Warum ein eigener Slice und nicht
[slice-443](../done/slice-443-make-spec-abdeckung-prueft-dass-die-stelle-eines-tags-in-der-festlegung-existiert.md)
erweitern:**
slice-443 prüft die *Stelle* (`Nr. k`, `x)`) eines Tags aus dem Quelltext der Fälle; seine Quelle sind KDoc-Tags, sein
Zustandsraum die Gliederung einer `SPEC-<NNN>`, und er trägt bereits drei Liefer-Punkte (Entscheidung, Werkzeug,
Beschreibung). Dieser Slice prüft die *Kennung* eines Vertragsfalls aus dem Bericht oder dem `ContractCase`-Aufruf gegen
die Tabellen der Spezifikation, hat eine eigene Quelle, einen eigenen Zustandsraum und eine eigene Entscheidung
(slice-450). Beide Slices ändern `tools/repo/spec-abdeckung.sh`, `tools/repo/spec-abdeckung/beispiele.sh` und
`SPEC-545` Anm. 12 Nr. 4; eine Zusammenlegung ergäbe sechs Liefer-Punkte und zwei Architect-Entscheidungen in einem
Lauf. Ein eigenes Target (statt Erweiterung von `make spec-abdeckung`) hängt an Frage 7 des Architects: Der Planner
liest `SPEC-545` Anm. 12 so, dass `make spec-abdeckung` außerhalb von `make gates` läuft und nur sein Selbsttest darin
steht; ein Gate „Kennung im Code ist geführt“ brauchte deshalb ein eigenes Target in `make gates` (Lesart B) oder
bliebe Diagnose (Lesart A). Entscheidet der Architect anders, ändert sich der Gegenstand und der Planner schneidet neu.

**Mit der Matrix:** Der Nutzer verlangt Markdown-Links je Kennung in `docs/developer/spec-abdeckung.md`, die `d-check`
prüft (Anlass wie in slice-450, Frage 6). Das Werkzeug erzeugt die Matrix (`AGENTS.md` §3.8 gilt für Stempel, hier gilt:
von Hand wird sie nie geändert, `SPEC-545` Anm. 12 Nr. 3 b)); der Slice ändert allein den Erzeuger und bringt die
Matrix mit einem Lauf von `make spec-abdeckung` auf den neuen Stand. Der Link zeigt nur auf einen Anker, den die
Zieldatei hat (Heading-Slug oder HTML-Anker); `make docs-check-host` bricht sonst mit `anchor-missing`
(Messung in slice-450).

**Reihenfolge im Slice:** Der Implementer beginnt erst, wenn die Entscheidung von slice-450 in dessen §7 steht und die
Spezifikation sie trägt. Die Datei-Tabelle in §3 nennt beide Zweige von Frage 7; der Implementer schreibt den gewählten
Zweig fort und streicht den anderen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Entscheidung über Form, Ort oder Doppelung der Kennungen — das trägt
  [slice-450](../in-progress/slice-450-kennungen-der-vertragsfaelle-und-form-der-matrix-der-festlegungen-entscheiden.md); das Werkzeug
  setzt um, was die Spezifikation festlegt.
- Keine Zeilen in der Spezifikation und keine Umnummerierung im Testcode — die Zeilen der Kataloge schreibt der
  Architect
  (Spezifikation), die Umnummerierung trägt ein Folge-Slice, den der Planner nach slice-450 schneidet; sonst wäre
  dieser Slice ein Test-Slice mit Werkzeug-Gegenstand. Liegt der Bestand nach slice-450 rot, ist das die Rückführung in
  §4, kein Befund des Werkzeugs.
- Kein Urteil, ob ein Fall die Zeile trägt, die seine Kennung nennt — Grenze 1 der ADR ist permanent
  (`SPEC-545` Anm. 12 Nr. 6); das Werkzeug prüft Existenz, Teilnummer und Doppelung.
- Keine Änderung von `.d-check.yml` — sie gehört nur dazu, wenn der Architect Lesart C der Frage 7 wählt (Klasse `ids`
  für Katalog-Kennungen); dann stünde sie hier und nicht in slice-450, mit der Messung der Erwähnungen (3073 in
  291 Dateien im Stand vom 2026-12-14) als Beleg, dass der Bestand grün bleibt.
- Kein strenger Modus und keine Aufnahme von `make spec-abdeckung` in `make gates` — die Entscheidung folgt nach
  [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) der Closure der Nachtag-Slices
  (`BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung`); ein eigenes Target in `make gates` bräuchte einen grünen
  Bestand und kommt nur, wenn Frage 7 es verlangt und slice-450 den Bestand gedeckt hat.
- Keine Änderung der Untergrenzen und kein Ergebnis für Integration und E2E — das trägt
  [slice-432](slice-432-ergebnis-der-integrations-und-e2e-faelle-in-die-matrix-aufnehmen.md); beide Slices ändern
  dasselbe
  Werkzeug, die Reihenfolge regelt §4.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Prüfung: Das Werkzeug meldet je Befund aus §3 (Zustandsraum) die Kennung mit `pfad:zeile` und Grund und endet mit
      dem Exit, den `SPEC-545` Anm. 12 Nr. 4 in der Fassung von slice-450 festlegt. Der Selbsttest
      (`make spec-abdeckung-selbsttest`) trägt je Zelle des Zustandsraums in §3 ein Beispiel mit gestelltem Baum und
      genauer Befundmenge, und jede Mutation der Prüfung aus §3 ist in `MUTATIONEN` und macht mindestens ein Beispiel
      rot. Bei einer Eingabe ohne Befund bleiben Fallliste, Matrix (bis auf die Links) und Exit byte-gleich zum Stand
      davor.
- [ ] Matrix: Jede Kennung der Matrix trägt den Link, den slice-450 Frage 6 festlegt; kein Link zeigt auf einen Anker,
      den die Zieldatei nicht hat (das Werkzeug prüft die Existenz des Ankers vor dem Schreiben).
      `docs/developer/spec-abdeckung.md`
      steht auf dem Stand eines Laufs von `make spec-abdeckung` und `make docs-check-host` meldet 0 Befunde.
- [ ] Beschreibung: `harness/sensors/spec-abdeckung.md` (Grenze, Ausgabe und Ausgänge, Beispiele), die Zeile des
      Targets in `harness/README.md` §Sensors und, bei neuem Target, die Sensor-Beschreibung darunter und die Zeile
      in `AGENTS.md` §4 tragen die neue Prüfung im selben Commit wie das Werkzeug; die Zeilen nennen keine Zahl, die
      kein
      Lauf gegen den Bestand hält.
- [ ] Satztabelle (§7): Jeder Satz der zitierten Stellen — `SPEC-545` Anm. 12 Nr. 1 a), Nr. 2 b), Nr. 3 b), Nr. 4,
      Nr. 5 und Nr. 6 in der Fassung von slice-450 und die Grenzen des Sensors — steht mit seinem Ausgang: Zelle mit
      Fall, Probe mit Träger oder Ausnahme mit Grund.
- [ ] Zustandsraum: §3 nennt je Eingang seine Stände und, wo die Festlegung eine Rangfolge setzt, die Paare; die Fälle
      des Selbsttests folgen aus dieser Matrix, nicht aus Einzelbeispielen.
- [ ] Bestand: Das Werkzeug meldet am Stand nach dem letzten Merge von `main` keinen Befund der neuen Prüfung
      (§4, Rückführung, falls es einen meldet); §7 nennt die Messbefehle und die Zahlen.
- [ ] Kein Stempel entsteht neu: `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen
      Stempel, belegt in §7 ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)); der Diff berührt
      keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7 (keine Datei unter `referenzanwendung/`, nicht der Rahmen nach
      `SPEC-513` Anm. 6 Satz 3, keines der Skripte der E2E-Targets), also fährt die Closure kein E2E-Target.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

Die Liefer-Punkte sind die ersten drei: Prüfung, Matrix, Beschreibung; Satztabelle, Zustandsraum, Bestand und die
Prüfung von Stempel und E2E-Auslösern belegen sie.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `tools/repo/spec-abdeckung.sh` | update | Kennungen der Vertragsfälle gegen die Tabellen der Spezifikation lesen (heute nur Tags, Nr. 1 a)); Teilnummer, Doppelung und Richtung nach der Entscheidung; Link je Kennung und Prüfung des Ankers beim Schreiben der Matrix |
| `tools/repo/spec-abdeckung/beispiele.sh` | update | je Zelle des Zustandsraums ein gestellter Baum (`b_nicht_definiert` und `b_randformen` sind die Nachbarn); Beispiel je Form des Links |
| `tools/repo/spec-abdeckung-selbsttest.sh` | update | Mutationen der Prüfung und des Links in `MUTATIONEN` |
| `docs/developer/spec-abdeckung.md` | update (Erzeugnis) | mit `make spec-abdeckung` neu erzeugt, nie von Hand (Anm. 12 Nr. 3 b)); nur die Links ändern sich bei grünem Bestand |
| `harness/sensors/spec-abdeckung.md` | update | Grenze, Ausgabe und Ausgänge (neue Gründe), Beispiele, Form des Links |
| `harness/README.md` §Sensors | update | Zeile von `make spec-abdeckung` und `make spec-abdeckung-selbsttest`; keine Zahl aus dem Bestand ohne Lauf |
| neues Skript unter `tools/repo/`, Fragment des Targets in `repo.mk`, neue Sensor-Beschreibung unter `harness/sensors/`, `AGENTS.md` §4 | neu, update — nur bei Lesart B der Frage 7 (eigenes Target in `make gates`) | Skript liest `ContractCase`-Kennungen im Quelltext ohne `make test`; das Target hängt sich an `GATE_CHECKS`; Zeile in §Sensors und `AGENTS.md` §4 im selben Commit |
| `.d-check.yml` | update — nur bei Lesart C der Frage 7 | Klasse `ids` für Katalog-Kennungen mit Ziel `spec/specification.md`; Bestand der 3073 Erwähnungen belegt grün |

- **Ansatz:** Das Werkzeug liest wie bisher zeilenweise am Text, mit `awk`, ohne Parser (`SPEC-545` Anm. 12 Nr. 4): die
  Tabellen der Spezifikation für Definitionen, die Berichte `build/reports/contract-test/<modul>/contract-test.json`
  für die `ruleId` (Quelle, wenn die Entscheidung den Bericht wählt; die Schablone `"PQP-SC-%02d".format(number)` ist
  nur
  im Bericht lesbar) oder der `ContractCase`-Aufruf im Quelltext (kein `make test`, dann ist die Schablone eine Grenze).
  Der Link wird nur geschrieben, wenn ein Heading-Slug oder ein `<a id>` des Ziels ihn trägt; die Regel des Slugs
  (Kleinschreibung, Umlaute, `—`, Leerzeichen) folgt `d-check` und wird von `make docs-check-host` am Lauf belegt.
- **Zustandsraum der Prüfung** — die Fälle des Selbsttests folgen aus den Ständen je Eingang; Stände, die von der
  Entscheidung abhängen, sind mit „(E)“ markiert und werden nach slice-450 fixiert; die Messung am Start stellt jede
  Form des Bestands nach, die hier fehlt:

| Eingang | Stände |
|---|---|
| Form der Kennung im Code | `<FAM>-<TYP>-<n>` · `<FAM>-<TYP>-<n>.<m>` (E) · ohne Familie (`ISO-01`) · Schablone `%02d` (E) · Zeichenfolge in Kommentar oder Name statt im Aufruf |
| Definition in der Spezifikation | Tabellenzeile am Zeilenanfang · eingerückte Tabelle (slice-442) · nur im Text · Überschrift der Familie · Spanne (E) · nirgends |
| Teilnummer | Zeile für die Eltern-Kennung (E) · eigene Zeile `.<m>` (E) · Lücke (`.16`) · doppelt · beginnt nicht bei `.1` · `.0` |
| Doppelung im Code | ein Vorkommen · mehrfach in einem Vertrag · mehrfach in mehreren Verträgen mit Erlaubnis (`PERS-CT-01`) (E) · ohne Erlaubnis |
| Richtung | Code → Spezifikation · Spezifikation → Code, Zeile ohne Fall (E) |
| Quelle | Quelltext (`ContractCase`) · Bericht (`ruleId`) · beide, abweichend (E) |
| Matrix: Ziel des Links | Überschrift im Lastenheft · Überschrift der Spezifikation · Abschnitt der Tabelle (E) · HTML-Anker (E) · kein Ziel, Code-Span (E) |
| Matrix: Zeile | `LH-FA` mit Kriterium · `LH-FA` ohne Kriterium · `LH-QA` · Verfeinerung `LH-FA-<NN>.<a>` · `SPEC-<NNN>` · Katalog-Kennung · Zeile in *Ohne Nachweis*, *Festlegungen eines Werkzeugs*, *Befunde* |

- **Paare mit Rangfolge:** Exit 2 geht vor Exit 1 (`SPEC-545` Anm. 12 Nr. 4, unverändert) · `nicht-definiert` eines Tags
  gegen Befund der Kennung desselben Falls (beide gemeldet, wie bisher je Tag; Frage 7 dort legt es fest) · tote Kennung
  gegen Doppelung (nur der erste Grund, wenn die Entscheidung es sagt) · fehlender Bericht gegen Befund der Kennung
  (Exit 2 vor Exit 1) · Link auf Anker gegen fehlenden Anker (Code-Span, nie ein Link auf Nichts).
- **Mutationen der Prüfung** (jede mit mindestens einem roten Beispiel, Zahl und Namen stehen in §7): die Prüfung der
  Eltern-Kennung entfällt · die Teilnummer wird gegen jede Zeile statt gegen die ihrer Eltern-Kennung gelesen · die
  Doppelung ohne Erlaubnis zählt nicht · die Erlaubnis gilt für jede Kennung · die Richtung Spezifikation → Code
  entfällt · die Schablone `%02d` wird als eine Kennung gelesen · ein Link wird ohne Prüfung des Ankers geschrieben ·
  ein Anker wird gegen eine andere Datei geprüft · ein Heading-Slug wird ohne Umlaut-Regel gebildet.
- **Beleg des Anlasses:** Je ein gestelltes Beispiel bildet die Kennung `PSEUDO-E2E-009.10` ab (Teilnummer ohne Zeile
  der
  Spezifikation) und je ein Beispiel `PERS-CT-01` (gewollte Doppelung in mehreren Verträgen) und `ISO-01` (Kennung ohne
  Familie); der Lauf am Bestand ist das Gegenstück (Bestand: Zahlen in §7).
- **Lesart der Stelle:** Welche Randformen der Bestand trägt, zeigt
  `grep -rhoE 'ContractCase\("[^"]*"' blf/testing iam/testing --include=*.kt`; der Lauf misst am Start neu und stellt
  jede Form, die dort vorkommt und im Zustandsraum fehlt, in den Zustandsraum nach.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-450](../in-progress/slice-450-kennungen-der-vertragsfaelle-und-form-der-matrix-der-festlegungen-entscheiden.md)
ist in `done/` und seine Entscheidung steht in dessen §7 — ohne sie wäre jede Lesart des Zustandsraums geraten; und kein
Slice in `in-progress/` ändert `tools/repo/spec-abdeckung.sh`, `tools/repo/spec-abdeckung/` oder `SPEC-545` Anm. 12; das
tun auch [slice-432](slice-432-ergebnis-der-integrations-und-e2e-faelle-in-die-matrix-aufnehmen.md),
[slice-442](../done/slice-442-eingerueckte-tabelle-und-herkunft-des-verbraucher-projekts-in-der-abdeckung-entscheiden.md) und
[slice-443](../done/slice-443-make-spec-abdeckung-prueft-dass-die-stelle-eines-tags-in-der-festlegung-existiert.md).
Geprüft wird am Start mit `git grep -l 'spec-abdeckung' -- docs/plan/planning/in-progress/`.
Wer zuerst startet, schließt zuerst; der zweite zieht seinen Plan nach dem Merge gegen den neuen Stand der Datei nach.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Matrix und Prüfung brauchen zusammen mehr als einen Lauf — das
  Link-Ziel verlangt die Anker-Prüfung nach der Slug-Regel von `d-check` und die Prüfung der Kennungen eine eigene
  Quelle (Bericht und Quelltext zugleich); dann teilt der Planner nach Matrix und Prüfung. Die Zahl der Quellen und
  der Ziel-Formen steht in §7.
- `in-progress` → `open` (blockiert): Das Werkzeug meldet am Bestand mindestens einen Befund der neuen Prüfung, weil
  slice-450 Zeilen nicht gedeckt hat oder weil der Bestand eine Form trägt, die der Zustandsraum nicht kennt. Dann nennt
  §7 die Kennungen mit Datei und Zeile, der Planner schneidet einen Folge-Slice, der die Zeilen oder die Kennungen
  nachzieht, und dieser Slice schließt nach seinem Merge. Eine Matrix mit Befund wird nicht committet (Sensor, Grenze
  4).

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

`make spec-abdeckung-selbsttest` und `make gates` sind auf dem Stand grün, der nach `main` geht, das Werkzeug meldet am
Bestand keinen Befund der neuen Prüfung, `make docs-check-host` meldet 0 Befunde mit der neu erzeugten Matrix, und die
Satztabelle in §7 hat für jeden Satz einen Ausgang. Der Lerneintrag benennt, ob die Regel 3 in §5 der Welle
(„`make spec-abdeckung` prüft allein Form und Existenz der Kennung“) nach der Closure so weiterhin stimmt, und welcher
Sensor die Kennung eines neuen Vertragsfalls künftig vor dem Review fängt.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Slug-Regel des Ankers (Umlaute, `—`, Satzzeichen) liest ein `awk`-Skript anders als `d-check`; ein Link auf einen
  Anker, den es dort nicht gibt, bricht `make docs-check-host`. Gegenmittel: Das Werkzeug schreibt den Link nur, wenn
  die
  Überschrift im Text der Zieldatei steht und die Regel des Selbsttests an Umlaut-Beispielen belegt ist; der Lauf von
  `make docs-check-host` am Stand für `main` ist der Beleg in §7.
- Ein Merge von `main` in den Zweig ändert `tools/repo/spec-abdeckung.sh` durch slice-432, slice-442 oder slice-443; die
  Reihenfolge regelt §4.
- Der Bestand ist rot (231 Kennungen ohne Zeile am 2026-12-14), wenn slice-450 die Zeilen nicht schreibt (Lesart B oder
  C
  der Frage 2 dort setzt weniger Zeilen voraus); dann gilt die Rückführung in §4, nicht ein Fehler des Werkzeugs.
- Die Prüfung der Existenz erweckt den Eindruck, die Kennung trage den Fall. Gegenmittel: Grenze 1 des Sensors und
  `SPEC-545` Anm. 12 Nr. 6 sagen ausdrücklich, dass der Fall nicht geprüft wird; die Satztabelle führt sie als Ausnahme
  mit Grund.
- Eine Matrix mit Links wächst auf über 1200 Zeilen mit je einem Link; die Zeilen mit einem Wort über 120 Zeichen
  nimmt `make docs-check-host` aus (Messung in slice-450), eine Zeile mit Leerzeichen im Linktext nicht. Gegenmittel:
  Der
  Linktext ist die Kennung ohne Leerzeichen; ein Beispiel im Selbsttest stellt die längste Zeile.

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

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt das Werkzeug
`make spec-abdeckung`, seine Matrix und die Sensor-Beschreibung dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-14 durchgegangen. Treffer:
`BEO-ALL/test-belegt-nicht-was-sein-name-sagt` — die Kennung eines Vertragsfalls ist dieselbe Behauptung wie ein Tag;
dieser Slice prüft Existenz, nicht Bedeutung, und lässt die Beobachtung offen;
`BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung` — die Prüfung schafft keinen strengen Modus, Exit 1 bleibt wie bei
den anderen Befunden, und ein eigenes Target in `make gates` kommt erst bei grünem Bestand.

Alle berührten Sub-Areas GF.

# Slice slice-101: Zähler und Kriterium des Entzugs bei Tresorausfall

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** ohne Welle.

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md).

**Berührte Spec-Stellen:** `SPEC-119` Nr. 3 · `SPEC-137` Nr. 11 c) (4) · `SPEC-138` Nr. 5 · `SPEC-210` ·
`SPEC-239` Nr. 2 c) bis e) · `SPEC-382` Nr. 7 · `PSEUDO-E2E-018`, `-019`, `-022`, `POL-E2E-034` · Historie · Sicht
`ARC-043`, `ARC-005` (Sequenz) und die Zeile zur nicht auswertbaren Policy · `docs/user/ziele-und-quellen.md`

**Verantwortlich:** Claude Code (Maschine w2, Zweig `slice-101`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

**Ziel:** Ob ein ausgeführter Entzug bei nicht auswertbarer Policy als Versuch zählt, steht in `SPEC-119` Nr. 3 ohne
Widerspruch zu `SPEC-382` Nr. 7, die Übergänge nach `VERIFIED` führen den Vorbehalt des Tresorausfalls, und die
Spezifikation bestimmt das Ergebnis jedes Auftrags bei nicht verfügbarem Tresor, ohne das Kriterium des Lastenhefts zu
ändern oder zu erweitern. Dazu der Entzug allein bei unverändertem Attribut, der fehlende Tresoreintrag und der
Teilausfall, soweit die Nachschau sie als Lücke führt.

Befunde: Verifikation `slice-035` MEDIUM-1, LOW-3, LOW-4. Ausgang je Befund: Nachtrag in der Closure-Notiz von
`wave-010-durchstich`.

**Ausgang je Befund (Architect, vor dem Review):**

- **MEDIUM-1:** Der Plan hat nichts Falsches behauptet; die Spezifikation war zu schärfen. Lesart: Der ausgeführte
  Entzug ist ein schreibender Aufruf und zählt als Versuch (`SPEC-119` Nr. 3, Versuche a)), der Policy-Fehler selbst
  nicht (`SPEC-382` Nr. 7); Zustand und letzter Versuch wie beim Tresorausfall (`SPEC-239` Nr. 2 c) (2)). Das ist eine
  Festlegung der Technik, fortschreibbar ohne ADR; `SPEC-239` Nr. 2 b) („Beide Schritte gehören zu einem Versuch“)
  trägt sie, [ADR-0044](../../adr/0044-vertrag-des-policy-ports.md) (Proposed) widerspricht nicht. Eine zweite Stelle
  der Zählung (`SPEC-119` Versuche b), `SPEC-210`) war angeglichen zu halten (Review F-1).
- **LOW-3:** Die Übergänge nach `VERIFIED` führen den Vorbehalt wieder (`SPEC-119` Nr. 3); die Sicht (`ARC-043`) folgt.
- **LOW-4:** Das Ergebnis jedes Auftrags bestimmt `SPEC-239` Nr. 2 d): Ohne Wert eines `TOKENIZED`-Attributs ist der
  Tresor wirkungslos, der Auftrag endet wie sonst; mit ihm nie `VERIFIED`. Das Lastenheft bleibt unverändert; ob sein
  Kriterium das je Auftrag sagen soll, steht in §6.
- **A-5 (Nachschau):** `SPEC-239` Nr. 2 e) legt fest: Verweigerte Policy oder nicht rückführbare Form (fehlender
  Tresoreintrag, vernichteter Schlüssel) endet nach den Entzügen dauerhaft mit `MAPPING_VIOLATION`, nie `VERIFIED`;
  nicht auswertbare Policy und vorübergehender Teilausfall wiederholen; eine dauerhaft fehlende Form geht vor.
  Pflichtfall `PSEUDO-E2E-022` mit Gegenprobe. Die Strenge „nie `VERIFIED`“ trägt auch hier die Lesart der Frage in §6.
- **A-1 bis A-3 (Nachschau):** `PSEUDO-E2E-019` (h) bis (k): einschränkendes Feld und Gegenprobe, erster Auftrag ohne
  `lastVerified`, verschwundenes Konto beim Deaktivieren und Entziehen; A-2 trägt (g) und der Vorbehalt in `SPEC-137`
  Nr. 11 c) (4).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Ausnahme in [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) p) (Entzug, der den Klartext
  eines pseudonymisierten Werts braucht) — ob sie bleibt, entscheidet der Operator; der Slice schreibt sie weder fort
  noch zurück.
- Das Zusammentreffen von Tresorausfall und nicht auswertbarer Policy über den Zähler hinaus — die Verifikation führt
  es als nicht geprüft; es wird hier allein, soweit der Zähler es berührt, gelesen. (Die Fälle der Rückführung allein —
  Policy verweigert oder nicht auswertbar, Eintrag fehlt, Teilausfall — gehören zu A-5 und stehen oben.)

## 2. Definition of Done

- [x] `SPEC-119` Nr. 3, Versuche b), `SPEC-210` und `SPEC-382` Nr. 7: Ein ausgeführter Entzug bei nicht auswertbarer
      Policy zählt als Versuch, der Fehler weder als Versuch noch gegen die lesenden Wiederholungen; Pflichtfall
      `PSEUDO-E2E-018` (g) bis (i), (i) als Gegenprobe ohne Entzug.
- [x] Alle Stellen, die `VERIFIED` aus „Istzustand entspricht dem Sollzustand“ erreichen, führen den Vorbehalt des
      Tresorausfalls oder verweisen auf `SPEC-239` Nr. 2 d); Pflichtfall `PSEUDO-E2E-019` (g) für den Weg über
      `RECONCILING`; `SPEC-239` Nr. 2 d) bestimmt das Ergebnis jedes Auftrags bei nicht verfügbarem Tresor, ohne das
      Kriterium [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) zu ändern; Gegenprobe
      `PSEUDO-E2E-019` (f). Ob das Kriterium damit nicht erweitert ist, ist die Frage in §6.
- [x] `SPEC-239` Nr. 2 e) und `PSEUDO-E2E-022` (Entzug allein bei unverändertem Attribut, fehlender Tresoreintrag,
      Teilausfall); `PSEUDO-E2E-019` (h) bis (k).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (`SPEC-119` Nr. 3, `SPEC-138` Nr. 5, `SPEC-137` Nr. 11, `SPEC-210`, `SPEC-382` Nr. 7, `SPEC-239` Nr. 2, `PSEUDO-E2E-018`, `-019`, `-022`, Historie) | update | Punkte 1 bis 3, A-5, A-1 bis A-3 |
| `spec/architecture.md` (`ARC-043`, Sequenz der Provisionierung, Zeile zur nicht auswertbaren Policy) | update | Sicht folgt |
| `docs/user/ziele-und-quellen.md` | update | Ist-Zustand zu Punkt 1 |

## 4. Trigger

**Start** (`next` → `in-progress`): kein Hindernis.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Lesart zu Punkt 1 verlangt eine neue Zusage — der Punkt geht an den Operator.
- `in-progress` → `open` (blockiert): kein Grund bekannt; das Lastenheft ändert der Slice nicht.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

- Die Neufassung widerspricht `SPEC-382` Nr. 7 an anderer Stelle — **Ausgang:** eingetreten und behoben: `SPEC-119`
  Versuche b) und `SPEC-210` zählten jeden Fehler vor dem ersten schreibenden Aufruf gegen den Lesezähler (Review F-1);
  beide nennen jetzt den Policy-Fehler als Ausnahme. Die übrigen Stellen (`SPEC-004` h), `SPEC-124`, `POL-E2E-009`,
  `-033`) betreffen Aufträge ohne Entzug.
- **Weiter offen: Lesart-Frage [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) an den
  Operator.** Das Kriterium „Negative (Entzug ohne Zusatzwissen)“ in
  [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) nennt den Erfolg des ersten Auftrags nicht, und
  „nie `VERIFIED`“ bei einem Auftrag mit `TOKENIZED`-Attribut, dessen Entzüge ausgeführt sind, ist die Lesart, dass der
  Vergleich des Attributs Teil des Auftrags ist (p), „nie als erfolgreich“; Nachschau A-4). **Trigger:** die Antwort des
  Operators, die Lesart zu bestätigen oder das Kriterium zu schärfen; sie steht dann in der Closure-Notiz bzw. als
  Änderung des Lastenhefts mit Version-Bump. Kein neuer Slice. Bis dahin trägt die Spezifikation das Ergebnis
  (`SPEC-239` Nr. 2 d) und e)).
- Der letzte zulässige Versuch bei nicht auswertbarer Policy nach einem ausgeführten Entzug (`QUARANTINED`) folgt aus
  dem Verweis auf `SPEC-239` Nr. 2 c) (2) und hat keinen eigenen Pflichtfall — **Ausgang:** akzeptiertes Negativ, mit
  dem Grund: dieselbe Regel über den Verweis. Auch für den Tresor hat der Zweig „durch Lesen verifiziert, letzter
  Versuch, `RETRIES_EXHAUSTED`“ keinen Fall; `PSEUDO-E2E-018` (e) endet am letzten Versuch mit `VERIFICATION_MISMATCH`.
- Kein Audit-Ereignis ist berührt (weder neu noch geändert); der Fall „Anhängen scheitert“ entfällt. Keine neue
  Bedrohung: kein `THR`, `SEC` und keine ADR vergeben.

## 7. Closure-Notiz

**Vorbehalt:** Bau, Review, Verifikation und diese Closure liefen als Subagenten derselben Maschine (w2) in getrennten
Kontexten; kein unabhängiger Mensch hat gebaut, gelesen oder geprüft. **Review und Verifikation = gleiche Maschine,
anderer Kontext** ([Review](../../../reviews/2026-12-03-slice-101.md),
[Verifikation](../../../reviews/2026-12-03-slice-101-verifikation.md)); ein blinder Fleck des gemeinsamen Modells kann
allen Läufen entgehen. **Die Nacharbeit nach der Verifikation hat keine Nachverifikation:** die Befunde V-1 bis V-8 und
V-10 sind in den sieben Commits `2e4ff6b4` bis `3015de32` und im Plan eingearbeitet, und niemand hat diese Fassung
nachgelesen — weder ein anderer Kontext noch ein Mensch. Die Haken der DoD zu `SPEC-239` Nr. 2 e) und zur Ausnahme für
`successfactors` tragen den Stand der Verifikation, nicht den der Nacharbeit. Auch die Änderungen dieser Closure (Plan
§2, §7, Register) hat kein Review nachgelesen.

- **Ergebnis:** Der Zähler des Entzugs bei nicht auswertbarer Policy (`SPEC-119` Nr. 3, Versuche b), `SPEC-210`,
  `SPEC-382` Nr. 7, `PSEUDO-E2E-018` (g) bis (i)), der Vorbehalt der Übergänge nach `VERIFIED` und das Ergebnis jedes
  Auftrags bei nicht verfügbarem Tresor sowie bei verweigerter oder nicht rückführbarer Form (`SPEC-239` Nr. 2 d) und
  e), `PSEUDO-E2E-019` (g) bis (k), `PSEUDO-E2E-022`) stehen in der Spezifikation; die Sicht (`ARC-043`, Sequenz unter
  `ARC-005`) und `docs/user/ziele-und-quellen.md` folgen. Review: 0 HIGH, 3 MEDIUM, 5 LOW, 2 INFO; Verifikation:
  0 HIGH, 1 MEDIUM, 6 LOW, 3 INFO; Nachschau Teil A: A-1 bis A-3 und A-5 sind hier getragen. Kein Produktcode, das
  Lastenheft ist unberührt; Durchstiche entfallen
  ([ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)). `make gates` fuhr die
  Closure im eigenen Arbeitsbaum: Exit 0, ohne Pipe gelesen.
- **Was hat funktioniert:** Die Lesart zu MEDIUM-1 (der ausgeführte Entzug zählt als Versuch, der Policy-Fehler nicht)
  trug bis zum Ende; weder Review noch Verifikation stellten sie in Frage, `SPEC-239` Nr. 2 b) und
  [ADR-0044](../../adr/0044-vertrag-des-policy-ports.md) (Proposed) widersprachen nicht. Die Verifikation las die
  Nacharbeit gegen den Text und fand V-1, was Review und Nachschau, die vor ihr lasen, nicht sehen konnten.
- **Was ging anders als geplant:**
  - F-1 (Review): Die Neufassung widersprach zwei Gegenstellen (`SPEC-119` Versuche b), `SPEC-210`), obwohl §6 sie als
    entfallen führte; beide nennen den Policy-Fehler jetzt als Ausnahme. Der Plan hatte „ohne Widerspruch“ zugesagt und
    die Stellen nicht gesucht; erst `grep` nach dem Wortlaut („Fehler vor dem ersten schreibenden Aufruf“) fand sie.
  - F-8 (Review): Die DoD-Zeilen 1 bis 3 standen vor Review und Verifikation abgehakt, Beleg war der Diff.
    Fehlerklasse: **DoD vor Review abgehakt.** Die Haken sind zurückgenommen und stehen erst jetzt, mit Report und Lauf
    als Beleg.
  - V-1 (Verifikation): Die Nacharbeit nach Review und Nachschau führte selbst einen Widerspruch ein: `SPEC-239` Nr. 2
    e) (1) nannte `DETERMINISTIC` als nicht rückführbare nötige Form, d) macht allein `TOKENIZED` nötig. Behoben
    (nötig ist allein die Auflösung eines genannten `TOKENIZED`-Attributs; Beleg `SPEC-237` Nr. 5), V-2 bis V-7 in
    derselben Nacharbeit. **Diese Fassung ist die ungeprüfte** (Vorbehalt oben).
  - A-5 (Nachschau): Der Befund stand ohne Träger („neuer Slice, w1 vergibt“). Er ist `slice-101` zugeteilt und trägt
    `SPEC-239` Nr. 2 e) und `PSEUDO-E2E-022`.
- **Ausgang je Befund:** F-1 bis F-10, V-1 bis V-8, V-10 und A-1 bis A-3, A-5: am Text auf `main` eingearbeitet. V-9:
  die Lesart-Frage trägt der Operator (unten). A-4: **weiter offen**, siehe unten. A-6 bis A-10 der Nachschau gehören
  nicht zu diesem Slice (A-6 ist von der Verifikation „nicht neu geprüft“).
- **Lesart-Frage an den Operator (A-4, §6):** **weiter offen.** Ob das Kriterium „Negative (Entzug ohne Zusatzwissen)“
  in [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) das Ergebnis „nie `VERIFIED`“ bei einem
  Auftrag mit `TOKENIZED`-Attribut und ausgeführten Entzügen trägt, oder ob es geschärft werden soll, entscheidet der
  Operator. **Trigger:** die Antwort des Operators; sie steht dann in dieser Notiz oder als Änderung des Lastenhefts mit
  Version-Bump. Es gibt dafür keinen Slice und keine ADR; bis dahin trägt die Spezifikation (`SPEC-239` Nr. 2 d) und
  e)). Das ist ein Träger ohne Kennung, ausdrücklich so vom Operator vorgegeben und nicht nach der Regel von
  `implement-slice` Schritt 24.
- **Steering-Loop-Eintrag:** **Geschärfte Regel (gezählt, nicht verkörpert):** Ein Haken der DoD entsteht erst, wenn
  Review und Verifikation den Stand lasen und ihr Report ihn trägt (F-8); eine Nacharbeit, die ein Befund auslöst, liest
  die Stelle, die sie ändert, gegen jede Stelle, die denselben Gegenstand nennt, bevor sie als eingearbeitet gilt (V-1).
  Es wurde nichts verkörpert, deshalb steht kein Feld `liegt in`. **Benannte Spec-Lücke:** die Lesart-Frage zu
  [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) (oben); sonst keine.
- **Beobachtungs-Register (`../observations/`):** Je eine Datei `evidence/slice-101.md`, kein Zähler gesetzt:
  - `BEO-ALL/korrektur-erzeugt-neue-luecke` (F-1, V-1, V-7)
  - `BEO-ALL/kopf-des-plans-hinter-diff-und-dod` (V-5)
  - `BEO-ALL/tragende-stelle-ohne-fall` (F-2, A-1 bis A-3, V-4)
  - `BEO-ALL/behauptung-ohne-bedingung-der-tragenden-stelle` (F-1, V-2; die Stellen stehen in der Spezifikation, nicht
    auf einer Anwenderseite)
  - `BEO-ALL/uebergebener-befund-ohne-traeger` (F-3, A-5)
  - `BEO-ALL/dod-vor-review-abgehakt` (F-8; **neu**, keine vorhandene Klasse trifft: `dod-sagt-ungebautes-zu` meint
    eine Zusage gegen eine „benannt statt gebaut“-Liste, nicht den Zeitpunkt des Hakens)
  Nicht angefallen: `dod-sagt-ungebautes-zu` (die Verifikation fand keine Zeile, die zusagt, was §1 ausschließt).
  Nicht gezählt: F-4 und F-5 (zwei Fälle der Klasse „Übergang nach `VERIFIED` ohne Vorbehalt“, keine Klasse führt sie;
  sie stehen mit V-2 und V-7 in `korrektur-erzeugt-neue-luecke`), F-6, F-7, F-9, F-10, V-3, V-6, V-8 bis V-10.
  **Keine Klasse erreicht mit diesem Slice neu 3×:** die fünf vorhandenen sind verkörpert, die neue steht bei 1×.
- **Die drei Paarungen:** (a) Anker: kein Feld `liegt in`, nichts verkörpert, leer erfüllt; (b) Folge-Slice: keiner;
  `slice-103` wartet auf die Closure von `slice-101` und `slice-102` (Roadmap) und ist damit nicht Folge, sondern
  Nachfolger, `slice-102` liegt noch in `in-progress/`; (c) Register: die sechs Verzeichnisse oben, jedes mit seiner
  Datei `evidence/slice-101.md`.
- **Folge-Slices:** keine. **Carveouts:** keiner; kein Gate ist rot. **Validation:** nicht nötig, interne Spezifikation
  ohne End-Nutzer-Wert.
- **Risiken aus §6:**
  1. Die Neufassung widerspricht `SPEC-382` Nr. 7 an anderer Stelle: **eingetreten**, im Slice behoben (F-1; später
     V-1 durch die Nacharbeit, ebenfalls behoben).
  2. Lesart-Frage [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung): **weiter offen**, Träger der
     Operator, Trigger seine Antwort (oben).
  3. Letzter zulässiger Versuch nach ausgeführtem Entzug ohne eigenen Pflichtfall: **akzeptiert** mit der Begründung
     aus §6 (dieselbe Regel über den Verweis auf `SPEC-239` Nr. 2 c) (2)); kein Träger nötig.
  4. Kein Audit-Ereignis, keine neue Bedrohung: **entfallen**; das Review las `SPEC-123` und fand kein berührtes
     Ereignis.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/zusage-ohne-prueffall` und
`BEO-ALL/korrektur-erzeugt-neue-luecke` — beide treffen den Gegenstand; Zähler bleiben, der Slice setzt keinen.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

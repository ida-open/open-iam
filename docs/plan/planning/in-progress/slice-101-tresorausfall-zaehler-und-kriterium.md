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

- [ ] `SPEC-119` Nr. 3, Versuche b), `SPEC-210` und `SPEC-382` Nr. 7: Ein ausgeführter Entzug bei nicht auswertbarer
      Policy zählt als Versuch, der Fehler weder als Versuch noch gegen die lesenden Wiederholungen; Pflichtfall
      `PSEUDO-E2E-018` (g) bis (i), (i) als Gegenprobe ohne Entzug.
- [ ] Alle Stellen, die `VERIFIED` aus „Istzustand entspricht dem Sollzustand“ erreichen, führen den Vorbehalt des
      Tresorausfalls oder verweisen auf `SPEC-239` Nr. 2 d); Pflichtfall `PSEUDO-E2E-019` (g) für den Weg über
      `RECONCILING`; `SPEC-239` Nr. 2 d) bestimmt das Ergebnis jedes Auftrags bei nicht verfügbarem Tresor, ohne das
      Kriterium [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) zu ändern; Gegenprobe
      `PSEUDO-E2E-019` (f). Ob das Kriterium damit nicht erweitert ist, ist die Frage in §6.
- [ ] `SPEC-239` Nr. 2 e) und `PSEUDO-E2E-022` (Entzug allein bei unverändertem Attribut, fehlender Tresoreintrag,
      Teilausfall); `PSEUDO-E2E-019` (h) bis (k).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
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

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/zusage-ohne-prueffall` und
`BEO-ALL/korrektur-erzeugt-neue-luecke` — beide treffen den Gegenstand; Zähler bleiben, der Slice setzt keinen.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

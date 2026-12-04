# Slice slice-175: Sammelereignis und Zähler der Abweisungen in der Spezifikation

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** ohne Welle.

**Bezug:** [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit).

**Berührte Spec-Stellen:** `SPEC-300` (Nr. 2 e)) · `SPEC-123` (Nr. 6 und abschließende Ereignisliste) · `SPEC-301`
(Nr. 4) · `SPEC-222` · `SPEC-352` · `ISO-09` (Vertragsfall) · Bedrohungsregister (`THR-091`, `THR-092`) · `SEC-112` bis
`SEC-114` · `E2E-056`

**Träger der Lastenheft-Änderung:**
[slice-129](../done/slice-129-lastenheft-aenderungen-zu-ausstellern-und-zur-kette-der-installation.md) Punkt (b),
Lastenheft 0.99.0.

**Verantwortlich:** Claude Code (Maschine w1, Zweig `slice-175`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

**Ziel:** Die Spezifikation sagt, was das Lastenheft 0.99.0 zusagt: je Aussteller und Zeitfenster bis zur festgelegten
Zahl einzelne Ereignisse der Abweisung, darüber ein Sammelereignis mit Anzahl und Zeitbereich, dazu ein Zähler als
Metrik; dieselbe Regel für abgewiesene Aktionen der Mandantenverwaltung ohne vorhandenen Mandanten. Heute führt sie je
Abweisung ein Ereignis und widerspricht dem Lastenheft oberhalb der Zahl; bis zum Nachzug sticht das Lastenheft.
Herkunft: Review und Verifikation von `slice-129` (MEDIUM-1, V-1, V-2); die Bedrohungen stehen in `slice-028` §3.

**Vorgaben aus den Antworten des Operators** (`LF-129-1` bis `LF-129-5`, 2026-12-04; kein Eingriff in das
Lastenheft, die Spezifikation präzisiert es, erweitert es nicht):

- **Ein gemeinsamer Zähler je Aussteller** (`LF-129-1`): N gilt insgesamt für die Abweisungen am Aussteller und die
  abgewiesenen Aktionen der Mandantenverwaltung desselben Ausstellers, nicht je Weg.
- **Zeitpunkt und Ausfall des Sammelereignisses** (`LF-129-2`) entscheidet die Spezifikation.
- **Zugehörigkeit zu den Ereignissen der Installation** (`LF-129-5`): ob das Sammelereignis dazugehört, legt die
  Spezifikation im Rahmen von [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit)
  f) fest; die Frage der Ausnahmeliste geht in dieselbe Entscheidung.
- **Der Verweis in
  [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a)**
  („[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f)“)
  gilt mit der Obergrenze von f) (`LF-129-3`); kein neuer Satz.
- **Pflichtfall mit mehr als N und der Zähler** (`LF-129-4`) sind Fälle der Spezifikation, kein Akzeptanzfall und keine
  Messmethode im Lastenheft.

**Liefer-Punkte (drei):**

1. **Festlegung in der Spezifikation.** Der gemeinsame Zähler je Aussteller, Zeitpunkt und Ausfall des
   Sammelereignisses, seine Zugehörigkeit zu den Ereignissen der Installation (siehe Vorgaben). Die Werte
   (N = 100, Fenster 1 Stunde, beide Konfigurationswerte, Entscheidung des Operators vom 2026-12-04),
   das Sammelereignis (Anzahl, erster und letzter Zeitpunkt), der Zähler und die
   Erfassung ohne Aufrufer unter der Hintergrundarbeit des Kerns (Review INFO-3). Folgestellen, die je Abweisung ein
   Ereignis sagen: `ISO-09` (Vertragsfall), `SPEC-300` Nr. 2 e), `SPEC-123` Nr. 6 samt der abschließenden Liste der
   Ereignisarten (das Sammelereignis ist keine der genannten Arten), `SPEC-301` Nr. 4, `SPEC-222` und `SPEC-352`
   (`ISSUER_TENANT_REJECTED` als Ereignis der Kette).
2. **Register und Pflichtfälle.** Ein Pflichtfall mit mehr als N Abweisungen und ein Fall des Zählers (je Aussteller,
   beide Wege gemeinsam); Bedrohungsregister `THR-091` und `THR-092`, Sicherheitsfälle `SEC-112` bis `SEC-114`,
   Szenario `E2E-056`; die Nummern gegen den Bestand prüfen, bevor sie vergeben werden (`slice-129` §3, Nummern).
3. **ADR und Dokumentation.** Eine ADR zur Obergrenze mit Re-Evaluierungs-Trigger (Nummer: die nächste freie beim
   Start; die Summe über die Aufbewahrungsfrist bleibt unbegrenzt, der Operator hat keine Summen-Obergrenze gewählt);
   `docs/user/komposition.md` (Zeilen 447 bis 449 und 531: „steht im Audit der Installation“) und
   `docs/user/mandanten-verwalten.md` (Zeilen 21 und 22) sagen dasselbe wie die Spezifikation.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Eine Änderung des Lastenhefts — der Operator hat `LF-129-1` bis `LF-129-5` ohne Änderung des Wortlauts beantwortet;
  ein Slice der Lastenheft-Änderung folgt nicht.
- `SPEC-203` Nr. 1 und der Pflichtfall der Fehlerrate (Option 2 mit 1 % zu
  [LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance)) — Träger ist
  [slice-097](../open/slice-097-obergrenze-der-fehlerrate-der-lastmessung.md); eine Spezifikation,
  zwei Läufe an derselben
  Nr. 1 wären die Doppelfassung, die `slice-097` §6 ausschließt.
- Code des Zählers und des Sammelereignisses — der Slice ändert Text; Code folgt mit der Welle, die
  `IssuerRejectionPort`
  und die Mandantenverwaltung baut.

## 2. Definition of Done

- [ ] Die Spezifikation führt Sammelereignis, Zähler und die zwei Werte; keine der Folgestellen aus §1 Punkt 1 sagt
      noch „je Abweisung ein Ereignis“ ohne die Obergrenze, und die Liste der Ereignisarten in `SPEC-123` ist mit dem
      Sammelereignis weiter abschließend.
- [ ] Der Zähler gilt je Aussteller gemeinsam für beide Wege; Zeitpunkt und Ausfall des Sammelereignisses und seine
      Zugehörigkeit zu den Ereignissen der Installation sind in der Spezifikation entschieden, ohne das Lastenheft zu
      erweitern; ein Pflichtfall mit mehr als N und der Zähler sind Fälle der Spezifikation.
- [ ] Register und Pflichtfälle (`THR-091`, `THR-092`, `SEC-112` bis `SEC-114`, `E2E-056`) stehen mit je einem
      auflösenden Verweis auf ihre Anforderung; die Nummern sind gegen den Bestand geprüft.
- [ ] Die ADR zur Obergrenze steht im ADR-Index, mit Re-Evaluierungs-Trigger; die zwei Dokumente unter `docs/user/`
      sagen dasselbe wie die Spezifikation.
- [ ] `make docs-check` und `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel
      nach Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine angefallen“ notiert; kein Zähler wird
      gesetzt.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — von der nächsten Welle-Closure.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (`SPEC-300` Nr. 2 e), `ISO-09`) | update | Abweisung am Aussteller: einzeln bis N, darüber Sammelereignis |
| `spec/specification.md` (`SPEC-123` Nr. 6, Ereignisliste) | update | Sammelereignis als Art; Liste bleibt abschließend |
| `spec/specification.md` (`SPEC-301` Nr. 4) | update | abgewiesene Aktion der Mandantenverwaltung: dieselbe Regel |
| `spec/specification.md` (`SPEC-222`, `SPEC-352`) | update | Ereignisse der Kette der Installation |
| `spec/specification.md` (Werte, Zähler, Hintergrundarbeit) | update | N, Fenster, Metrik, Erfassung ohne Aufrufer |
| `spec/specification.md` (Register, `SEC-*`, `E2E-056`) | update | `THR-091`, `THR-092`, `SEC-112` bis `SEC-114`; Fall mit mehr als N und Zähler |
| `docs/plan/adr/` (neue ADR, Index) | neu | Obergrenze: gewählter Weg, Verlust, Trigger |
| `docs/user/komposition.md`, `docs/user/mandanten-verwalten.md` | update | Zusage der Doku gleich der Spezifikation |

## 4. Trigger

**Start** (`next` → `in-progress`): `slice-129` liegt in `done/`; das Lastenheft 0.100.0 liegt auf dem Hauptzweig.
`LF-129-1` bis `LF-129-5` sind beantwortet; der Lauf liest die Vorgaben in §1 vor dem Schreiben.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die ADR oder die Pflichtfälle tragen mehr als ein Lauf; Punkt 2 oder 3 geht als
  eigener Slice ab.
- `in-progress` → `open` (blockiert): Der Operator ändert nachträglich den Wortlaut des Lastenhefts; der Slice wartet
  auf den Bump.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make docs-check` und `make gates` sind grün, und die Closure-Notiz nennt den
Lerneintrag.

## 6. Risiken und offene Punkte

- Der Operator ändert nach dem Schreiben der Spezifikation den Wortlaut des Lastenhefts doch noch —
  **Ausgang:** bei Closure.
- Nummern von `THR-*`, `SEC-*` und der ADR werden zwischen Plan und Start von einem anderen Slice vergeben —
  **Ausgang:** bei Closure; der Lauf prüft sie vor dem Vergeben gegen den Bestand.

## 7. Closure-Notiz

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/spec-aussage-ueberlebt-die-lastenheft-entscheidung` und
`BEO-ALL/abschliessende-liste-unvollstaendig` — beide treffen den Gegenstand; Zähler bleiben, der Slice setzt keinen.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

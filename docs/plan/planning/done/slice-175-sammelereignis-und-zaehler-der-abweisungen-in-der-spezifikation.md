# Slice slice-175: Sammelereignis und Zähler der Abweisungen in der Spezifikation

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** ohne Welle.

**Bezug:** [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit).

**Berührte Spec-Stellen:** `SPEC-300` (Nr. 2 e)) · `SPEC-123` (Nr. 6 und abschließende Ereignisliste) · `SPEC-301`
(Nr. 4) · `SPEC-222` · `SPEC-352` · `SPEC-486` · `SPEC-446` · `SPEC-386` (Nr. 6) · `SPEC-533` bis `SPEC-536` ·
`SPEC-053` · `SPEC-480` (Nr. 5, gelesen) · Fehlercode-Tabelle (`INSTALLATION_CONFIGURATION_INVALID`) · `ISO-09`
(Vertragsfall) · `SEC-80` · Bedrohungsregister (`THR-091`, `THR-092`) · `SEC-112` bis `SEC-114` · `E2E-056` ·
`ARC-008` · `ARC-101`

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

- [x] Die Spezifikation führt Sammelereignis, Zähler und die zwei Werte; keine der Folgestellen aus §1 Punkt 1 sagt
      noch „je Abweisung ein Ereignis“ ohne die Obergrenze, und die Liste der Ereignisarten in `SPEC-123` ist mit dem
      Sammelereignis weiter abschließend.
- [x] Der Zähler gilt je Aussteller gemeinsam für beide Wege; Zeitpunkt und Ausfall des Sammelereignisses und seine
      Zugehörigkeit zu den Ereignissen der Installation sind in der Spezifikation entschieden, ohne das Lastenheft zu
      erweitern; ein Pflichtfall mit mehr als N und der Zähler sind Fälle der Spezifikation.
- [x] Register und Pflichtfälle (`THR-091`, `THR-092`, `SEC-112` bis `SEC-114`, `E2E-056`) stehen mit je einem
      auflösenden Verweis auf ihre Anforderung; die Nummern sind gegen den Bestand geprüft.
- [x] Die ADR zur Obergrenze steht im ADR-Index, mit Re-Evaluierungs-Trigger; die zwei Dokumente unter `docs/user/`
      sagen dasselbe wie die Spezifikation.
- [x] `make docs-check` und `make gates` grün. (`make docs-check-host` 0 Befunde; `make gates` Exit 0 vor dem Move.)
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel
      nach Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine angefallen“ notiert; kein Zähler wird
      gesetzt.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — von der nächsten Welle-Closure.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung | Stand |
|---|---|---|---|
| `spec/specification.md` (`SPEC-300` Nr. 2 e), `ISO-09`, `SEC-80`) | update | Abweisung am Aussteller: einzeln bis N, darüber Sammelereignis | gebaut |
| `spec/specification.md` (`SPEC-123` Aktion, Feld, `objectRef`; `SPEC-222` Nr. 1 b)) | update | Sammelereignis als Art; die Liste bleibt abschließend | gebaut |
| `spec/specification.md` (`SPEC-301` Nr. 4) | update | abgewiesene Aktion der Mandantenverwaltung: dieselbe Regel, ein Zähler | gebaut |
| `spec/specification.md` (`SPEC-352` Nr. 7, Nr. 6) | update | Obergrenze, Zähler, Zeitpunkt und Ausfall, Zugehörigkeit zur Kette der Installation | gebaut |
| `spec/specification.md` (`SPEC-533` bis `SPEC-536`, `SPEC-486`, `SPEC-446`, `SPEC-386` Nr. 6, Fehlercode) | update | N, Fenster, Metrik, Abstand der Hintergrundarbeit, Zählerdatensatz, Sperrreihenfolge | gebaut |
| `spec/specification.md` (`THR-091`, `THR-092`, `SEC-112` bis `SEC-114`, `E2E-056`, `SPEC-053`, Rückverfolgbarkeit, Historie) | update | Register, Fälle, Abdeckung | gebaut |
| `spec/architecture.md` (`ARC-008`, `ARC-101`) | update | Sicht der Hintergrundarbeit führt die Art und den Bereich `INSTALLATION` der Technik (Review F-2) | gebaut |
| `docs/plan/adr/0093-…` und `docs/plan/adr/README.md` | neu | Obergrenze: gewählter Weg, Verlust, Hinnahmen, Trigger | gebaut |
| `docs/user/komposition.md`, `docs/user/mandanten-verwalten.md` | update | Zusage der Doku gleich der Spezifikation | gebaut |
| `BackgroundWork.ISSUER_REJECTION_SUMMARY`, Signaturstand, Szenarien in `blf-api` und `blf-testing` | — | Code, nicht dieser Slice | benannt statt gebaut, Träger [`slice-179`](../in-progress/slice-179-hintergrundarbeit-der-sammelereignisse-der-abweisungen-in-blf-api-und-testkit.md) (`wave-002-ports`) |
| Zählerdatensatz, Sammelereignis, Hintergrundarbeit, Metrik in `blf-security`; Erfassung in der Mandantenverwaltung; `SEC-112` bis `SEC-114`, `E2E-056` | — | Code, nicht dieser Slice | benannt statt gebaut, Träger die Zeilen von `wave-004-kern` und `wave-005-iam` in der Roadmap (je mit Trigger, „liest vor dem Bauen“) |

**Lesarten der Spezifikation** (im Text als „Lesart der Spezifikation“ gekennzeichnet; das Lastenheft sagt es nicht):
Zuschnitt des Fensters (fest, ab der ersten Abweisung, kein Raster) · `count` zählt allein die Abweisungen oberhalb der
Zahl · Zeitpunkt des Sammelereignisses nach dem Ende des Fensters, durch Hintergrundarbeit oder die nächste Abweisung ·
Ausfall: `PERSISTENCE_UNAVAILABLE` auch oberhalb der Zahl, ein nicht festschreibbares Sammelereignis wird wiederholt ·
Zugehörigkeit zur Kette der Installation über die Ausnahmeliste in
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) und das Glossar · `outcome`
`REJECTED` und kein `reasonCode` beim Sammelereignis · Metrik je Aussteller und Weg, nach dem Commit, ohne
Fortschreibung über Prozesse · Untergrenzen der zwei Werte (Zahl mindestens 1, Fenster mehr als 0) · fester Abstand
der Hintergrundarbeit (60 s). Die Gruppe der Hintergrundarbeit (`SPEC-486` Nr. 1) und die Zählung des Verwaltungswegs
nur für einen Aussteller, der den Mandanten nennt oder für alle gilt (`SPEC-352` Nr. 7 a)), folgen aus bestehenden
Festlegungen (`SPEC-420`, `SPEC-480` Nr. 5) und sind keine Lesarten.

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
  **Ausgang:** entfallen: Das Lastenheft liegt bei 0.100.0, `spec/lastenheft.md` ist im Diff des Slice unverändert.
- Nummern von `THR-*`, `SEC-*` und der ADR werden zwischen Plan und Start von einem anderen Slice vergeben —
  **Ausgang:** entfallen: Der Lauf hat `THR-091`, `THR-092`, `SEC-112` bis `SEC-114`, `E2E-056`, `SPEC-533` bis
  `SPEC-536` und ADR 0093 gegen den Hauptzweig und alle Zweige geprüft; keine Doppel.
- Die Lesarten der Spezifikation (§3) sind keine Zusage des Lastenhefts; der Operator kann eine anders lesen —
  **Ausgang:** weiter offen, Träger der Operator (Fragen im Bericht dieses Laufs); sie hängen an `Proposed`
  [ADR-0093](../../adr/0093-obergrenze-der-abweisungen-je-aussteller-und-zeitfenster.md) und gelten als Hinnahme erst
  mit deren Annahme; eine andere Lesart ändert die Spezifikation, nicht das Lastenheft.
- Der Code der Folge ist ohne Träger, wenn `slice-179` und die Wellen ihn nicht aufnehmen — **Ausgang:** entfallen:
  `slice-179` liegt in `open/`, die Zeilen von `wave-004-kern` und `wave-005-iam` in der Roadmap nennen Zähler,
  Sammelereignis, Metrik, `IssuerRejectionPort` und die Fälle `SEC-112` bis `SEC-114` und `E2E-056` mit Trigger
  (Drift-Log, 2026-12-04).

## 7. Closure-Notiz

- **Was hat funktioniert:** Bau, Review und Verifikation je in frischem Kontext (gleiche Maschine w1, anderer
  Kontext). Das Review fand kein HIGH, sechs MEDIUM, sechs LOW und drei INFO, die Verifikation kein HIGH und kein
  MEDIUM (vier LOW, vier INFO). Die Verifikation rechnete die Fälle `E2E-056` und `SEC-112` bis `SEC-114` aus dem
  Text nach; `spec/lastenheft.md` bleibt im Diff unverändert, elf Lesarten sind als solche gekennzeichnet. Beleg:
  `make docs-check-host` 0 Befunde, `make gates` Exit 0 auf dem Stand vor dem Move; keine Durchstiche, die Commits
  ändern allein Markdown ([ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)).
  Berichte: [Review](../../../reviews/2026-12-04-slice-175.md),
  [Verifikation](../../../reviews/2026-12-04-slice-175-verifikation.md).
- **Was ging anders als geplant:** Das Review fand, was der Plan als erledigt führte: Lesarten ohne Vermerk (F-3),
  den Träger des Codes nur als Vorschlag (F-5), die Sicht der Hintergrundarbeit nicht nachgezogen (F-2) und einen
  Fall-Aufbau gegen die Prüfreihenfolge der eigenen Spezifikation (F-1). Die Verifikation fand danach vier LOW
  (V-1 bis V-4), die der Architect in `3678150b`, `c42c13b6`, `0918f46f` und `66f70184` behob.
  **Vorbehalt:** V-1 bis V-4 sind nicht nachverifiziert. Das Doppel `### SPEC-367`
  (F-15, V-8) besteht auf `main` vor dem Slice und liegt nicht im Diff.
- **Steering-Loop-Eintrag:** Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert): Eine Zeile der
  Roadmap, die ungebauten Code trägt, nennt Port oder Weg nur, wenn die Spezifikation ihn für diesen Fall festlegt;
  sonst nennt sie den Gegenstand ohne Mechanismus. Wer eine Lesart festlegt, setzt den Vermerk im selben Commit, nicht
  erst, wenn der Plan ihn zusagt; ein Fall, dessen Aufbau Zustände verlangt, rechnet die Prüfreihenfolge der
  Spezifikation einmal durch. Zwei Klassen haben mit diesem Slice drei Belege:
  `BEO-ALL/benannt-statt-gebaut-ohne-traeger`
  (`slice-145`, `slice-162`, `slice-175`) und `BEO-ALL/sicht-satz-widerspricht-spec-nach-festlegung` (`slice-019`,
  `slice-020`, `slice-175`); beide stehen auf `offen`, die Verkörperung liegt beim Menschen. Es wurde nichts verkörpert,
  deshalb steht kein Feld `liegt in`. Spec-Lücke: keine neue benannte.
- **Beobachtungs-Register (`../observations/`):** Je eine Datei `evidence/slice-175.md` in
  `BEO-ALL/benannt-statt-gebaut-ohne-traeger` (F-5), `BEO-ALL/sicht-satz-widerspricht-spec-nach-festlegung` (V-4),
  `BEO-ALL/doku-nennt-festlegung-der-spezifikation-nicht` (F-7, V-1), `BEO-ALL/abweichung-gedeckt-von-proposed-adr`
  (Hinnahme auf `Proposed` [ADR-0093](../../adr/0093-obergrenze-der-abweisungen-je-aussteller-und-zeitfenster.md)),
  `BEO-ALL/uebergebener-befund-ohne-traeger` (F-15, V-8), `BEO-ALL/randwert-ohne-fall` (F-4, F-12),
  `BEO-ALL/pflichtfall-aufbau-nicht-herstellbar` (F-1), `BEO-ALL/sicht-diagramm-driftet-gegen-spezifikation` (F-2) und
  `BEO-ALL/nacharbeit-zu-medium-ohne-zweiten-lauf` (Nacharbeit ohne zweiten Lauf); neu angelegt, Stand offen:
  `BEO-ALL/lesart-ohne-kennzeichnung-im-text` (F-3) und `BEO-ALL/traeger-zeile-sagt-mehr-als-die-spezifikation` (V-2).
  Die übrigen Klassen der Berichte haben keinen Eintrag; die Aufnahme liegt beim Menschen.
- **Folge-Slices:** `slice-179` (Hintergrundarbeit der Sammelereignisse in `blf-api` und Testkit) in `open/`,
  `wave-002-ports`; Zähler, Sammelereignis und Metrik trägt die Zeile von `wave-004-kern`, das Zählen in der
  Mandantenverwaltung die von `wave-005-iam`, je mit Trigger. Das Doppel `### SPEC-367` trägt kein Slice (Anweisung des
  Operators): Hinweis an die Maschinen w2 und w3, die die Spezifikation schreiben; der Träger steht damit außerhalb des
  Repos, und das Doppel bleibt bis zu ihrer Antwort offen.
- **Risiken aus §6:** je ein Ausgang, siehe dort (zweimal entfallen, einmal weiter offen mit Träger: der Operator,
  und die Hinnahme gilt erst mit der Annahme von `Proposed`
  [ADR-0093](../../adr/0093-obergrenze-der-abweisungen-je-aussteller-und-zeitfenster.md)).

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/spec-aussage-ueberlebt-die-lastenheft-entscheidung` und
`BEO-ALL/abschliessende-liste-unvollstaendig` — beide treffen den Gegenstand; Zähler bleiben, der Slice setzt keinen.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

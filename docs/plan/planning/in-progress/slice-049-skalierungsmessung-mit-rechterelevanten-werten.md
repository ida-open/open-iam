# Slice slice-049: Skalierungsmessung mit rechterelevanten Werten

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-003-persistenz](../wave-003-persistenz.md).

**Bezug:** [LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) (Scope),
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität)
(Scope), [ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md)

**Berührte Spec-Stellen:** `SPEC-203` · `SPEC-386` · `SPEC-188` · `SPEC-190` · `SPEC-463`

**Verantwortlich:** Codex (Zweig slice-049).

**Autor:** Claude Code (Planner). **Datum:** 2026-12-01.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die dauerhafte Neuberechnung ist mit gebautem Rechtezähler nach `SPEC-203` Nr. 2 gemessen, mit einem und
zwei Worker-Replikaten und demselben Messaufbau wie in `slice-043`: der Bestand aus `slice-043` erneut, dazu ein
zweiter Bestand derselben Größe, dessen Aufträge rechterelevante Werte zurückschreiben (Nr. 2 b)). Der Messbericht
weist diese Aufträge nach Nr. 2 a) getrennt aus und legt die Folge für den Re-Evaluierungs-Trigger von
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) zur Entscheidung vor.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Bau des Rechtezählers (`SPEC-386` Nr. 6) — ein anderer Vorgang; er ist die Startbedingung (§4). Ohne ihn
  serialisiert ein rechterelevanter Auftrag an nichts, und die Zahl gäbe einen Durchsatz aus, den das Produkt nicht hat.
- Festlegen der Verbindungsquelle der Replikate — `slice-050` hat sie festgelegt (Vorrat im Adapter,
  `SPEC-441` Nr. 2 h)); die Varianten der Messung entfallen, dieser Slice misst auf der Grundeinstellung.
- Änderungen an Worker, Warteschlange, Rechtezähler oder Audit-Kette, um eine Zahl zu erreichen — ein anderer Vorgang;
  das Ergebnis ist der Bericht, was er nahelegt, wird ein Folge-Slice.
- Das Release-Gate der Leistungsmessung und die Umgebung nach `SPEC-188` — `wave-008-release`. Der einmalige
  Messbericht dieses Slice gehört zur Closure der Persistenzwelle.
- Leistung (`SPEC-203` Nr. 1) und Provisionierungsdauer (Nr. 3) — `wave-008-release`, wie in `slice-043`.
- Mehrere Mandanten — `SPEC-203` Nr. 2 c) legt einen fest.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `make skalierungsmessung` fährt beide Bestände: den parallelisierbaren aus `slice-043`, dessen Aufträge den
      Rechtezähler jetzt geteilt nehmen, und den zweiten mit 10.000 Aufträgen, die rechterelevante Werte
      zurückschreiben; Arbeit je Auftrag nach `SPEC-203` Nr. 2 d), übrige Größen wie in `slice-043`, Protokoll jeder
      Zuteilung einschließlich der Steuerung und der Fäden je Replikat; das Protokoll nennt die Größe des Vorrats
      (`SPEC-203` Nr. 2 e)) und liegt im Repo, auch für die Messung, die von `slice-050` hierher übergegangen ist.
- [ ] Je Bestand und Konfiguration fünf Läufe; der Bericht nennt Median, für den ersten Bestand die Quote gegen
      `SCALING_MIN_SPEEDUP` (`SPEC-190`), für den zweiten den Durchsatz mit einem und zwei Replikaten ohne Zielwert
      (Nr. 2 a)), den seriellen Anteil an Rechtezähler und Kette, Ergebnisgleichheit, doppelte wirksame Änderungen und
      den Restbestand ([LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung)).
      Jede abgeleitete Zahl nennt ihre Grundlage, Feld des Protokolls und Rechnung. Der Bericht nennt außerdem die
      Zeit der Prüfung eines Regelpakets beim Laden (Freigabenachweis, Signatur und Digest, `SPEC-463`), je Lauf
      gemessen und mit dem Median ausgewiesen (Risiko „Prüfung beim Laden ungemessen“ aus der Closure von
      `slice-066`).
- [ ] Der Messbericht liegt unter `docs/plan/adr/belege/0023/` (MR-001) neben dem von `slice-043`, vergleicht mit
      dessen erstem Bestand und schlägt die Folge für den Trigger von
      [ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) und, falls die Kette bindet, für den von
      [ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) vor; er ist dem Menschen vorgelegt.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist (Zeile von `make skalierungsmessung` in
      `harness/README.md`, `README.md` der Belege).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zaehler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) prüft die Closure der nächsten Welle.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `referenzanwendung/src/messung/` (Quellsatz `messung`): Steuerung, Prüfung, Gegenprobe | update | zweiter Bestand; Zählung der Ereignisse je Zurückschreiben für rechterelevante Aufträge, jeder neue Befund mit Fall in der Gegenprobe |
| `tools/repo/skalierungsmessung.sh`, `referenzanwendung/compose-messung.yaml` | update | Wahl des Bestands; Zeile `ZUTEILUNG` der Steuerung |
| `repo.mk`, `harness/README.md` | update | Parameter des Targets und seine Zeile |
| Messbericht und Protokolle unter `docs/plan/adr/belege/0023/`, Zeile im `README.md` | neu bzw. update | [MR-001](../../../../harness/conventions/MR-001-belege-der-adrs.md) |

Ansatz:

- Derselbe Messaufbau wie in `slice-043`: Code des Frameworks über die `Basiskomposition`, ein Mandant, Bestand über
  die Driving Ports, je Lauf aus einer Kopie der Datenbank, ein und zwei Replikate abwechselnd, zuerst eine Probe mit
  1000 Aufträgen. Gemessen wird von außen; Worker, Rechtezähler und Kette bleiben unverändert.
- Bestand A wiederholt den dokumentierten 043-Durchstich mit produktivem Rechtezähler.
  Die geteilte Sperre geht in die Quote ein (Risiko 3 der Closure von `slice-043`).
  Der Bericht dokumentiert die Grenzen der damaligen Referenzkomposition.
- Bestand B nutzt das BLF-Messprofil aus Slice 268. Die Referenzanwendung liefert dafür eine signierte
  Regelpaketvariante mit derselben Berechnung `display_name` für den neutralen registrierten Typ. Eine Bedingung
  des aktiven Modells liest `x_display_name`. Der Bericht nennt je Bestand Komposition und Regelstand und vergleicht
  denselben Bestand jeweils bei einem und zwei Replikaten. Für B weist er den Durchsatz getrennt aus.
- **Mitnahmen aus der Closure von `slice-043`**, zu erledigen mit dem Eingriff in den Messaufbau: Zeile `ZUTEILUNG` für
  die Steuerung (Verifikation V-1); Fäden je Replikat im Protokoll (V-2); `make skalierungsmessung` trennt Befund und
  Abbruch im Exit-Code (V-3); der Kopplungs-Kommentar in `Verbindungen.kt` nennt den Abbruch des Laufs, wenn
  `FOR UPDATE` fehlt (V-4); das Mittel je Lauf und der Median der Lauf-p50 tragen verschiedene Feldnamen (Review F-10);
  der Fall „Fehler eines Workers“ prüft das Lesen von `fertig-<n>`, und `abgebrochen` bekommt einen Fall (Nachschau
  N-1). Quelle: `2026-12-01-slice-043.md`, `2026-12-01-slice-043-nachschau.md` und
  `2026-12-01-slice-043-verifikation.md`, im Archiv `docs/plan/planning/done/wave-010-durchstich/archive.zip`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der Rechtezähler ist im produktiven Neuberechnungslauf nachgewiesen.
[slice-263](../done/slice-263-rechtezaehler-im-neuberechnungslauf.md) trägt die Anbindung und Messpunkte nach
`SPEC-386` Nr. 6.
[slice-268](../done/slice-268-aktives-modell-in-neuberechnungs-messkomposition-binden.md)
belegt produktiv die beiden signierten Mandantenmodellstände, ihre Auswahl von `SHARED` bzw. `ADVANCE` und die
zulässige Erstbestimmung im Worker.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Zwei Bestände mit je zweimal fünf Läufen und die Mitnahmen
  passen nicht in einen Lauf; die Mitnahmen werden ein eigener Slice davor.
- `in-progress` → `open` (blockiert): Die gemessene Komposition liefert den produktiven Modellstand oder die
  Einordnung des berechneten Werts aus diesem Stand noch nicht (Risiko 1).

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag und die
Entscheidung des Menschen zum Trigger von [ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md).

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der zweite Bestand schreibt `x_display_name` ohne wirksamen Bezug im aktiven Modell zurück. Die Vorbereitung
  belegt den Bezug und der Lauf belegt die Erhöhung des Rechtezählers. **Ausgang:** bei Closure.
- Der Messaufbau legt fest, was die Spezifikation offen lässt, etwa die Verbindungsquelle, wenn die Spec-Änderung aus
  der Closure von `slice-043` beim Start nicht auf `main` liegt (`BEO-ALL/messaufbau-legt-offene-entscheidung-fest`) —
  **Ausgang:** bei Closure.
- Die Prüfung zählt für rechterelevante Aufträge weitere Ereignisse in der Kette; eine angepasste Zählung ohne Fall
  in der Gegenprobe ließe ein doppeltes Ereignis unbemerkt (Failure-Szenario zu F-3 im Review von `slice-043`,
  `BEO-ALL/tragende-stelle-ohne-fall`) — **Ausgang:** bei Closure.
- Eine abgeleitete Zahl des Berichts steht ohne ihre Grundlage
  (`BEO-ALL/aussage-ueber-den-messumfang-hinaus`) — **Ausgang:** bei Closure.
- Die Messumgebung weicht von `SPEC-188` ab, und der Bericht ist mit der Messung des Release-Gates nicht vergleichbar —
  **Ausgang:** bei Closure.
- Der Bericht verwechselt Befund und Abbruch, oder die Fäden warten wegen eines zu kleinen Verbindungsvorrats.
  Die Messung belegt Exit-Codes, Fadenzahl und Vorratsgröße (`BEO-ALL/exit-code-trennt-befund-und-abbruch-nicht`,
  `BEO-ALL/vorrat-ohne-bindung-an-fadenzahl`). **Ausgang:** bei Closure.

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

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/messaufbau-legt-offene-entscheidung-fest` (1×),
`BEO-ALL/tragende-stelle-ohne-fall` (7×), `BEO-ALL/aussage-ueber-den-messumfang-hinaus` (3×), je als Risiko in §6;
Stand bei Anlage dieser Datei. Bei Welleneröffnung kamen `BEO-ALL/exit-code-trennt-befund-und-abbruch-nicht` (2×)
und `BEO-ALL/vorrat-ohne-bindung-an-fadenzahl` (1×) als Risiken dazu. Beim Start neu sichten.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

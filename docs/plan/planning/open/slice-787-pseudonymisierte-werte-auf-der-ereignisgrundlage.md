# Slice slice-787: Pseudonymisierte Werte auf der Ereignisgrundlage

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) (Regeln, c)) ·
[ADR-0163](../../adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) ·
[ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md)

**Berührte Spec-Stellen:** `SPEC-401` Nr. 4 a) (2) und (5) · `SPEC-238` Nr. 1 c) · `SPEC-241` Nr. 1 · `SPEC-242`
(`PSEUDO-E2E-024` (f)) — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Prozess vergleicht pseudonymisierte Werte auch auf der Ereignisgrundlage O. Lässt sich ein solcher
Vergleich nicht mehr bilden, ist die Position offen; fällt die Schlüsselverwaltung aus, wartet der Schritt, statt zu
wählen.

**Schnitt** (2026-12-25, nach dem [Planreview](../../../reviews/2026-12-25-slice-641-plan-review.md), F-1): aus
[slice-641](slice-641-offene-positionen-auf-der-ereignisgrundlage.md). Allein diese Zellen brauchen den Vergleich aus
[slice-635](slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md).

**Ist:** Ein solcher Vergleich ist `EVALUATION_ERROR` und die Position offen, nie „ungleich“; es entsteht kein falsches
Ergebnis.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Ausgänge bei offener Position — [slice-641](slice-641-offene-positionen-auf-der-ereignisgrundlage.md).
- Kein neuer Vergleich — [slice-635](slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md) bindet ihn auch
  an gespeicherte Eingaben.
- Keine berechneten Attribute auf O — [slice-643](slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md).
- Keine Wiederholungsregel bei Ausfall der Schlüsselverwaltung — sie steht seit
  [slice-633](../done/slice-633-prozessschritt-bei-ausfall-der-schluesselverwaltung-ohne-versuch-wiederholen.md); hier
  wird sie aus der Standwahl erreicht.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Vergleich auf O:** Ein Wert auf O trägt die Form seines Schreibers und wird mit ihr verglichen; ein nicht
      entscheidbarer Vergleich macht die Position offen (O2, O3, O6, O14).
- [ ] **Ausfall:** `PSEUDONYMIZATION_UNAVAILABLE` führt zu keiner Wahl und zu keinem gezählten Versuch (O4).

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] Der Slice ändert die Verdrahtung der Komposition: Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor
      dem Review und nennt Exit und Commit im Bericht. Die Läufe an der Closure bleiben geschuldet.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `ProcessStepEvaluation.kt`, `Evaluator.kt` in `blf-engine` | update | Vergleich eines nicht gespeicherten Werts mit der Form seines Schreibers |
| `OriginalStateValues.kt` in `blf-process` | update | Position offen bei nicht entscheidbarem Vergleich |
| `Basiskomposition.kt` | update | Bindung der Formen eines nicht gespeicherten Werts |
| `RecordedFieldEvaluationTest.kt` in `blf-engine`, neue Klasse in `blf-process` (Tests) | update / neu | Zellen der Stufe Unit |
| `referenzanwendung/src/durchstich/` (Durchstich zu `PSEUDO-E2E-024` (f)) | neu / update | O14 |
| `tools/repo/process-proof/soll.tsv` | update, soweit nötig | Sollform; das Delta wird vor dem Fortschreiben gelesen |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Matrix nach Klassen** (Nummern aus [slice-641](slice-641-offene-positionen-auf-der-ereignisgrundlage.md); O ist die
Ereignisgrundlage, N der gesperrte Stand):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| O2 | Feld mit `eq` zwischen einer Position des auslösenden Objekts und derselben eines Pfadziels; ein neues Release deklariert das Attribut als pseudonymisiert, die gespeicherten Versionen tragen weiter den Klartext (`SPEC-241` Nr. 1) | offen, bis zur Wahl im echten Prozesskern | Unit | Form wird mit dem Klartext verglichen |
| O3 | wie O2, beide Werte pseudonymisiert, ihr gemeinsamer Schlüssel vernichtet | offen, bis zur Wahl im echten Prozesskern | Unit | `EVALUATION_ERROR` beendet den Schritt |
| O4 | erneute Auswertung scheitert mit `PSEUDONYMIZATION_UNAVAILABLE`; danach behoben | keine Wahl, Wiederholung ohne Versuch; danach der Wert von O | Unit | Position gilt als offen |
| O6 | pseudonymisiertes Attribut, auf O und N verschiedene Werte, alles lesbar | O trägt die Form des Schreibers, nicht offen | Unit | Klartext auf O |
| O14 | `PSEUDO-E2E-024` (f): Der Prozess setzt X (`TOKENIZED`) aus einer gewöhnlichen Position S und beendet danach eine Rolle von U, wenn `ne` zwischen X des Objekts und X eines Objekts M gilt; S trägt beim Ereignis einen Klartext ohne Tresoreintrag, U ändert S vor dem ersten Schritt auf den Klartext von M | nicht offen: auf O ungleich, die Rolle endet genau einmal; der Tresor führt keinen Eintrag zum Klartext der Ereignisversion | Unit, E2E | Wert ohne Eintrag gilt als nicht entscheidbar; das Auswerten legt einen Eintrag an |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-401` Nr. 4 a) (5) „Offen“: pseudonymisiert, Schlüssel vernichtet | O2, O3; übrige Ursachen: Ausnahme, [slice-641](slice-641-offene-positionen-auf-der-ereignisgrundlage.md) |
| `SPEC-401` Nr. 4 a) (5) „Offen“: `PSEUDONYMIZATION_UNAVAILABLE` | O4 |
| `SPEC-401` Nr. 4 a) (2) letzter Satz: Form des Schreibers; das Auswerten legt keine an; `SPEC-238` Nr. 1 c) Satz 3 | O6, O14 |
| `SPEC-241` Nr. 1: gespeicherte Versionen behalten nach dem Release den Klartext | O2 |
| `PSEUDO-E2E-024` (f) | O14; die übrigen Fälle: Ausnahme, [slice-650](../done/slice-650-pseudonymisierte-werte-im-prozessbefehl-schreiben.md) und [slice-636](slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md) |
| [ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md), Fitness Function, Zeile „Eingabe gelöscht, getilgt, pseudonymisiert …“, Teil „pseudonymisiert“ | O2, O3 |
| DoD Vergleich auf O / Ausfall | O2, O3, O6, O14 / O4 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-641](slice-641-offene-positionen-auf-der-ereignisgrundlage.md) und
[slice-635](slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md) liegen in `done/`. Kein Slice in
`in-progress/` nennt in §3 `ProcessStepEvaluation.kt`, `Evaluator.kt` oder `OriginalStateValues.kt` (Ort: die Pläne in
`in-progress/`). Ein Planreview dieses Slice liegt unter `docs/reviews/` und ist eingearbeitet, und der Nutzer gibt den
Bau eigens frei.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor `wave-004-kern` schließt, damit vor dem ersten Release.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): O14 geht als eigener Slice direkt danach.
- `in-progress` → `open` (blockiert): Ein Wert auf O trägt die Form seines Schreibers nicht bis zum Vergleich; der
  Architect entscheidet.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der Vergleich gespeicherter Eingaben liest je Wert Formen und kann die Standwahl verlangsamen — **Ausgang:** bei der
  Closure.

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

Entsteht bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-engine`, `blf-process`
und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-25, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/tragende-stelle-ohne-fall` und
`BEO-ALL/szenario-der-nachweisliste-ohne-fall`.

Alle berührten Sub-Areas GF.

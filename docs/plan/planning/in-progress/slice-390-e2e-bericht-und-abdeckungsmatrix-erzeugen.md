# Slice slice-390: E2E-Bericht und Abdeckungsmatrix erzeugen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-012-teststufen](../wave-012-teststufen.md).

**Bezug:** [LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[LH-FA-22](../../../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises) ·
[LH-QA-40](../../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) (Fitness Function „Abdeckungsmatrix“, §Übergang Schritt
7).

**Berührte Spec-Stellen:** `SPEC-083` · `SPEC-088` · `SPEC-089` · `SPEC-307`.

**Verantwortlich:** Claude (Zweig `slice-390`).

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `make e2e-report` erzeugt aus den Berichten der E2E-Targets die Matrix LH-FA → Szenario je Komposition mit den
Gegenproben von [LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) und validiert
die Berichte nach `SPEC-089`, soweit die Basiskomposition sie trägt; die Fitness Function zu Nr. 1 c) von
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) läuft.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine neuen Szenarien und kein Schließen der Lücken der Matrix — jede Anforderung ohne Szenario bekommt einen Träger
  (Folge-Slice oder `wave-007-kompositionen`); die Matrix macht sie sichtbar.
- Keine Matrix der Festlegungen — `slice-342` (`wave-011-testabdeckung`) trägt Festlegung → Test; diese Matrix nutzt
  dessen Kennzeichnung der Fälle, wo sie passt, und baut keine zweite.
- Kein `make e2e-report` in `make gates` — er braucht die Berichte eines Laufs mit Docker; sein Ort ist die
  Welle-Closure und das Release.
- Keine weitere Komposition und kein Paritätsbericht — `wave-007-kompositionen`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Bericht: Jedes E2E-Target schreibt je Szenario JUnit XML und JSON nach `SPEC-089`, soweit die Felder in der
      Basiskomposition entstehen; ein Feld, das erst eine weitere Komposition trägt (Parität), nennt §7 mit Träger.
- [ ] Matrix: `make e2e-report` erzeugt aus den Berichten die Matrix LH-FA → Szenario je Komposition mit den Gegenproben
      aus [LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme); eine Anforderung ohne
      Szenario erscheint als fehlend, nicht als erfüllt, und eine gestellte Lücke wird rot (Probe ohne Docker).
- [ ] Lücken mit Träger: Jede Anforderung, die die Matrix auf dem Closure-Stand als fehlend führt, hat in §7 einen
      Träger (Slice in `open/` oder Zeile einer Welle) oder eine begründete Ausnahme nach
      [LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme).
- [ ] `make gates` grün. Nach der vollständigen Umstellung gilt Nr. 4 von
      [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ohne Übergang: Am Stand der Verifikation ist jeder
      Integrationsstempel gültig (Nr. 4 a)); ändert der Diff eine Datei der Komposition oder der E2E-Quellen, fahren
      alle E2E-Targets auf diesem Stand (Nr. 4 b)), Beleg Exit 0 mit Commit.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `referenzanwendung/` (E2E-Quellsatz: Szenario-Kennungen, Bericht) | update | Bericht nach `SPEC-089` |
| `tools/repo/` (Erzeuger von Bericht und Matrix), `repo.mk` | neu, update | `make e2e-report` |
| `harness/README.md` §Sensors, `harness/sensors/` | update, neu | Zeile und Sensor-Beschreibung |

- Die Zuordnung Szenario → Anforderung steht am Szenario (`SPEC-083`), nicht in einer Liste daneben; hat `slice-342`
  dafür eine Kennzeichnung der Fälle festgelegt, nimmt dieser Slice sie.
- Die Gegenproben von [LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) stehen als
  Fälle mit gestelltem Bericht im Erzeuger, ohne Docker.
- `POL-E2E-019` (`SPEC-399`) ist kein Szenario, sondern der Vertragsfall `OWN-ADAPTER-04` der Stufe Unit in
  `make test`; Start-Bedingung R-5 erfüllt, Zeile und Einleitung von `SPEC-399` nachgezogen
  ([ADR-0110](../../adr/0110-stufe-des-vertragsfalls-pol-e2e-019.md), Proposed). Die Matrix führt ihn bei
  [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) als Nachweis der Stufe Unit mit Verweis auf
  `OWN-ADAPTER-04`, nicht als E2E-Szenario und ohne erwarteten Bericht nach `SPEC-089` (Nr. 3 der ADR). Akzeptiertes
  Negativ: Der Wortlaut „in jeder Komposition“ von
  [LH-QA-40](../../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung) gilt für dieses Kriterium ohne
  Change Request als erfüllt; Grund in den Konsequenzen der ADR.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-389` und `slice-342` liegen in `done/`; kein Slice, der `referenzanwendung/`
ändert, liegt in `in-progress/`; der Architect hat die Zeile `POL-E2E-019` in `SPEC-399` nach ihrer Stufe Unit
nachgezogen (R-5 in §3 von `slice-383`; erfüllt, siehe §3).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Bericht und Matrix passen nicht in einen Lauf; dann teilt der
  Planner den Bericht nach `SPEC-089` ab.
- `in-progress` → `open` (blockiert): `slice-342` legt eine Kennzeichnung fest, die Szenarien nicht tragen; dann
  entscheidet der Architect die Zuordnung, bevor der Erzeuger entsteht.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, `make e2e-report` hat auf dem Closure-Stand die Matrix erzeugt,
und die Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Matrix zeigt fast jede Anforderung als fehlend, weil die Basiskomposition wenige Szenarien hat; `make e2e-report`
  endet dann rot, und ein Leser hält das für einen Bruch statt für den Stand.
- `slice-342` liegt lange offen und hält diesen Slice und damit die Closure der Welle auf.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt Testquellen,
Build-Konvention, Skripte und Dokumente dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-11 durchgegangen. Treffer:
`BEO-ALL/szenario-der-nachweisliste-ohne-fall` (offen, 1×) — fehlende Szenarien erscheinen als fehlend;
`BEO-ALL/merkmalsliste-ohne-vollstaendigkeitspruefung` (offen, 1×) — die Matrix ist gegen die Liste der Anforderungen
des Lastenhefts vollständig; `BEO-ALL/zuordnung-nach-stelle-statt-nach-name` (offen, 1×) — Zuordnung über die Kennung am
Szenario.

Alle berührten Sub-Areas GF.

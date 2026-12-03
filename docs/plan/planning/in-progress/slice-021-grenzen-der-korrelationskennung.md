# Slice slice-021-grenzen-der-korrelationskennung: Grenzen der Korrelationskennung im Lastenheft

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:** [`LH-FA-08`](../../../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung),
[`LH-FA-06`](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[`LH-FA-04`](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[`LH-RB-12`](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten).

**Berührte Spec-Stellen:** `SPEC-042` h), `SPEC-494`, Pflichtfälle `E2E-039` und `E2E-046`; gelesen `SPEC-460` Nr. 4,
`SPEC-053`, `SEC-90`, `THR-067`.

**Verantwortlich:** Claude Code (Maschine w2, Zweig `slice-021`)

**Autor:** Claude Code. **Datum:** 2026-11-30.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Das Lastenheft sagt zur Korrelationskennung an jeder berührten Zusage dasselbe wie an
[`LH-FA-08`](../../../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung),
und Lastenheft und Spezifikation nehmen dieselben UUIDs an.

Zu behandeln sind zwei Findings (MEDIUM) der gezielten Prüfung `2026-11-30-slice-012-nachschau-2.md` (Archiv
`docs/plan/planning/done/wave-009-spec-review/archive.zip`), je mit ihrem
Szenario im Wortlaut:

- **`T-2`:** „Mit festgelegter Form sendet ein Aufrufer `max.mustermann:42`; der Wert steht byte-gleich in Ereignis und
  Audit und bleibt nach dem Löschen. Die Abnahme nach
  [`LH-RB-12`](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)
  verneint, die nach
  [`LH-FA-08`](../../../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung)
  bejaht.“
- **`T-3`:** „Ein Aufrufer, dessen Plattform UUIDs groß schreibt, erhält bei jedem Aufruf `SCHEMA_VALIDATION_FAILED`;
  eine Umsetzung nach dem Lastenheft nähme ihn an. Die Anwenderdoku nennt die Kleinschreibung.“

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Entscheidung, eine andere Form festlegen zu können — sie ist getroffen; zu klären sind allein ihre Sätze.
- `T-4` bis `T-7` — LOW und INFO bleiben nach dem Leitfaden.
- Umsetzung in Code — es gibt noch keinen; die Wellen der Roadmap bringen Ports und Adapter.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `T-2`: Die Grenze steht an jeder Zusage, die sie einschränkt, oder die Form wird so gefasst, dass keine Grenze
      nötig ist; die Änderung am Lastenheft ist eine eigene, reviewte Änderung.
- [ ] `T-3`: Lastenheft und Spezifikation sagen dasselbe zur Schreibweise einer UUID; ein Pflichtfall prüft eine UUID in
      Großschreibung.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update in `docs/user/`, falls sich beschriebenes Verhalten ändert.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zaehler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **ohne** Wellen-Betrieb hier
      geprüft, im Repo **mit** Wellen von der nächsten Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (`SPEC-042` h), `E2E-039`, `E2E-046`, Historie) | update | `T-3`: die Korrelationskennung ohne Festlegung ist eine UUID in jeder Schreibweise, ohne Umwandlung; Negativfälle in `E2E-039` (Form der UUID), Fall der zwei Schreibweisen als zwei Kennungen in `E2E-046` |
| `docs/user/komposition.md` | update | Ist-Zustand: UUID in Klein- oder Großschreibung, keine Umwandlung |
| `spec/lastenheft.md` | gelesen | [LH-FA-08](../../../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung), [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e), [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), [LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten); **nicht geändert** (Draft 0.93.0, `T-2` s. §6) |
| `spec/architecture.md` | gelesen | Die Sicht nennt weder Korrelationskennung noch ihre Form; nichts nachzuziehen |

Keine ADR, kein neues `THR-*`, `SEC-*` oder `E2E-*`: `T-3` ist eine Festlegung der Spezifikation (fortschreibbar, sie
präzisiert „eine UUID“ des Lastenhefts) ohne neue Fehlerklasse, ohne neue Bedrohung (§6) und ohne Wirkung auf die
Architektur; die Bedrohung zur Form (`THR-067`, `SEC-90`) bleibt, wie sie ist. Das Ereignis „Anhängen des
Audit-Ereignisses scheitert“ entfällt: Die Abweisung der Form schreibt kein Audit-Ereignis.

Kein Code, keine Testdatei; geprüft wird mit `make gates`.

**Security-Impact-Bewertung** (Form `SPEC-040`; der Reviewer trägt `reviewer` und `reviewedAt` ein, der Lauf schreibt
sie nicht selbst):

| Feld | Wert |
|---|---|
| `changeId` | `slice-021` |
| `changedFlows` | keine |
| `changedBoundaries` | keine |
| `changedPermissions` | keine |
| `modelUpdateRequired` | nein |
| `rationale` | Die Eingabeprüfung der Korrelationskennung (`THR-067`) nimmt ohne Festlegung zusätzlich die Großschreibung einer UUID an; Zeichenvorrat, Höchstlänge und Abweisung bleiben, und mit Festlegung war sie schon zulässig. Eine Schreibweise wird nie in die andere umgewandelt, sodass keine Kennung eines fremden Vorgangs erreichbar wird, die es vorher nicht war (`THR-068`). |
| `reviewer` | offen |
| `reviewedAt` | offen |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-012-review-objektmodell-prozesse` liegt in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): `T-2` verlangt Änderungen an der Form der Kennung selbst.
- `in-progress` → `open` (blockiert — Carveout?): Die Grenze an den Zusagen zum Datenschutz verlangt eine Entscheidung
  des Nutzers, die nicht vorliegt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Definition of Done ist erfüllt, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- `T-3`: Das Lastenheft nimmt ohne Festlegung „eine UUID“ an, die Spezifikation allein die Kleinschreibung. —
  **Ausgang:** entfallen; Träger: `SPEC-042` h) (Klein- oder Großschreibung, auch gemischt, keine Umwandlung), geprüft
  von `E2E-046` (drei Schreibweisen gelingen, Fall der zwei Schreibweisen als zwei Kennungen) und `E2E-039`
  (Negativfälle: 32 Hexziffern ohne Bindestriche, Klammern, eine Ziffer `g`). Verdikt: Das Lastenheft gilt, die
  Spezifikation hat mehr abgewiesen, als es zulässt; kein Change des Lastenhefts nötig.
- Dieselbe UUID in zwei Schreibweisen ist zwei Kennungen: eine wartende Instanz erfüllt das Ereignis der anderen
  Schreibweise nicht, der Aufrufer sieht das als ausbleibende Wirkung. — **Ausgang:** akzeptiert ohne Folge-Slice,
  keine ADR: Es folgt aus dem geltenden Satz „gleich sind zwei Kennungen allein bei gleicher Zeichenfolge“ (`SPEC-042`
  h)) und ist für die andere Form schon so festgelegt; es öffnet keinen Weg zu einer fremden Kennung (jede Kennung
  braucht weiter ihre eigene Zeichenfolge), ist im Anwenderdokument genannt und von `E2E-046` geprüft. Ändert sich das,
  ist es eine Folge-Festlegung der Spezifikation.
- `T-2`: Die Grenze zur festgelegten Form der Korrelationskennung steht allein bei
  [LH-FA-08](../../../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung); unbedingt
  bleiben „Audit-Ereignisse tragen nur Kennungen, keine Klartext-Personendaten“
  ([LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e),
  [LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)), „Kein Ereignis … trägt …
  Namen“ ([LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)) und das Löschen
  nach [LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten). Die Spezifikation kann
  das nicht schließen: Sie darf das Lastenheft weder einschränken noch erweitern, und zwei Sätze des Lastenhefts
  widersprechen sich hier. Verdikt des Architects: Die Entscheidung gilt (die Form ist ausdrücklich festlegbar, die
  Verantwortung liegt beim Betreiber, `THR-067` führt den Rest als „Nicht verhindert“); die Lockerung ist legitim, steht
  aber nicht an den eingeschränkten Zusagen und wird dort nachgezogen (dritte Möglichkeit des Konflikt-Pfads). —
  **Ausgang:** weiter offen, Lastenheft-Bedarf; Träger: ein Slice in `open/`, dessen Kennung w1 vergibt
  (Entscheid des Operators über den Wortlaut, Change des Lastenhefts mit Version-Bump). Die Closure dieses Slice wartet
  auf diese Freigabe oder die Rücknahme der Form. Bis dahin gilt `SPEC-042` h) wie entschieden, und beide Stellen
  führen zum selben Verhalten der Umsetzung (Befund der Nachschau).
  Wortlaut-Vorschlag als Eingabe des Trägers (empfohlen, T-2a): an
  [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e) und der Vorgabe von
  [LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) „ausgenommen die
  Korrelationskennung, die der Aufrufer in einer bei der Initialisierung festgelegten anderen Form mitgibt
  ([LH-FA-08](../../../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung)); sie steht
  in Ereignissen, Audit und Protokoll auch nach dem Löschen“, an dem Satz „Inhalt der Ereignisse“ von
  [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) dieselbe Ausnahme, und im
  Nachweis von [LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten), dass der Scanner
  diese Kennung nicht als Treffer wertet. Alternative T-2b: die Form auf UUIDs beschränken, sodass keine Grenze nötig
  ist; das nimmt die Entscheidung zurück, die §1 ausschließt, und gehört dem Operator.
- Bedrohungen stehen nicht hier (Baseline-Regelwerk `modul-04-adrs.md` §Bedrohung, Grenze, Ausgang): Dieser Slice führt
  keine neue. `THR-067` (Personendaten in der festgelegten Form) und `THR-068` (Wiederverwendung einer fremden Kennung)
  bleiben mit ihren Ausgängen und Fällen (`SEC-90`), die Hinnahme steht in
  [ADR-0081](../../adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md)
  (`Proposed`; sie gilt erst mit der Annahme).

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

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** keine Treffer.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

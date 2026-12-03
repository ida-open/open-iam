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

**Berührte Spec-Stellen:** `SPEC-042` h), `SPEC-446` Nr. 3 j) und Nr. 6, `SPEC-441` Nr. 9, Pflichtfälle `E2E-039`,
`E2E-046` und `PERS-CT-14`; gelesen `SPEC-494`, `SPEC-460` Nr. 4, `SPEC-470` Nr. 4, `SPEC-053`, `SEC-90`, `THR-067`.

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

- [ ] `T-2`: Der Ausgang steht fest: offen, Träger
      [slice-128](../open/slice-128-lastenheft-aenderungen-rueckweg-und-eigener-weg-der-zustellung.md) Punkt E
      (Lastenheft-Bedarf: die Grenze an jeder Zusage, die sie einschränkt, oder eine Form, die keine Grenze braucht;
      eine eigene, reviewte Änderung mit Entscheid des Operators). Dieser Slice liefert den Wortlaut-Vorschlag, nicht
      die Änderung.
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
| `spec/specification.md` (`SPEC-042` h), `SPEC-446` Nr. 3 j) und Nr. 6, `SPEC-441` Nr. 9, `E2E-039`, `E2E-046`, `PERS-CT-14`, Historie) | update | `T-3`: die Korrelationskennung ohne Festlegung ist eine UUID in jeder Schreibweise, ohne Umwandlung; Negativfälle in `E2E-039` (Form der UUID), Fall der zwei Schreibweisen als zwei Kennungen in `E2E-046` mit Gegenprobe gleicher Schreibweise; der Speicher vergleicht Text buchstabengenau, allein ein Wert vom Typ `uuid` nach dem Wert (`SPEC-446` Nr. 3 j), geprüft von `PERS-CT-14`) |
| `docs/user/komposition.md` | update | Ist-Zustand: UUID in Klein- oder Großschreibung, keine Umwandlung |
| `spec/lastenheft.md` | gelesen | [LH-FA-08](../../../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung), [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e), [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), [LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten); **nicht geändert** (Draft 0.93.0, `T-2` s. §6) |
| `spec/architecture.md` | gelesen | Die Sicht nennt weder Korrelationskennung noch ihre Form; nichts nachzuziehen |

Keine ADR, kein neues `THR-*`, `SEC-*` oder `E2E-*` (neu ist allein der Vertragsfall `PERS-CT-14`): `T-3` ist eine
Festlegung der Spezifikation (fortschreibbar, sie präzisiert „eine UUID“ des Lastenhefts) ohne neue Fehlerklasse, ohne
neue Bedrohung (§6) und ohne Wirkung auf die Architektur; die Bedrohung zur Form (`THR-067`, `SEC-90`) bleibt, wie sie
ist. Das Ereignis „Anhängen des Audit-Ereignisses scheitert“ entfällt: Die Abweisung der Form schreibt kein
Audit-Ereignis.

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
| `reviewer` | Review zu `slice-021` von `open-iam-w3`, Report `docs/reviews/2026-12-03-slice-021.md`, Stand `e43470e7` |
| `reviewedAt` | 2026-12-03 |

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
  von `E2E-046` (drei Schreibweisen gelingen, zwei Schreibweisen sind zwei Kennungen, gleiche Schreibweise erfüllt) und
  `E2E-039`
  (Negativfälle: 32 Hexziffern ohne Bindestriche, Klammern, eine Ziffer `g`). Verdikt: Das Lastenheft gilt, die
  Spezifikation hat mehr abgewiesen, als es zulässt; kein Change des Lastenhefts nötig.
- Dieselbe UUID in zwei Schreibweisen ist zwei Kennungen: eine wartende Instanz erfüllt das Ereignis der anderen
  Schreibweise nicht, der Aufrufer sieht das als ausbleibende Wirkung. Das ist keine Bedrohung (es öffnet keinen Weg
  zu einer fremden Kennung, `THR-068` bleibt), sondern eine Grenze der Zusage. — **Ausgang:** Grenze mit Trigger. Sie
  folgt aus dem Satz „gleich sind zwei Kennungen allein bei gleicher Zeichenfolge“ (`SPEC-042` h)), ist im
  Anwenderdokument genannt und von `E2E-046` und `PERS-CT-14` geprüft (der Speicher vergleicht buchstabengenau,
  `SPEC-446` Nr. 3 j)). Trigger: Ein Betreiber meldet eine Kennung in zwei Schreibweisen als zwei Vorgänge; dann
  prüft ein Folge-Slice, ob die Spezifikation die Schreibweise vereint (Umwandlung in die Kleinschreibung).
- `T-2`: Die Grenze zur festgelegten Form der Korrelationskennung steht allein bei
  [LH-FA-08](../../../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung); unbedingt
  bleiben „Audit-Ereignisse tragen nur Kennungen, keine Klartext-Personendaten“
  ([LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e),
  [LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)), „Kein Ereignis … trägt …
  Namen“ ([LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)) und das Löschen nach
  [LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten). Die Spezifikation kann das
  nicht schließen: Sie darf das Lastenheft weder einschränken noch erweitern, und zwei Lesarten des Lastenhefts tragen
  verschieden: Nach der einen widersprechen sich die unbedingten Sätze und
  [LH-FA-08](../../../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung); nach der
  anderen sagt dieser Satz ausdrücklich „nicht zugesagt, der Festlegende ist verantwortlich“ und schränkt sie für die
  festgelegte Form ein, sodass kein Widerspruch besteht und allein die Klarstellung fehlt. Eine Umsetzung verhält sich
  nach beiden gleich, die Abnahme („verneint“, „bejaht“) hängt an der Lesart; der Bedarf einer Klarstellung bleibt.
  Verdikt des Architects: Die Entscheidung gilt (die Form ist ausdrücklich festlegbar, die Verantwortung liegt beim
  Betreiber, `THR-067` führt den Rest als „Nicht verhindert“); die Lockerung ist legitim, steht aber nicht an den
  eingeschränkten Zusagen und wird dort nachgezogen (dritte Möglichkeit des Konflikt-Pfads). — **Ausgang:** weiter
  offen, Lastenheft-Bedarf; Träger:
  [slice-128](../open/slice-128-lastenheft-aenderungen-rueckweg-und-eigener-weg-der-zustellung.md) Punkt E (Entscheid
  von w1; Entscheid des Operators über den Wortlaut, Change des Lastenhefts mit Version-Bump). Der Wortlaut-Vorschlag
  (E-a, empfohlen: Ausnahme an [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit)
  e), [LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) und
  [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)) und die Option E-b (Form auf
  UUIDs beschränken) stehen dort, nicht hier. Die Closure dieses Slice wartet nicht darauf: Die DoD-Zeile trägt den
  Ausgang „offen, Träger“, die Freigabe oder die Rücknahme der Form entscheidet der Träger. Bis dahin gilt `SPEC-042` h)
  wie entschieden, und beide Stellen führen zum selben Verhalten der Umsetzung (Befund der Nachschau).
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

# Slice slice-520: DesignReview-Record für Ports, Module und komplexe Komponenten einführen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-013-architekturregeln](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [SPEC-077](../../../../spec/specification.md#spec-077--solid-heuristik-und-review-record) ·
[LH-FA-20](../../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln) (Rahmen) ·
[ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md) ·
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md)

**Berührte Spec-Stellen:** — (gelesen, nicht geändert; eine Änderung ist ein eigener Schritt des Architects).

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Slice, der einen neuen öffentlichen Port, ein neues Modul oder eine komplexe Komponente einführt, legt
einen `DesignReview`-Record mit allen Feldern aus `SPEC-077` ab (`changeId`, `affectedModules`, `srpRationale`,
`extensionPoint`, `portSegregation`, `dependencyDirection`, `reviewer`, `reviewedAt`). Ein Lauf prüft, dass jeder
solche Slice den Record trägt und dass kein Feld fehlt. Heute hält `make solid-check` Schwellen, Ausnahmen und
Suppression; den Record führt weder eine Vorlage noch der Reviewer-Skill.

**Herkunft:**
[slice-491](../done/wave-015-restabdeckung/slice-491-positionen-der-spezifikation-bis-spec-199-ohne-nachweis-traegern-zuordnen.md)
ordnet diesem Slice die Position in **Bezug** zu (Klasse Produkt nach
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4); dort steht der Grund.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung der Schwellen und Ausnahmen von `make solid-check` — sie sind gebaut und belegt.
- Keine nachträglichen Records für bestehende Ports und Module — die Pflicht gilt ab Einführung; ein Nachtrag wäre
  ein eigener Schnitt.
- Keine Änderung der Spezifikation — legt die Stelle die Ablage nicht fest, geht die Frage an den Architect (§4).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] Eine Vorlage für den `DesignReview`-Record liegt mit allen Feldern aus `SPEC-077`; der Reviewer-Skill verlangt
      ihn bei neuen öffentlichen Ports, Modulen und komplexen Komponenten.
- [ ] Ein Lauf prüft je Record die Vollständigkeit der Felder und je Slice mit neuem Port oder Modul das Vorliegen des
      Records; ein Beispiel mit fehlendem Feld und eines ohne Record sind rot.
- [ ] `SPEC-077` hat mindestens einen bestandenen Fall, dessen `@spec`-Tag die Stelle nennt
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)) und der den Record prüft;
      die mit `make spec-abdeckung` neu erzeugte [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis) führt
      sie nicht mehr unter „Ohne Nachweis“.

### Abnahme- und Closure-Pflichten

- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8); unabhängige Verifikation belegt die DoD.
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
| Vorlage des `DesignReview`-Records unter `docs/` | neu | Felder nach `SPEC-077` |
| `.harness/skills/reviewer.md` | update | Pflicht des Records bei neuen Ports, Modulen und komplexen Komponenten |
| Prüfskript unter `tools/repo/` mit Beispielen | neu | Vollständigkeit und Vorliegen des Records |
| `repo.mk`, `harness/README.md` §Sensors, `harness/sensors/` | update | Target, Zeile und Sensor-Beschreibung der Prüfung |
| `docs/developer/spec-abdeckung.md` | update | Matrix mit `make spec-abdeckung` neu erzeugt |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Kein Slice in `in-progress/` ändert `.harness/skills/reviewer.md`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Erkennung „neuer öffentlicher Port oder neues Modul“
  braucht einen eigenen Abgleich gegen die Port-Signaturen; der Planner teilt dann in Record mit Vorlage und Prüfung.
- `in-progress` → `open` (blockiert — Carveout?): `SPEC-077` legt nicht fest, wo der Record liegt und was eine
  komplexe Komponente ist; §6 nennt die Frage, und der Slice wartet auf den Architect.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Matrix des Closure-Stands führt `SPEC-077` nicht unter „Ohne Nachweis“, die DoD ist bestätigt, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- „Komplexe Komponente“ hat in `SPEC-077` kein prüfbares Merkmal; die Prüfung erfasst dann nur Ports und Module.
  — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert Skill, Werkzeug und
Vorlagen.

**Vorgelagert — offene Beobachtungen sichten:** Beim Start gegen das [Register](../observations/README.md) zu
sichten; beim Anlegen gesichtet am 2026-12-17, ohne Treffer für Design-Records.

Alle berührten Sub-Areas GF.

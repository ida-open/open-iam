# Slice slice-789: Stände der Vorschau und des Modells im Audit nennen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:**
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
· [LH-FA-12](../../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit)

**Berührte Spec-Stellen:** `SPEC-123` („Ausgewertete Regeln“) · `SPEC-386` Nr. 4 f) · `SPEC-388` Nr. 1 a) und d) — im
Slice nicht geändert; die Form an den Verträgen legt der Architect vorher fest (§4).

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

**Ziel:** Das Audit einer Änderung nennt auch die Regeln, die das Framework schon vor dem Schreiben für berechnete
Attribute ausgewertet hat, und bei der Vergabe und Beendigung einer Rolle das Berechtigungsmodell.

**Schnitt** (2026-12-25, nach dem [Planreview](../../../reviews/2026-12-25-slice-303-plan-review.md), F-2): aus
[slice-303](slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md). Dafür ändern sich zwei Port-Verträge.

**Ist:** Die Vorschau ruft der Wächter in `blf-policy`; weder `PreviewResult` noch `RightsCheck` geben die ausgewerteten
Stände zurück. `AssignmentGate` schreibt das Audit von `ASSIGN_ROLE` und `END_ASSIGNMENT` ohne Berechtigungsmodell.

**Offene Frage an den Architect** (Frage 2): Wie nennt die Prüfung ihre Stände, und was zählt als eine Auswertung?
Empfehlung aus dem Review: `evaluations[]` an `PreviewResult.Values` und an beiden Formen von `RightsCheck`, dort samt
dem Modell; je Objekt und berechnetem Attribut ein Eintrag, gleich wie oft die Vorschau es rechnet.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine `EVALUATE_RULE` der Instanz in `evaluations` —
  [slice-303](slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md).
- Keine Funktionstrennungsregeln in `evaluations` —
  [slice-509](slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md).
- Keine `effects` und kein Decision Trace nach außen —
  [slice-304](slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Vorschau:** `evaluations` nennt jeden Stand, den die Vorschau vor dem Schreiben ausgewertet hat (V1, V3).
- [ ] **Rollenbefehle:** Das Ereignis zu `ASSIGN_ROLE` und `END_ASSIGNMENT` nennt das ausgewertete Berechtigungsmodell
      (V2).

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
| `RightsChangeGuard.kt`, `CalculatedValuePreview` mit `PreviewResult` (`blf-api`), `tools/repo/ports/signaturstand.txt` | update | ausgewertete Stände an den Ergebnissen; Form nach der Festlegung (§4) |
| `RuleGraphCalculationPreview.kt` (`blf-engine`), `ModelRightsChangeGuard.kt` (`blf-policy`) | update | Stände sammeln und weiterreichen |
| `ObjectTransactions.kt` (`blf-engine`), `AssignmentGate.kt` (`open-iam-access`) | update | Einträge in jedes Ereignis |
| Vertragssätze zu Vorschau und Wächter in `blf-testing` samt Doubles | update | V1 bis V3 am Vertrag |
| Einheitsfälle dieser Module, `referenzanwendung/src/durchstich/` | update / neu | Zellen der Matrix |
| `docs/user/betrieb-audit.md` | update | was `evaluations` nennt |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Matrix nach Klassen:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| V1 | Änderung einer Eingabe eines berechneten Attributs bei aktivem Berechtigungsmodell, das es liest | `evaluations` nennt Stand und Regel (`SPEC-123` „Ausgewertete Regeln“ a), `SPEC-386` Nr. 4 f)) | Unit, E2E | `evaluations` nennt allein Validierungen und das Berechtigungsmodell |
| V2 | `ASSIGN_ROLE` und `END_ASSIGNMENT` bei aktivem Berechtigungsmodell, je ausgeführt und abgewiesen | jedes Ereignis nennt das ausgewertete Modell mit Version; ohne aktives Modell keinen Eintrag dazu | Unit | Modell fehlt an einem der Befehle; Modell allein bei `EXECUTED` |
| V3 | wie V1, die Vorschau rechnet dasselbe Attribut vorher, nachher und ohne ruhende Beziehungen | ein Eintrag je Objekt und berechnetem Attribut; Zählung: Festlegung folgt (§4) | Unit | ein Eintrag je Rechnung |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-123` „Ausgewertete Regeln“ a): Bestimmung vor dem Schreiben | V1, V3 |
| ebenda: Modell an Rollenbefehlen | V2 |
| ebenda: `EVALUATE_RULE` der Instanz | Ausnahme: [slice-303](slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md) |
| ebenda: Funktionstrennungsregeln | Ausnahme: [slice-509](slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md) |
| `SPEC-386` Nr. 4 f): Vorschau berechneter Werte | V1 |
| DoD Vorschau / Rollenbefehle | V1, V3 / V2 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Der Architect hat Frage 2 beantwortet, der Text steht in der Spezifikation, und §3
führt V3 ohne „Festlegung folgt“.

**Start** (`next` → `in-progress`): [slice-303](slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md) liegt in
`done/`. Kein Slice in `in-progress/` ändert den Hauptquelltext von `blf-policy` oder nennt in §3
`RuleGraphCalculationPreview.kt` oder `AssignmentGate.kt` (Ort: die Pläne in `in-progress/`). Ein Planreview dieses
Slice liegt unter `docs/reviews/` und ist eingearbeitet, und der Nutzer gibt den Bau eigens frei.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor `wave-004-kern` schließt, damit vor dem ersten Release.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Rollenbefehle (V2) gehen als eigener Slice direkt danach.
- `in-progress` → `open` (blockiert): Eine Auswertung der Vorschau lässt sich keinem Stand zuordnen; der Architect
  entscheidet.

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

- Die Einträge vergrößern jedes Ereignis einer Änderung mit vielen berechneten Attributen — **Ausgang:** bei der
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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-api`, `blf-engine`,
`blf-policy`, `open-iam-access`, das Testkit und die Durchstiche der Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-25, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/tragende-stelle-ohne-fall` und
`BEO-ALL/szenario-der-nachweisliste-ohne-fall`.

Alle berührten Sub-Areas GF.

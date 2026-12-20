# Slice slice-436: Grenze „Feld ohne Felder“ beim ausstehenden Entzug angleichen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** `wave-006-adapter` (geplant, [Roadmap](../in-progress/roadmap.md#nächste-wellen)) — verschoben am 2026-12-19
bei der Einsortierung nach
[slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md): der Start setzt
[slice-554](slice-554-attribute-loeschen-und-verwaltungsrollen-im-keycloak-connector-bauen.md) aus
`wave-006-adapter` voraus.

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Nr. 5).

**Berührte Spec-Stellen:** `SPEC-137` Nr. 11 c) (1) und (3), f) · `SPEC-450` Nr. 2 h).

**Verantwortlich:** —

**Autor:** Claude (Implementer, Befund des Reviews von slice-423). **Datum:** 2026-12-13.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Eine Grenze, die allein im Code steht, bekommt einen Träger. `Revocations.pending` zählt das Entfernen eines
Werts aus einem Feld als Entzug, solange `TargetObject` keine Felder kennt; der Auftrag endet nach der Rechtegrenze ohne
`apply` und ohne ausstehenden Entzug. `SPEC-137` Nr. 11 c) (1) verlangt, dass kein anderer Grund (etwa
`PRIVILEGE_EXCEEDED`) den Auftrag beendet, solange ein Entzug aussteht, und Nr. 11 f) zählt den Wegfall eines Werts als
Entzug. Die Fälle:

- `RevocationsTest`: „Grenze - ein Wert, der aus einem Feld fällt, ist ein Entzug nach outstanding, nicht nach pending“
  (Tag nur für „ein Wegfall zählt als ausstehender Entzug“).
- `FehlerwegeKontoTest`: „Grenze - ein Wert, der aus einem Feld fällt, hält den Auftrag nach einer verbotenen Zuordnung
  nicht offen“ (ohne Tag, weil kein Satz ihn trägt).

Die Stellen sind festgelegt (slice-558 §3, F44): `SPEC-137` Nr. 11 a), c) (1) und f) gelten, wie sie stehen. Das
Ziel führt die Felder mit den Werten des Objekts, und das Entfernen eines Werts aus einem freigeschalteten Feld, das
nicht in `restrictingFields` steht, ist ein Entzug, der in `pending` zählt
([LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) p)); die Änderung eines einschränkenden Felds
ist ein neues Recht (`SPEC-137` Nr. 11 e), f)). Der Slice gleicht den Code an: Er hält den Auftrag nach einer
verbotenen Zuordnung offen, solange ein Wert aus einem Feld fällt, und die zwei Fälle ändern sich mit Tag.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung von `SPEC-253` Nr. 10 c) und seiner Fälle — dort liegt ein anderer Gegenstand, getragen von
  [slice-435](../in-progress/slice-435-zustand-nach-gescheitertem-schreiben-des-kontos-entscheiden.md).
- Kein neuer Fall und keine geänderte Assertion außerhalb dessen, was `SPEC-137` Nr. 11 c) (1) und f) verlangen.
- Keine Änderung an Lastenheft, Spezifikation und Ziel-Schnittstelle — die Stellen sind festgelegt, `attributes` an
  `TargetObject` baut slice-554.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Angleichung: Code und die zwei Fälle stimmen mit `SPEC-137` Nr. 11 c) (1) und f) überein, beide Fälle tragen
  den Tag; die Mutation „Wert aus einem Feld zählt
  nicht als Entzug“ wird in einem eigenen Arbeitsbaum rot gesehen.
- [ ] `make gates` grün; die Stempel sind committet.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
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
| `spec/specification.md` (`SPEC-137` Nr. 11) | read | Constraint; festgelegt in slice-558 (F44) |
| `iam/application/open-iam-provisioning/src/main/` (`Revocations`) | update | Wegfall eines Werts aus einem Feld zählt in `pending` |
| `iam/application/open-iam-provisioning/src/test/` (`RevocationsTest`, `FehlerwegeKontoTest`) | update | die zwei Fälle und ihre Tags |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

- Vor dem Code: `Revocations.goal` setzt die Felder, `pending` zählt Wertentfernungen.
- **Planänderung 2026-12-19** (Planner): Die Festlegung aus slice-558 (F44) ist eingearbeitet; die Lesarten bei
  Aufnahme und die von ihnen abhängigen Zeilen entfallen, der Liefer-Punkt bleibt.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-423` ist geschlossen, und `slice-554` liegt in `done/` (es baut
`attributes` an `TargetObject` nach `SPEC-450` Nr. 2).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Angleichung braucht eine Änderung der Ziel-Schnittstelle über `attributes`
  hinaus; dann trennt der Planner sie ab.
- `in-progress` → `open` (blockiert): slice-554 liegt nicht in `done/`.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Grenze hat einen Träger außerhalb des Codes, Code und Fälle entsprechen ihm, `make gates` ist grün.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der Träger ist ein eigener Gegenstand neben slice-435; beide sind getrennt festgelegt (F43, F44). Ausgang: entfallen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt Kommentare
in Testquellen des Quellsatzes `durchstich`, Stempel und die Matrix dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-13 durchgegangen. Treffer:
`BEO-ALL/test-belegt-nicht-was-sein-name-sagt` — ein Tag ist dieselbe Behauptung wie ein Name, das Review liest ihn
gegen den Wortlaut; `BEO-ALL/zusage-ohne-prueffall` — die Matrix macht sie sichtbar;
`BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet` — die Matrix wird nach dem letzten Merge von `main` neu erzeugt.

Alle berührten Sub-Areas GF.


# Slice slice-379: Ausgangswert eines Neuberechnungsvermerks in seiner Form führen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md).

**Berührte Spec-Stellen:** `SPEC-386` Nr. 9 · `SPEC-388` Nr. 1 d) · `SPEC-001`.

**Verantwortlich:** Claude (Zweig `slice-379`).

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Neuberechnungsvermerk trägt als `baseline` den letzten bestimmten Wert in seiner Form nach `SPEC-001`,
wie `SPEC-386` Nr. 9 es sagt, auch eine Liste. `RecalculationRightCheck.block` legt für einen blockierten Listenwert
einen Vermerk an, statt mit `POLICY_UNAVAILABLE` abzubrechen, und die Vorschau nach `SPEC-388` Nr. 1 d) liefert für
diesen Wert die `baseline` als Vorherwert.

Herkunft: [slice-326](../done/slice-326-vorschauvertrag-berechneter-objektwerte-festlegen.md) §7, Verifikation
H-2. Heute ist `RecalculationBlock.baseline` in `blf-api` (`Persistence.kt`) `TypedValue?`; `PortableRecalculationBlock`
führt denselben Ausgangswert schon als `ObjectValue?`. Ein blockierter Listenwert erreicht die Vorschau nie, weil der
Weg davor endet; die Zusage „auch eine Liste“ der Vorschau gilt für ihn nur deshalb.

Zuerst legt ein **Architect-Durchgang** fest, welcher der beiden Typen den Vermerk in `RecalculationRightCheck` trägt:
`RecalculationBlock.baseline` wird `ObjectValue?`, oder die Rechteprüfung schreibt und liest den portablen Vermerk.
Eine ADR nur, wenn der Weg Modulgrenzen oder Schichtung ändert.

**Zustandsraum:** Der Vorherwert des Attributs mit den Ständen abwesend, `UndeterminedValue`, Einzelwert, `IntegerList`,
`TextList`, `DecimalList`; je Stand ohne und mit bestehendem Vermerk. Erwartet nach `SPEC-386` Nr. 9: Ohne Vermerk ist
`baseline` der Vorherwert in seiner Form, `null` bei abwesend und bei `UndeterminedValue`; mit Vermerk bleibt dessen
`baseline`. Je Zelle zusätzlich die Vorschau: `before` ist die `baseline`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung der Bedingungen, unter denen ein Vermerk entsteht oder endet — `SPEC-386` Nr. 9 (1) bis (4) bleiben;
  der Slice ändert allein die Form des Ausgangswerts.
- Kein `toString` der Listenwerte — `BEO-ALL/fehlermeldung-ohne-werte`, ohne Träger unter der Schwelle.
- Keine Fälle am Guard über die Vorschau —
  [slice-331](../done/slice-331-rechtewaechter-und-aenderungsvergleich-der-policy-belegen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Festlegung: Der Vermerk der Rechteprüfung trägt `baseline` als `ObjectValue?` nach der Entscheidung des
      Architects; `blf-api` und der Signaturstand (`make port-signaturen-check`) folgen.
- [ ] Vermerk: Fälle zu `RecalculationRightCheck` je Zelle der Matrix aus §1, Erwartungen aus `SPEC-386` Nr. 9; die
      Speicher-Umsetzungen schreiben und lesen einen Listenwert in seiner Form, mit Vertragsfall. Die Verzweigung nach
      der Wertform in `block` ist mutiert und rot, in einem eigenen Arbeitsbaum des committeten Stands (`AGENTS.md` §6).
- [ ] Vorschau: Ein Fall in `RuleGraphCalculationPreviewTest` liefert für einen blockierten Listenwert die `baseline`
      als `before`, in beiden Sichten.
- [ ] `make gates` grün; die Closure fährt die bestehenden E2E-Targets nach
      [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b).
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
| `blf/ports/blf-api/` (`Persistence.kt`, `RecalculationBlock`) | update | Form von `baseline` nach der Festlegung |
| `blf/core/blf-engine/src/main/` (`RecalculationRightCheck`) | update | Vermerk für jede Wertform |
| `blf/core/blf-engine/src/test/` | update | Fälle je Zelle der Matrix, Fall der Vorschau |
| Speicher von `RecalculationBlock` (`blf-testing`, PostgreSQL) | update | Listenwert schreiben und lesen |
| `tools/repo/ports/signaturstand.txt` | update | `make port-signaturen-schreiben` |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

- Vor dem Code: §3 trägt die Matrix aus §1 mit der Erwartung je Zelle und ihrer Spec-Stelle.
- Vor dem Code: Aufrufer von `RecalculationBlock.baseline` außerhalb von `blf-engine` mit `git grep` zählen; die
  Tabelle folgt dem Ergebnis.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-326](../done/slice-326-vorschauvertrag-berechneter-objektwerte-festlegen.md) liegt in `done/`;
kein Slice, der `RecalculationRightCheck` ändert, liegt in `in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die gespeicherten Vermerke in PostgreSQL brauchen eine
  Migration ihrer Kodierung; dann trägt ein eigener Slice sie.
- `in-progress` → `open` (blockiert): Der Architect verlangt eine Entscheidung, die eine Accepted-ADR ablöst.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, und die Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Bestehende Vermerke tragen eine Kodierung, die die neue Form nicht liest; die Umstellung braucht dann einen Weg für
  den Bestand.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt `blf-api`, `blf-engine`
und die Speicher-Umsetzungen.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-11 durchgegangen. Treffer:
`BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus` (offen) — der Befund selbst; `BEO-ALL/tragende-stelle-ohne-fall`
(verkörpert) — die Verzweigung nach der Wertform braucht einen roten Fall je Zelle.

Alle berührten Sub-Areas GF.

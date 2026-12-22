# Slice slice-417: Vermerk des Verwerfens mit der nächsten Berechnung enden lassen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle. Vorgesehen für `wave-014-nachtraege-am-kern` (Zeile der
[Roadmap](../in-progress/roadmap.md#nächste-wellen), noch nicht eröffnet).

**Bezug:** [ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) ·
[ADR-0083](../../adr/0083-verwerfen-quarantaenierter-neuberechnungsauftraege-mit-unbestimmtem-wert.md) ·
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell).

**Berührte Spec-Stellen:** `SPEC-386` Nr. 9 a) (4) · `SPEC-441` Nr. 6 i).

**Verantwortlich:** —

**Autor:** Claude (Implementer, aus dem Review von
[slice-379](../done/slice-379-ausgangswert-eines-neuberechnungsvermerks-in-seiner-form-fuehren.md) F-1 und F-5).
**Datum:** 2026-12-13.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Vermerk des Verwerfens (ohne Eingaben, `SPEC-386` Nr. 9 a) (4)) endet mit der nächsten
zurückgeschriebenen Berechnung des Attributs. Die Engine behält ihn heute (`RecalculationRightCheck`, die Bedingung
von `retained`), solange die Berechnung von `baseline` abweicht: In einer Probe des Reviews von slice-379 bleibt der
Vermerk nach einer erlaubten Berechnung bestehen, und das Attribut bleibt `UndeterminedValue`. Wirkt die Berechnung zu
Gunsten, entsteht stattdessen ein Vermerk nach (1) bis (3), wie die Spezifikation es verlangt.

**Bedingung des Starts:** Ein Erzeuger des Vermerks des Verwerfens liegt im Hauptcode. Heute schreibt ihn allein das
Testdouble von `RecalculationJobPort`; ohne Erzeuger tritt der Fehler nicht auf, und ein Fall dazu hätte keinen Aufbau
außerhalb des Doubles.

**Zweiter Gegenstand, eine Entscheidung:** Ein Speicher ohne `PortableRecalculationBlocks` führt allein `TypedValue`;
die Engine schreibt für ihn bei einem Listenwert keinen Vermerk, sondern endet mit `POLICY_UNAVAILABLE`
(`SPEC-441` Nr. 6 i)). Das Ziel von slice-379 („statt mit `POLICY_UNAVAILABLE` abzubrechen“) gilt für jeden Speicher
mit dem portablen Zugang, und beide Speicher der Komposition führen ihn. Dieser Slice entscheidet, ob die Ausnahme der
Zusage „auch eine Liste“ genügt: entweder als benannte Grenze mit Ausgang in der Closure-Notiz, oder die Spezifikation
macht den portablen Zugang für jeden Speicher der Komposition zur Pflicht.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Erzeuger des Vermerks des Verwerfens — er gehört zur Folge von
  [ADR-0083](../../adr/0083-verwerfen-quarantaenierter-neuberechnungsauftraege-mit-unbestimmtem-wert.md) und ist die
  Bedingung des Starts, nicht sein Inhalt.
- Keine Änderung der Form des Ausgangswerts oder des portablen Zugangs — beides liegt mit slice-379 vor.
- Kein neuer Adapter ohne `PortableRecalculationBlocks` — die Entscheidung des zweiten Gegenstands betrifft die
  Spezifikation, nicht einen Adapter.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Ein Vermerk ohne Eingaben endet mit der nächsten zurückgeschriebenen Berechnung; Fälle je Stand nach einer
      Matrix in §3 (Berechnung erlaubt, zu Gunsten, gleich `baseline`); die Mutation, die `block.inputs.isEmpty()` aus
      `retained` löscht, macht einen Fall rot, und jeder Teil der Bedingung hat eine eigene Mutation. Dieselben
      regulären Fachfälle beobachten die Urhebermenge der konkret geschriebenen Position beim Ende bzw. Setzen des
      Vermerks nach SPEC-386 Nr. 9 a) und SPEC-402 Nr. 7 c) (2), gemeinsam mit der jeweils geschuldeten
      Auftrags- und Attributwirkung. Der vorhandene Schreibvertrag folgt SPEC-441 Nr. 4 g) (2).
- [ ] Die Entscheidung zum Speicher ohne portablen Zugang steht in der Spezifikation oder in der Closure-Notiz als
      benannte Grenze mit Ausgang.
- [ ] `make gates` grün; ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die
      bestehenden E2E-Targets nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b);
      `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-engine/src/main/` (`RecalculationRightCheck`) | update | Bedingung von `retained` für einen Vermerk ohne Eingaben |
| `blf/testing/blf-testing/src/test/` (`RecalculationBlockBaselineTest`, `BlockBaselineWorld`) | update | Fälle zum Vermerk des Verwerfens |
| `spec/specification.md` (`SPEC-441` Nr. 6 i), Historie) | update (bedingt) | Entscheidung zum Speicher ohne portablen Zugang |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`open` → `next`): Ein Erzeuger des Vermerks des Verwerfens liegt im Hauptcode (Bedingung in §1). Nach
heutigem Plan ist das das Verwerfen aus
[slice-522](slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md).

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-585](slice-585-tilgung-bei-nicht-gelungener-neuberechnung-beenden.md) beginnt; dort endet nach einer Löschung
ein solcher Vermerk mit der gelungenen Neuberechnung (`SPEC-998` Nr. 4 b)).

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

- Der Erzeuger des Vermerks des Verwerfens ändert die Form des Vermerks (etwa `inputs`); dann gilt die Matrix aus §3
  nach seiner Form, nicht nach der des Doubles.
- Ein bestehender Vermerk ohne Eingaben, der aus der Zeit vor diesem Slice stammt, endet mit der nächsten Berechnung;
  das ist die Zusage der Spezifikation, kein Verlust.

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

Offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`).

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-13 gesichtet. Treffer: keiner.

Alle berührten Sub-Areas GF.

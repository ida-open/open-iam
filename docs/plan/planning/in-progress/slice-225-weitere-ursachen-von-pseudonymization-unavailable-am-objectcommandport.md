# Slice slice-225: Weitere Ursachen von `PSEUDONYMIZATION_UNAVAILABLE` am `ObjectCommandPort`

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute);
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung);
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) (Scope);
[ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md);
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-236` Nr. 5, Nr. 7 a) und Nr. 8 · `SPEC-246` · `SPEC-237` Nr. 4 · `SPEC-242`
(`PSEUDO-E2E-011`) · `SPEC-443` Nr. 3

**Verantwortlich:** Codex (Zweig `slice-225`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Herkunft:** `slice-218`, §3 „Benannt statt gebaut“, Review- und Verifikationsbericht von `slice-218` (F-3, V-1, V-3).

**Ziel:** Die Ursachen von `PSEUDONYMIZATION_UNAVAILABLE` am `ObjectCommandPort`, die `slice-218` benannt statt gebaut
hat, haben Fälle: der Ausfall eines Aufrufs von Provider oder Tresor (`PSEUDO-E2E-011`, erste Hälfte; `SPEC-236` Nr. 5
und Nr. 8), der Vorrang der Siegelzeile (`SPEC-236` Nr. 7 a): neuer Schlüssel aktiv, Abgleich noch nicht gelaufen, und
die Wiederverwendung eines Tokens ohne aktiven `VAULT`-Schlüssel, die die Spezifikation ausdrücklich mit
`UNAVAILABLE` entscheidet), die zurückgerollte Siegelung (`SPEC-246`), der zweimal doppelte Suchschlüssel
(`SPEC-237` Nr. 4) und die Wiederholung mit vernichtetem `MAC`-Schlüssel der Aufzeichnung (`SPEC-443` Nr. 3). Es fehlt
ein Double, das eine Siegelzeile führt, Aufrufe von Provider und Tresor scheitern lässt und Eindeutigkeit der
Suchschlüssel oder Regeln als Aufbau kennt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Entscheidung von `G-218-1` bis `G-218-4` (Verfügbarkeit nach `SPEC-236` Nr. 5, Reihenfolge nach `SPEC-440`
  Nr. 5 c)) — Spezifikation und Architect, `slice-169`; dieser Slice ändert keine Stelle der Spezifikation.
- Der Tresoreintrag, das Ereignis und das Log von `PSEUDO-E2E-011` — am Port nicht sichtbar; Prüfung am Kern und
  Szenarien mit dem Tresor, `wave-004-kern` (Audit und Outbox wie in `slice-170` §1).
- Die Zahl 2^32 selbst — der Provider zählt (`SPEC-246`), das Framework zählt nicht; die Fälle prüfen am Rest.
- Umsetzung von Siegelung und Schlüsselbestand im Kern — `wave-004-kern`; hier Fälle gegen Testdoubles.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Die Fixture und das Double von `ObjectPortFixture` und `MemoryObjectPseudonyms` führen eine Siegelzeile
      (Schlüssel der Zeile), lassen einen Aufruf von Provider oder Tresor scheitern und kennen Eindeutigkeit der
      Suchschlüssel und das Zurückrollen einer Siegelung als Aufbau.
- [ ] Je Ursache ein Fall mit `PSEUDONYMIZATION_UNAVAILABLE` ohne Wirkung am Objekt, rot gegen ein Double mit
      Verletzung (Katalog `ObjectPortDefect`): Ausfall von Provider und Tresor, Vorrang der Siegelzeile (auch
      Wiederverwendung ohne aktiven `VAULT`-Schlüssel), zurückgerollte Siegelung, zweimal doppelter Suchschlüssel.
- [ ] Die Wiederholung mit vernichtetem `MAC`-Schlüssel der Aufzeichnung hat einen Fall (`SPEC-443` Nr. 3), und der
      Teil-Vermerk von `OCP-SC-17` bis `-19` nennt, was nach diesem Slice noch fehlt.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/testing/blf-testing/src/main` (`ObjectPortFixture`, `ObjectPseudonymScenarios`) | update | Aufbau: Siegelzeile, Ausfall von Provider und Tresor, Eindeutigkeit der Suchschlüssel, zurückgerollte Siegelung; Fälle ab `OCP-SC-20` |
| `blf/testing/blf-testing/src/test` (`memory/MemoryObjectPseudonyms`, `memory/ObjectPortDefect`, `ObjectPortViolationTest`) | update | Double: Siegelzeile und Ausfälle; Einbauten je Zusage mit Erwartungsmenge |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

Der Implementer ergänzt die Zeilen und die Orakel je Fall aus `SPEC-236` Nr. 5, Nr. 7 a) und Nr. 8, `SPEC-246`,
`SPEC-237` Nr. 4 und `SPEC-443` Nr. 3; Lesarten, die die Spezifikation nicht entscheidet, gehen als Lücke an den
Architect und bekommen einen Träger als Datei, nicht als „Vorschlag“.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-218` liegt in `done/`, `slice-169` hat `G-218-1` bis `G-218-4`
entschieden (die Spezifikation auf `main` trägt sie), und kein Slice, der dieselben Dateien in `blf-testing` ändert,
liegt in `in-progress/` (`slice-216` bis `slice-219` und `slice-176` laufen nacheinander).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Siegelzeile und Ausfälle verlangen je einen Umbau des
  Doubles; der Slice teilt sich dann nach Ursache.
- `in-progress` → `open` (blockiert — Carveout?): `SPEC-236` Nr. 5, Nr. 7 oder Nr. 8 ändert sich vor dem Start.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die zurückgerollte Siegelung oder der zweimal doppelte Suchschlüssel ist am `ObjectCommandPort` nicht herstellbar
  und steht als Teil-Vermerk — **Ausgang:** bei Closure.
- Die Antwort zu `G-218-4` ändert das Orakel von `OCP-SC-17` nach dem Start — **Ausgang:** bei Closure.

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

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen: `BEO-ALL/spec-luecke-ohne-traeger` (offen):
jede Lücke, die der Lauf findet, bekommt einen Träger als Datei; `BEO-ALL/pflichtfall-widerspricht-der-zusage`
(offen): ein Orakel bleibt innerhalb der Festlegung; `BEO-ALL/tragende-stelle-ohne-fall` (verkörpert): je Sicherung ein
Fall, der unter ihrem Bruch rot wird.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

# Slice slice-414: Fall zum vollen Puffer unter Last stabil machen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** keine; die Aufnahme entscheidet der Planner.

**Bezug:** [ADR-0106](../../adr/0106-steuerbare-uhr-im-testkit.md) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität).

**Berührte Spec-Stellen:** keine; der Gegenstand ist der Aufbau eines Falls.

**Verantwortlich:** Claude (Zweig `slice-414`).

**Autor:** Claude (Planner, aus der Closure von
[slice-361](../done/slice-361-struktur-der-modellregeln-festlegen.md) §7). **Datum:** 2026-12-13.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Fall `EngineContractsTest` „nach dem Fall haelt ein voller Puffer keinen Aufrufer des Testdoubles mehr“
wird unter Last nicht mehr rot, ohne seine Aussage zu verlieren: Nach dem Fall `OBS-CT-03` hält
`MemoryObservability` mit `BLOCKS_WHEN_FULL` keinen Aufrufer mehr.

Der Fall war zweimal unter Gate-Last rot und im nächsten Lauf auf demselben Stand grün
(`BEO-ALL/flackernder-fall-unter-last`, Belege slice-401 und slice-361). Im zweiten Fund hielt der dritte von vier
Aufbauten nach dem Warten von `RELEASE` (5 s Wandzeit) noch einen Aufrufer (`[0, 0, 1, 0]`). Das Warten auf die Freigabe
und die Schranke von `ManualContractClock` messen Wandzeit, und die Arbeit der gestarteten Fäden zählt in sie hinein
(Review von slice-401 F-4). Eine größere Schranke vergrößert nur den Abstand zur Last.

Zuerst klärt ein Durchgang die Ursache: Gibt `close` den Aufrufer erst verzögert frei, oder kommt der wartende Faden
unter Last nicht rechtzeitig zum Zug? Danach folgt der Fall einem Warten, das an ein Ereignis gebunden ist (Freigabe
gemeldet, Faden beendet), nicht an eine Wandzeit.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung an [ADR-0106](../../adr/0106-steuerbare-uhr-im-testkit.md) oder an `ManualContractClock` über diesen
  Fall hinaus — braucht die Lösung das, gehört sie in eine Folge-ADR und einen eigenen Slice.
- Keine anderen Fälle mit Fäden im Testdouble (`BEO-ALL/testdouble-beendet-seine-faeden-nicht`) — sie sind ohne Fund
  unter Last; ein zweiter Fund hier wird dort Beleg, nicht Umfang.
- Kein Anheben von `RELEASE` als Lösung — das verschiebt die Grenze, nicht die Kopplung.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Die Ursache des Funds `[0, 0, 1, 0]` ist in §3 benannt und mit einem Lauf unter künstlicher Last belegt.
- [ ] Der Fall wartet auf ein Ereignis statt auf eine Wandzeit; eine Mutation, die `close` einen Aufrufer weiter halten
      lässt, macht ihn rot; zehn Läufe des Test-Tasks unter Last sind grün.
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
| `blf/testing/blf-testing/src/test/` (`EngineContractsTest`) | update | Warten des Falls |
| `blf/testing/blf-testing/src/testFixtures/` (`MemoryObservability`) | update (bedingt) | nur, wenn die Freigabe ein Signal braucht |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`open` → `next`): Kein Slice, der `blf-testing/src/testFixtures/` ändert, liegt in `in-progress/`.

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

- Der Fall verliert beim Umbau seine Aussage (Freigabe nur behauptet); die Mutation in der DoD hält dagegen.
- Die Ursache liegt im Double, nicht im Fall; dann ändert sich `MemoryObservability`, und
  `EngineContractViolationTest` muss vorher und nachher dieselbe Sollmenge treffen.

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

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-13 gesichtet. Treffer:
`BEO-ALL/flackernder-fall-unter-last` (verkörpert) — Anlass dieses Slice;
`BEO-ALL/testdouble-beendet-seine-faeden-nicht` (offen, 1×) — Fäden des Doubles enden mit `close`.

Alle berührten Sub-Areas GF.

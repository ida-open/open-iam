# Slice slice-773: Warten über Zwischenwerte mit Frist

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) ·
[ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) Nr. 4 ·
[ADR-0167](../../adr/0167-ende-des-wartens-bei-fremder-aenderung.md) Nr. 2 und Nr. 3

**Berührte Spec-Stellen:** `SPEC-401` Nr. 4 a) (4), (5) und (7), h) dreizehntens · `SPEC-124` (`blockWaits`) ·
`SPEC-004` (`lastCode`) · `SPEC-386` Nr. 6, Nr. 8 e) und Nr. 9 a) (1) — gelesen, nicht geändert.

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

**Ziel:** Schreibt ein Prozess eine Angabe, die erst über andere berechnete Werte in ein gelesenes Attribut eingeht,
wartet er, bis seine Schreibung dort angekommen ist. Laufende Änderungen anderer verlängern das Warten nicht über die
Frist hinaus.

**Warum ein eigener Slice:** [slice-767](slice-767-neuberechnung-vor-der-standwahl-abwarten.md) wartet allein auf
Aufträge unmittelbar aus der eigenen Schreibung oder einer Aktivierung. Über Zwischenwerte braucht der Schritt zugleich
die Frist aus [slice-652](slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md); ohne sie könnte ein Einzelner
den eigenen Entzug ohne Ende aufschieben.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Warten auf die Aufgabe eines Vermerks und keine eigene Frist —
  [slice-652](slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md) baut beides; dieser Slice wendet dieselbe
  Frist auf Zwischenwerte an.
- Kein neues Feld am Datenmodell — `contributions`
  ([slice-618](slice-618-neu-geschriebene-eingaben-eines-vermerks-festhalten.md)), `ownWrites`
  ([slice-653](slice-653-stand-je-eigener-schreibung-an-der-instanz-festhalten.md)), `attributeIds`
  ([slice-626](slice-626-attribute-und-stand-am-aktivierungsauftrag-fuehren.md)) und `blockWaits`
  ([slice-652](slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md)) bestehen dann.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Zwischenwerte:** Der Schritt wartet in jeder Stufe auf offene Einträge und Aufträge, die einen Beitrag der
      eigenen Schreibung nennen, und fragt die Stufen von der geschriebenen Position zum Attribut hin ab (Z1 bis Z7,
      Z9).
- [ ] **Frist:** Nach acht solchen Durchläufen und einer festgestellten fremden Änderung wartet er nicht länger, außer
      in den Fällen aus (4); danach liest N das Attribut wie eines mit `UndeterminedValue` (Z10 bis Z13).
- [ ] **Aktivierung:** Ein Aktivierungsauftrag hält den Schritt nur auf, wenn er das gelesene Attribut in `attributeIds`
      nennt oder das Feld fehlt (Z8).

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
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/`: Abfrage aus [slice-642](../in-progress/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md) und [slice-767](slice-767-neuberechnung-vor-der-standwahl-abwarten.md); ihr Port in `blf-api`, `signaturstand.txt` | update | offene Einträge und Aufträge jeder Stufe mit Beiträgen; `attributeIds` des Aktivierungsauftrags |
| Klasse für das Warten aus [slice-767](slice-767-neuberechnung-vor-der-standwahl-abwarten.md) mit der Frist aus [slice-652](slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md) (`blf-process`) | update | Stufenfolge der Abfrage, Frist für Zwischenwerte |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessStandwahl.kt` | update | N nach der Frist wie `UndeterminedValue` (Z12) |
| neue Klasse für Z1 bis Z13 in `blf-process`; Fall zur Abfrage in `blf-engine` und im Testkit | neu / update | Zellen der Stufe Unit |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/ProzessStandwahlPostgresTest.kt` | update | Zellen der Stufe E2E |
| `docs/user/auftraege-und-warteschlangen.md` | update | Warten über mehrere berechnete Werte und sein Ende |
| `tools/repo/process-proof/soll.tsv` | update | Sollform der geänderten Klassen; das Delta wird vor dem Fortschreiben gelesen |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Matrix nach Klassen** (`s` und `q` gehen in `m` ein, `m` in `k`; bei „nein“ von `k` endet eine Rolle von U, bei „ja“
erhält U eine andere; O ist die Ereignisgrundlage, N der gesperrte Stand):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| Z1 | dreizehntens: Prozess schreibt `s`; der erste Auftrag ist fertig; a) der Eintrag von `m` nennt noch keine Aufträge, b) der Auftrag für `k` in `PENDING`, c) in `IN_PROGRESS`, d) fertig; je in einem und in zwei Paketen, je am `APPLY_COMMAND` und am `EVALUATE_RULE` | a) bis c) wartet; d) Wirkung allein nach dem neuen `k` | Unit, E2E | nur eine Stufe; Eintrag ohne Aufträge gilt als fertig |
| Z2 | drei Stufen; `m` an einem verbundenen Objekt | wartet bis zur letzten Stufe | Unit | nur das auslösende Objekt; nur zwei Stufen |
| Z3 | wie Z1, U ändert vor jedem Durchlauf `q` | das Warten endet, sobald der Auftrag mit der eigenen Schreibung `k` gerechnet hat, auch wenn weitere Aufträge aus `q` offen sind | Unit, E2E | jeder Eintrag von `m` hält an |
| Z4 | Änderung an `q` wird gerechnet, während der Eintrag von `s` noch offen ist: Der Eintrag von `m` nennt beide Beiträge | wartet auch auf dessen Auftrag | Unit | allein Einträge mit genau einem Beitrag zählen |
| Z5 | jemand schreibt `s` nach dem Prozess; allein dessen Eintrag ist offen: gleiche Stelle, andere `revision` | wartet nicht | Unit | allein die Stelle wird verglichen |
| Z6 | `m` bleibt nach dem ersten Auftrag gleich | wartet nur auf den ersten Auftrag | Unit | wartet auf einen Eintrag, den es nicht gibt |
| Z7 | Eintrag ohne `contributions`; Instanz ohne `ownWrites`; Folgeauftrag in `QUARANTINED`; mit `lastCode` `POLICY_LIMIT_EXCEEDED` | wartet nicht; bei den beiden letzten zählen seine `causes` für O und N | Unit | je Lage: wartet; `causes` fehlen |
| Z8 | Aktivierungsauftrag mit `attributeIds`: nennt das gelesene Attribut; nennt es nicht; Feld fehlt | wartet; wartet nicht; wartet | Unit | `attributeIds` übergangen; fehlend gilt als leer |
| Z9 | der erste Auftrag wird zwischen zwei Abfragen fertig und legt dabei den Eintrag von `m` an | wartet | Unit, E2E | Zwischenwert zuerst abgefragt |
| Z10 | offen gebliebener Eintrag: Aus `s` entstanden zwei Aufträge, der für `m` ist fertig, ein unbeteiligter a) steht in `QUARANTINED`, b) trägt `lastCode` `POLICY_LIMIT_EXCEEDED`; U ändert `q` vor jedem Durchlauf | acht Durchläufe `WAIT`, `blockWaits` zählt; im neunten endet die Rolle mit `REVOKED_IN_DOUBT`; U erhält keine andere | Unit, E2E | keine Frist für Zwischenwerte; Frist zählt `stepDeferrals` |
| Z11 | gleicher Stand: Kein Modell liest `k`, der Rechtezähler steigt nicht; U schreibt `s` vor jedem Durchlauf | wie Z10 | Unit | Frist verlangt eine höhere `revision` als Beleg |
| Z12 | nach der Frist trägt `k` noch den alten, bestimmten Wert, die Folgen stehen aus: a) O führt zu einem Entzug; b) als nächster Befehl kommt allein eine Zuweisung an U oder einen Dritten in Betracht; c) der alte Wert auf N ergäbe eine Zuweisung; d) der Entzug beendete ein Verbot zu Gunsten dessen, der geändert hat | a) Entzug; b) und c) keine Rolle, Ausgang nach (7); d) abgewiesen, keine Wirkung; je am `APPLY_COMMAND` und am `EVALUATE_RULE`; `k` und seine Version am Objekt unverändert | Unit | N wirkt mit dem alten Wert; `UndeterminedValue` wird gespeichert |
| Z13 | Frist gilt nicht: a) keine fremde Änderung festgestellt; b) der erste Auftrag aus der eigenen Schreibung steht aus; c) der Folgeauftrag endete zuletzt mit `POLICY_UNAVAILABLE`; je mehr als acht Durchläufe | wartet weiter; b) `blockWaits` bleibt ohne Wert | Unit | je Grund: er wird übergangen |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-401` Nr. 4 a) (4) „Zwischenwerte“: jede Stufe, auch andere Objekte | Z1, Z2 |
| Beitrag der eigenen Schreibung nach Stelle und `revision`; fremder hält nicht auf | Z3, Z4, Z5 |
| Bestand ohne `contributions` oder `ownWrites`; kein Eintrag | Z7, Z6 |
| `attributeIds` | Z8 |
| Quarantäne und `lastCode` | Z7 |
| Reihenfolge der Abfragen über die Stufen | Z9 |
| Frist für Folgen eines Zwischenwerts; wann sie nicht gilt; `SPEC-124`, `blockWaits` | Z10, Z11, Z13 |
| nach der Frist wie `UndeterminedValue`; (7) | Z12 |
| `SPEC-401` Nr. 4 h), dreizehntens | Z1, Z3, Z6, Z10, Z11 |
| [ADR-0167](../../adr/0167-ende-des-wartens-bei-fremder-aenderung.md) Nr. 2: Frist bei fremder Änderung, Quarantäne und Ausfall | Z10, Z11, Z13 |
| [ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) Nr. 4: Warten auf die Neuberechnung aus der eigenen Schreibung | Z1, Z2 |
| [ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) und [ADR-0167](../../adr/0167-ende-des-wartens-bei-fremder-aenderung.md), Fitness Function | Ausnahme: ihre Zeilen tragen [slice-767](slice-767-neuberechnung-vor-der-standwahl-abwarten.md) und [slice-652](slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md); Zwischenwerte nennen sie nicht eigens |
| DoD Zwischenwerte / Frist / Aktivierung | Z1 bis Z7, Z9 / Z10 bis Z13 / Z8 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-652](slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md) liegt in
`done/`, damit auch [slice-767](slice-767-neuberechnung-vor-der-standwahl-abwarten.md),
[slice-643](slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md),
[slice-653](slice-653-stand-je-eigener-schreibung-an-der-instanz-festhalten.md),
[slice-627](slice-627-aenderungen-gefuehrter-stellen-in-vermerke-eintragen.md),
[slice-618](slice-618-neu-geschriebene-eingaben-eines-vermerks-festhalten.md) und
[slice-626](slice-626-attribute-und-stand-am-aktivierungsauftrag-fuehren.md). Kein Slice in `in-progress/` ändert den
Hauptquelltext von `blf-engine` oder nennt in §3 `ProcessStandwahl.kt` oder `ProcessKernel.kt` (Ort: die Pläne in
`in-progress/`). Ein Planreview dieses Slice liegt unter `docs/reviews/` und ist eingearbeitet, und der Nutzer gibt den
Bau eigens frei.

**Bindung nach außen:** Dieser Slice liegt vor dem ersten Release (`wave-008-release`) in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Z8 geht als eigener Slice vor diesen; bis dahin zählt jede Aktivierung.
- `in-progress` → `open` (blockiert): Der Bau findet eine Lage, die (4) oder (5) nicht nennt; der Architect entscheidet.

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

- **Nicht feststellbare Änderung:** Die Frist setzt voraus, dass die fremde Änderung feststeht. Ändert jemand ein
  verbundenes Objekt und steigt der Rechtezähler nicht, steht sie erst nach `DERIVATION_CLOCK_MARGIN` (1 h) fest; so
  lange kann sich ein Entzug verzögern. Ist eine Quellmenge `unknown` oder bildet sie den Pfad der Regel nicht ab, steht
  die Änderung nie fest; der Schritt wartet dann, solange jemand weiter ändert, und meldet das mit
  `RECALCULATION_PENDING`. [ADR-0167](../../adr/0167-ende-des-wartens-bei-fremder-aenderung.md) nimmt das schon hin. —
  **Ausgang:** bei der Closure.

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
`blf-process`, das Testkit und die Tests der Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-25, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/tragende-stelle-ohne-fall` und
`BEO-ALL/dod-sagt-ungebautes-zu`.

Alle berührten Sub-Areas GF.

# Slice slice-171: Szenarien der Driving Ports ohne Träger und `OWN-ADAPTER-02`

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:**
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework);
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[ADR-0007](../../adr/0007-deploymentunabhaengiges-framework.md),
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-299` · `SPEC-025` · `SPEC-456` · `SPEC-336` · `SPEC-357` · `SPEC-403` · `SPEC-102` ·
`SPEC-279`

**Verantwortlich:** Claude Code (Maschine w3, Zweig `slice-171`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Driving Ports `BusinessLogicRuntime`, `AllowlistPort`, `OperatorBindingPort` und
`UndeterminedValuePort` führen Contract-Szenarien im Testkit `blf-testing`, die gegen ein Testdouble laufen und unter
Mutation rot werden; und der Beispiel-Adapter `OWN-ADAPTER-02` (`SPEC-299` Nr. 5) besteht sie einmal vertragskonform und
fällt einmal mit eingespielter Abweichung des Ergebnisses im betroffenen Szenario.

`SPEC-299` Nr. 2 b) verlangt die Szenarien je Driving Port, und die Abschnitte `SPEC-025`, `SPEC-336`, `SPEC-357` und
`SPEC-403` nennen keine; `slice-140` baut die Szenarien der übrigen Driving Ports (`BackgroundWorkPort`,
`RecalculationJobPort`, `FrameworkLifecycle`) und führt diese vier als „benannt statt gebaut, kein Träger“. Der
Slice leitet die Szenarien aus Wirkung und Fehlern des jeweiligen Abschnitts ab, nach dem Muster von `slice-140`
(Fixture-Kennung `<KÜRZEL>-SC-nn`, `portId` je Port, Katalog der Verletzungen je Zusage); Kennungen, die die
Spezifikation nicht festlegt, wählt der Plan und nennt sie als Lücke (Träger: `slice-173`, G-7).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `REG-E2E-017` (`analyzeDependencies`) — braucht die Regelsprache, `wave-004-kern`; der Port liefert sie erst mit
  der Umsetzung.
- `ISO-08` und `ISO-09` (`SPEC-304` Nr. 1) — `slice-152`, weil `ISO-09` die Mandantenverwaltung aufruft.
- Umsetzung der vier Ports in `blf-engine`, `blf-catalog`, `blf-security` — `wave-004-kern`.
- Szenarien von `BackgroundWorkPort`, `RecalculationJobPort` und `FrameworkLifecycle` — `slice-140`.
- Die Formen, die `slice-173` an den Architect gibt (`OperatorBinding`, `UndeterminedPreview`, `ValidationResult`):
  der Slice fragt sie nicht ab, wo die Spezifikation sie nicht nennt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Je Port ein Satz Szenarien mit Fixture-Kennung und `portId`, im Gerüst von `slice-134` grün gegen ein
      vertragskonformes Testdouble und rot gegen eines mit Verletzung (je Szenario mindestens eine, die es und nur die
      Szenarien färbt, die dieselbe Zusage prüfen); ein Teil, den die Szenarien nicht prüfen, steht als Teil-Vermerk.
- [ ] `OWN-ADAPTER-02`: Beispiel-Adapter für `BusinessLogicRuntime` in einem Testprojekt, das nur veröffentlichte
      Artefakte trägt; vertragskonform bestehen alle Szenarien, mit Abweichung des Ergebnisses schlägt das betroffene
      Szenario fehl.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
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
| `blf/testing/blf-testing/src/main` | neu | Szenarien und je eine Fixture-Schnittstelle der vier Ports |
| `blf/testing/blf-testing/src/test` | neu | Testdoubles (`memory/`), Katalog der Verletzungen, Einstieg, Prüfung der Verletzungen; `ContractGateTest` nimmt die Ports auf |
| Testprojekt des Beispiel-Adapters (Ort legt der Implementer fest, `SPEC-299` Nr. 5) | neu | `OWN-ADAPTER-02`; nur veröffentlichte Artefakte als Abhängigkeit |
| `harness/README.md`, `docs/developer/bauen-und-testen.md` | update | Zeile von `make contract-test` nennt die Szenarien ohne Zahl (`AGENTS.md` §4) |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

Der Implementer ergänzt die Szenario-Tabelle (Kennung, `portId`, Quelle) nach seiner Lesung von `SPEC-025`,
`SPEC-456`, `SPEC-336`, `SPEC-357`, `SPEC-403`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-140` liegt in `done/` (Gerüst und Vorbild der Szenarien der übrigen
Driving Ports), und kein Slice, der dieselben Dateien in `blf-testing` ändert, liegt in `in-progress/`. Der Slice geht
`slice-147` voraus: `make contract-test` führt dann jeden Driving Port der Liste.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Beispiel-Adapter `OWN-ADAPTER-02` braucht einen
  eigenen Aufbau (Testprojekt mit veröffentlichten Artefakten) und wächst über die Szenarien hinaus; er trennt sich
  dann als eigener Slice.
- `in-progress` → `open` (blockiert — Carveout?): Eine `SPEC-*` der genannten Ports wird in Name, Operation oder Typ
  geändert.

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

- Der Slice wächst an der Grenze von drei Liefer-Punkten, weil vier Ports und der Beispiel-Adapter zusammenkommen —
  **Ausgang:** bei Closure.
- Ein Abschnitt nennt zu wenig Wirkung, um ein Szenario abzuleiten; das Szenario wäre eine Erfindung — **Ausgang:**
  bei Closure (benannte Spec-Lücke statt Szenario).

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

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen: `BEO-ALL/dod-sagt-ungebautes-zu`
(verkörpert): die DoD sagt nur zu, was die Abschnitte tragen; `BEO-ALL/tragende-stelle-ohne-fall` (verkörpert): je
Zusage ein Fall mit Einbau im Katalog; `BEO-ALL/szenario-der-nachweisliste-ohne-fall` (offen): die Liste der Szenarien
je Driving Port wird gegen die Fälle gelesen; `BEO-ALL/abschliessende-liste-unvollstaendig`: die Portliste ist die
geschlossene Liste aus `SPEC-279` Nr. 1.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

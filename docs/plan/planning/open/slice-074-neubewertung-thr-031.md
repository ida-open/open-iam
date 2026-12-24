# Slice slice-074: Neubewertung von THR-031 durch den Security Owner

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-008-release](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:**
[LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung)
(Scope); [ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md),
in Nr. 7 teils abgelöst durch
[ADR-0074](../../adr/0074-was-architecture-check-von-a-check-uebernimmt.md) Nr. 7.

**Berührte Spec-Stellen:** `SPEC-039` · `SPEC-056` · `SPEC-113` · `SPEC-202`

**Verantwortlich:** —

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Bedrohung, im Wortlaut** (`THR-031`, `SPEC-113`; Grenze `ARC-001` bis `ARC-003` der Modulgrenzen): Ein Typmodul oder
ein Fachmodul greift auf Datei, Netz, Datenbank oder Reflection zu, ohne dass das Gate es sieht. Mit
[slice-604](../in-progress/slice-604-schalter-von-a-check-uebernehmen.md) prüft `architecture-check` die Importe eines
Typmoduls nach [ADR-0074](../../adr/0074-was-architecture-check-von-a-check-uebernimmt.md) Nr. 7 a) gegen eine
geschlossene Liste und ausgeschriebene Namen gegen eine Sperrliste und die Muster der Technik.

**Was unentdeckt bleibt** (Nr. 7 a) dort): ein ausgeschriebener Name eines JDK-Typs, den weder Sperrliste noch Muster
nennen, ein Name aus `java.lang` außer den gesperrten, ein gesperrter Name als bloßer Typ ohne Aufruf, ein umbrochener
Name, ein inferierter Typ und ein zur Laufzeit zusammengesetzter Name. Logik im Typmodul hält nicht
`architecture-check`, sondern der Test nach `SPEC-253` Nr. 1 b) (Nr. 7 b) dort).

**Ziel:** Der Security Owner setzt `residualRisk` und `status` von `THR-031` nach `SPEC-039` fest, wenn `SEC-26` (a) und
(b) einen `PASS`-Report für den Commit haben, oder nimmt den Rest in einem `RiskAcceptance`-Record nach `SPEC-056` an,
befristet nach `SPEC-202` Nr. 4. Bis dahin bleibt `residualRisk` Hoch und `status` `OPEN`; die Annahme der ADR ist keine
Risikoakzeptanz. Der Ausgang dieser Bedrohung ist bis dahin *offen*.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Bau von `SEC-26` (b) (kein DDL aus der Anwendung) — gehört zur Persistenz, `wave-003-persistenz`.
- Bau der Prüfung auf Logik im Typmodul — `HEX-06`, von `architecture-check` nicht geprüft; der Weg nach
  [ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 3.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Die Entscheidung des Security Owners zu `THR-031` (Herabsetzen, Risikoakzeptanz oder unverändert mit neuem
      `reviewDate`) steht im Threat-Record und trägt ihre Begründung. Sie nennt die
      Belege zu `SEC-26` (a), darunter die Beispiele 18, 44 und 46 aus `make architecture-fixtures`, und zu (b).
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
| Threat-Record von `THR-031` | update | `residualRisk`, `status`, `reviewDate` nach der Entscheidung des Security Owners |
| `spec/specification.md` | update | nur falls die Entscheidung die Einstufung in `SPEC-113` ändert |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): slice-604 liegt in `done/` (erfüllt), und die Risikobewertung vor dem ersten Release
beginnt, oder der Operator zieht die Bewertung vor; spätestens vor `wave-008-release` (die Release-Stufe verlangt
`reviewDate` und eine Akzeptanz für ein Hoch, `SPEC-113`, `SPEC-202` Nr. 5).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Neubewertung verlangt einen Bau von `SEC-26`; der gehört dann in einen eigenen
  Slice davor.
- `in-progress` → `open` (blockiert): Der Security Owner ist nicht benannt.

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

- Die Neubewertung verlangt einen `PASS` von `SEC-26`, der noch nicht gebaut ist — **Ausgang:** bei Closure.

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

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/folgepflicht-einer-adr-ohne-traeger`; dieser Slice ist
ihr Träger.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

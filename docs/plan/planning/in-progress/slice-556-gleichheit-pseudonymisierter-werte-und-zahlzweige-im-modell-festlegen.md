# Slice slice-556: Gleichheit pseudonymisierter Werte und Zahlzweige im Modell festlegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md).

**Berührte Spec-Stellen:** `SPEC-385` Nr. 4 und 8 c) · `SPEC-238` Nr. 1 · `SPEC-235` Nr. 7 b) · `SPEC-186` Nr. 5 ·
`SPEC-460` Nr. 5 und 6 · `SPEC-386` Nr. 4 a).

**Verantwortlich:** pt9912 mit Claude, Zweig `slice-556`

**Autor:** Claude (Planner). **Datum:** 2026-12-18.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein **Architect-Durchgang** schließt zwei Spec-Fragen aus
[slice-364](../done/slice-364-ausdruecke-und-werte-des-modells-angleichen.md) §3 und §6. Danach gleicht der
Implementer im selben Slice Code und Fälle an die Festlegung an. Die Spezifikation ist das Zielbild. Trägt ihr Wortlaut
die Zusage, folgt der Code. Ist der Wortlaut falsch oder lückenhaft, wird er korrigiert, und erst dann folgt der Code.

- **a) Gleichheit zweier pseudonymisierter Werte in der Bedingung eines Modells.**
  [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) sagt in
  „Reihenfolge, Regeln und Abfragen“ zu, dass die deklarativen Regeln ein pseudonymisiertes Attribut als Gleichheit mit
  einem anderen Wert desselben Attributs sehen. Nach Boundary (Regeln) liefert das ein reproduzierbares Ergebnis. Das
  Modell gehört nach [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) e) zum Regelkatalog
  (Verifikation von slice-364). `SPEC-238` Nr. 1 legt den Vergleich über Gleichheitsformen (`SPEC-235` Nr. 7) allein
  für Regeln und berechnete Attribute fest, `SPEC-385` schweigt dazu. Die Lesesicht der Policy liefert heute allein die
  Form (`PseudonymizedValue`). `eq` und `ne` zweier solcher Werte sind deshalb unbekannt: Ein Verbot trifft zu, eine
  Erlaubnis nicht. Festzulegen sind der Ausgang je Stand, auf welchem Weg die Gleichheitsformen die Auswertung der
  Policy erreichen (Port, Sicht oder Vergleich im Adapter) und was `MutationConditionReader` im Änderungsvergleich
  daraus macht (`SPEC-386` Nr. 4 a)). Hat der Weg Architektur-Wirkung, entsteht eine ADR mit den Stellen in
  `Schärft:`. Ändert sie den Port, schärft sie [ADR-0044](../../adr/0044-vertrag-des-policy-ports.md) oder löst sie
  ab.
- **b) Umwandlung `INTEGER` nach `DECIMAL` bei `if` und `coalesce`.** `SPEC-460` Nr. 5 nennt die Umwandlung
  `INTEGER` nach `DECIMAL` als die einzige selbsttätige. Nr. 6 verlangt für `if` die Argumente `BOOLEAN, T, T` und für
  `coalesce` mindestens zwei `T`. Nr. 6 sagt nicht, ob die Umwandlung dort gilt. `ModelExpressionTypes` und
  `RuleChecker.ifType` bzw. `coalesceType` (`blf-rules`) weisen Zweige `INTEGER` und `DECIMAL` ab (Lesart in
  slice-364 §3, Fall T2 mit `Grenze`-Satz). Festzulegen ist, ob die Umwandlung gilt und welchen Typ das Ergebnis hat.
  Ebenso, ob der Typ eines Restausdrucks im Änderungsvergleich dann statisch bleibt, wie `SPEC-386` Nr. 4 a)
  voraussetzt. Gilt die Umwandlung, folgen Regel und Modell.

**Bündelung:** Beide Fragen liegen in der Auswertung von Bedingungen, die Entscheidung und Änderungsvergleich teilen
(`ExpressionValues`). Beide entscheidet der Architect vor dem Code. Die dritte Frage aus slice-364 §6 betrifft das
fehlende Argument unter Vergleich, Logik und `containsItem` (`SPEC-460` Nr. 10 a) gegen `SPEC-385` Nr. 4). Sie trägt
[slice-375](../open/slice-375-fehlende-argumente-und-gelesene-werte-der-modellauswertung-festlegen.md), der dieselbe
Lesart
schon festlegt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein fehlendes Argument unter Vergleich, Logik, `containsItem`, `isNull` und `coalesce` —
  [slice-375](../open/slice-375-fehlende-argumente-und-gelesene-werte-der-modellauswertung-festlegen.md) legt die Lesart
  von
  `SPEC-385` Nr. 4 fest.
- Keine Gleichheitsauswahl über pseudonymisierte Attribute (`SPEC-238` Nr. 3) —
  [slice-305](../open/slice-305-typisierte-gleichheitsauswahl-anbinden.md).
- Kein Schreiben der Gleichheitsformen (`SPEC-235` Nr. 7 a)) —
  [slice-317](../open/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md); dieser Slice liest sie.
- Keine weitere Verwendung pseudonymisierter Werte im Modell über `SPEC-186` Nr. 5 hinaus — die Menge ist geschlossen.
- Keine Änderung am Lastenheft — beide Fragen sind technische Festlegungen. Verlangt die Antwort zu a) eine andere
  Zusage als [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  greift die Rückführung in §4.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Festlegung: Der Architect legt a) in `SPEC-385` fest, mit Verweis auf `SPEC-238` Nr. 1 oder eigener Regel, je
      Stand der Matrix in §3 mit Ausgang. b) legt er in `SPEC-460` Nr. 5 oder 6 fest. Jede Festlegung hat eine Zeile in
      der Historie. Eine ADR entsteht nur bei Architektur-Wirkung, dann mit den Stellen in `Schärft:`.
- [ ] Gleichheit im Modell: `eq` und `ne` zweier pseudonymisierter Werte desselben Attributs ergeben in
      `checkCandidate` und im Änderungsvergleich je Stand der Matrix den festgelegten Ausgang, mit `ALLOW`- und
      `DENY`-Fall zu [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute).
      Die Form erreicht weder Restausdruck noch Fehlermeldung noch Entscheidung. Jedes Glied der neuen Bedingung ist
      einzeln mutiert, in einem eigenen Arbeitsbaum (`AGENTS.md` §6).
- [ ] Zahlzweige: `if` und `coalesce` folgen der Festlegung zu b) in `ModelExpressionTypes` und `RuleChecker`, mit
      Fall je Stand der Matrix in Regel und Modell, zu
      [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell). Bleibt die Abweisung, entfällt der
      `Grenze`-Satz an T2 in `ModelExpressionTypesTest`, und der Fall nennt die neue Stelle.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
- [ ] `make gates` grün; ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die
      bestehenden E2E-Targets nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b).
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8). Den Spec-Commit prüft ein
      unabhängiger Nachreview.
- [ ] Doku-Update: `docs/user/autorisierung-einrichten.md`, Abschnitt „Bedingung“. Der Satz „Ein solcher Vergleich ist
      unbekannt …“ folgt der Festlegung zu a), ebenso jeder Satz zu `if` und `coalesce`.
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
| `spec/specification.md` (`SPEC-385`, `SPEC-460`, Historie) | update | Festlegung a) und b) |
| `docs/plan/adr/` | create, falls a) Architektur-Wirkung hat | Weg der Gleichheitsformen zur Policy |
| `blf/core/blf-policy/src/main/` (`ExpressionValues`, `ModelEvaluation`, `ModelCaseReader`, `MutationCondition`, `ModelExpressionTypes`) | update | Vergleich zweier pseudonymisierter Werte; Typ von `if` und `coalesce` |
| `blf/core/blf-rules/src/main/kotlin/…/rules/RuleChecker.kt` | update, falls b) die Umwandlung zulässt | `ifType`, `coalesceType` |
| `blf/ports/blf-api/src/main/kotlin/…/api/PolicyValues.kt` und Lesesicht des Adapters | update, falls a) den Port ändert | Gleichheitsformen statt allein der Form |
| `blf/core/blf-policy/src/test/` (`ModelExpressionTypesTest`, `ModelExpressionValuesTest`, `MutationConditionReaderTest`) und Fälle von `RuleChecker` | update | Fall je Zelle der Matrix |
| `docs/user/autorisierung-einrichten.md` | update | Satz zum Vergleich pseudonymisierter Werte, `if` und `coalesce` |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix und Stempel aus den Läufen |

**Zustandsraum** (der Implementer schreibt die Erwartung je Zelle nach der Festlegung ein):

| Zelle | Stand | Stelle |
|---|---|---|
| P1 | zwei `DETERMINISTIC`-Werte, gemeinsamer lesbarer Schlüssel, gleiche Form, unter `eq` und `ne` | `SPEC-238` Nr. 1, `SPEC-235` Nr. 7 b) |
| P2 | wie P1, verschiedene Form | ebenda |
| P3 | ohne gemeinsamen lesbaren Schlüssel (vernichtet) | ebenda; für Regeln `EVALUATION_ERROR` |
| P4 | `TOKENIZED` | `SPEC-238` Nr. 1 |
| P5 | ein Wert fehlt; ein Wert unbestimmt | `SPEC-385` Nr. 4, `SPEC-460` Nr. 10 d) |
| P6 | `subject.*` gegen `resource.*` desselben Attributs; `proposed` gegen Bestand (`SPEC-385` Nr. 8 c)) | `SPEC-186` Nr. 5 |
| P7 | P1 bis P6 im Änderungsvergleich, mit offener Bedingung daneben | `SPEC-386` Nr. 4 a) |
| Z1 | `if(BOOLEAN, INTEGER, DECIMAL)` und `if(BOOLEAN, DECIMAL, INTEGER)` in Regel und Modell | `SPEC-460` Nr. 5, 6 |
| Z2 | `coalesce(INTEGER, DECIMAL)`, `coalesce(DECIMAL, INTEGER, INTEGER)` | ebenda |
| Z3 | Ergebnistyp von Z1 und Z2 unter `eq` mit `INTEGER` und `DECIMAL`, unter `lt`, in `add` | ebenda, Nr. 7 |
| Z4 | Z1 als Restausdruck im Änderungsvergleich | `SPEC-386` Nr. 4 a) |

Die Erwartungen folgen erst aus der Festlegung. Ohne sie ist die Tabelle kein Plan für den Code, und der Start in §4
wartet auf sie.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): slice-364 liegt in `done/` und ist nach `main` gemergt. Kein Slice in
`in-progress/` ändert `ExpressionValues.kt`, vor allem nicht
[slice-375](../open/slice-375-fehlende-argumente-und-gelesene-werte-der-modellauswertung-festlegen.md). Für den
Code-Teil
gilt dazu: Die Festlegung in §2 steht mit Spec-Commit im Zweig, und die Spalte der Erwartung in §3 ist gefüllt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Ein neuer Port der Lesesicht für a) braucht Umsetzungen in
  mehr als einem Adapter; dann trennt der Planner b) mit dem Code von a) ab.
- `in-progress` → `open` (blockiert): Die Antwort zu a) verlangt eine andere Zusage als
  [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute); dann wartet der
  Slice auf den Change Request des Operators.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, und die Closure-Notiz verankert Review, Nachreview des
Spec-Commits und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Vergleich, der zwei pseudonymisierte Werte gleich nennt, kann ein Recht gewähren. Jede Zelle P1 bis P6 braucht
  deshalb einen `DENY`-Fall neben dem `ALLOW`-Fall.
- Die Gleichheitsformen in der Lesesicht dürfen weder Klartext noch Form in Entscheidung, Restausdruck oder
  Fehlermeldung tragen
  ([LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) Negative „Wert
  für die Policy“).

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt `spec/`, `blf-policy`
und `blf-rules`.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-18 durchgegangen. Treffer:
`BEO-ALL/tragende-stelle-ohne-fall` (verkörpert): jedes Glied einzeln mutieren.
`BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt`: T2 aus slice-364 hält die Lesart zu b) fest.
`BEO-ALL/spec-commit-nach-dem-review`: Nachreview des Spec-Commits.

Alle berührten Sub-Areas GF.

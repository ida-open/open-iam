# Slice slice-433: Nachbarfelder der Lese-Regeln des Modellberichts belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md) — der Slice schließt die Klasse, die
[slice-411](../done/slice-411-jede-lese-regel-des-modellberichts-in-beiden-richtungen-belegen.md) an der Matrix
des Modellberichts nach `SPEC-387` hinterlässt; die Welle trägt diesen Bericht.

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md).

**Berührte Spec-Stellen:** `SPEC-387` Nr. 9 b) (4), der Satz „jede andere liest allein das Feld, an dem sie steht“.

**Verantwortlich:** Claude (Zweig `slice-433`).

**Autor:** Claude (Planner, Closure von slice-411). **Datum:** 2026-12-13.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Jede lesende Prüfung eines Lese-Regel-Falls aus `SPEC-387` Nr. 9 b) (4) hat einen Fall im Stand „mit Wert,
liest, und frei“: Das gelesene Feld hat einen Wert, die Prüfung läuft und meldet ihren Verstoß, während ein Nachbarfeld
desselben Eintrags, das sie nicht liest, einen Verstoß trägt. Das gilt für die Regeln (`ModelRuleReadingTest`) und für
den Prüffall (`ModelCaseReadingTest`), vollständig je Eintrag und je Feld, das ein Verweis liest.

Herkunft: Review und Verifikation von
[slice-411](../done/slice-411-jede-lese-regel-des-modellberichts-in-beiden-richtungen-belegen.md), F-5 und V-1.
Drei
Mutationen überleben `:blf-policy:test`: `identityId` eines Principals prüft die Identität nur mit Wert von `issuer`
(N4), `call` eines Prüffalls nur mit Wert von `caseId` (N6), `assignedTo` einer Rolle nur mit Wert von `permissions`
(M4). Ursache ist der Zustandsraum, nicht die einzelne Zelle: Die vier Stände von `assertReadings` stellen nie eine
lesende Prüfung neben einen Verstoß an einem Nachbarfeld, das sie nicht lesen soll; jede Abhängigkeit der lesenden
Prüfung von einem Nachbarfeld bleibt unsichtbar. Der Code liefert nach der Lesung den Bericht, den (4) verlangt; es
fehlt der Fall, nicht das Verhalten.

Zuerst schreibt der Implementer den fünften Stand in den Zustandsraum von §3 (Stand, Erwartung, Gilt für) und je Zelle
das Nachbarfeld, dann erst entstehen die Fälle, sonst hält ein Fall eine Lesart fest, die niemand gewählt hat. Zeigt
ein Fall, dass der Code (4) verletzt, ändert der Slice den Code; sonst bleibt `src/main` unberührt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung der Zellen R01 bis R36, C01 bis C27 und D01 bis D04 aus slice-411: Der fünfte Stand ergänzt die
  vier Stände, er ersetzt keinen, und jede bestehende Zelle gilt weiter.
- Kein Fall zum dritten Schlüssel der Ordnung nach Nr. 10 c) (`code`): Die Stelle liegt in den Seeds des Testkits
  außerhalb von `blf-policy` und ist in slice-411 als Grenze benannt.
- Keine Änderung des Wortlauts „den Teilen daneben nicht“ in (4) und in der Nutzerdoku: Er ist enger als der Code,
  aber kein Verstoß, und ein Fall des fünften Standes hängt nicht an ihm.
- Kein Werkzeug für Mutationsproben (etwa PIT): Ein solches Gate braucht eine ADR und die Entscheidung des Menschen
  (`BEO-ALL/tragende-stelle-ohne-fall`); der Slice belegt mit eigenen Mutationen im Wegwerfbaum.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Zustandsraum und Satztabelle: §3 trägt vor dem ersten Fall den fünften Stand „mit Wert, liest, und frei“ und je
      Lese-Regel aus (4) mit lesender Prüfung die Zelle mit ihrem Nachbarfeld, vollständig je Eintrag und je Feld, das
      ein Verweis liest; die Satztabelle führt jeden Satz von (4) mit Zelle und Fall oder Ausnahme mit Grund.
- [ ] Fälle zu [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell): `assertReadings` führt den
      fünften Stand für Regeln und Prüffall; je Zelle ein Fall, der unter der Mutation „die lesende Prüfung hängt vom
      Nachbarfeld ab“ rot wird (N4, N6 und M4 eingeschlossen), in einem eigenen Arbeitsbaum (`AGENTS.md` §6).
- [ ] `make gates` grün; ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die
      bestehenden E2E-Targets nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b).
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
| `blf/core/blf-policy/src/test/` (`ModelReadings`) | update | fünfter Stand in `assertReadings` |
| `blf/core/blf-policy/src/test/` (`ModelRuleReadingTest`, `ModelCaseReadingTest`) | update | je Zelle der Nachbarfall |
| `blf/core/blf-policy/src/main/` (`ModelPackageReader`, `ModelCaseReader`) | update, falls ein Fall (4) verletzt zeigt | Leser folgt dem Satz |
| `stempel/` | update | Stempel aus `make gates` (`AGENTS.md` §3.8) |

Matrix der Zellen und Mutationsliste schreibt der Implementer hier vor dem ersten Fall; die Zellen richten sich nach den
Feldern, die ein Verweis oder eine Prüfung in `ModelPackageReader` und `ModelCaseReader` liest.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): slice-411 liegt in `done/`, und kein Slice, der `blf-policy` ändert, liegt in
`in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Zellen mit Nachbarfeld in §3 sind mehr, als ein Lauf mit Mutationen belegt;
  dann trennt der Planner Regeln und Prüffall.
- `in-progress` → `open` (blockiert): Ein Fall zeigt eine Abhängigkeit, die (4) nicht nennt und deren Lesart der
  Architect über (4) hinaus festlegen muss.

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

- Der fünfte Stand kann Verstöße zeigen, die der Code verschweigt (die Klasse von N-1 in slice-411); dann ändert der
  Slice
  `ModelPackageReader` oder `ModelCaseReader`, und §3 nennt jede solche Änderung vor dem Code.
- Die Zahl der Fälle wächst mit jedem Eintrag und jedem gelesenen Feld; die Komplexitätsschwelle von `solid-check` kann
  Helfer in `ModelReadings` verlangen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt `blf-policy`.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-13 gesichtet. Treffer:
`BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder` (verkörpert) — Matrix aller Stände vor dem ersten Fall, jetzt mit
dem Stand „mit Wert, liest, und frei“; `BEO-ALL/tragende-stelle-ohne-fall` (verkörpert) — jede lesende Prüfung einzeln
mutieren.

Alle berührten Sub-Areas GF.

# Slice slice-516: RecalculateObject und Ablage der Architekturregeln festlegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [SPEC-021](../../../../spec/specification.md#6-externe-verträge) ·
[SPEC-046](../../../../spec/specification.md#4-fehler-codes-und-logging-felder) ·
[SPEC-075](../../../../spec/specification.md#spec-075--architecture-rule-record) ·
[SPEC-136](../../../../spec/specification.md#spec-136--zielbild-der-gates) ·
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4 c)

**Berührte Spec-Stellen:** `SPEC-021` · `SPEC-046` · `SPEC-075` · `SPEC-136` · `SPEC-280` — der Architect ergänzt
den fehlenden Satz oder führt die Stelle als zurückgezogen. `SPEC-280` trägt dieser Slice nach
[slice-492](../in-progress/slice-492-positionen-der-spezifikation-ab-spec-200-ohne-nachweis-traegern-zuordnen.md)
(Klasse Spec-Lücke nach [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4).

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Architect entscheidet für fünf Stellen, denen ein prüfbarer Satz fehlt, ob die Spezifikation ihn
ergänzt oder die Stelle zurückzieht:

- `SPEC-021` führt `RecalculateObject.v1` als internen Command und sonst nichts. Kein Hauptcode führt ihn; die
  Neuberechnung läuft über Aufträge (`SPEC-004`). Es fehlt der Satz, was der Command trägt, wer ihn erzeugt und
  wodurch er sich vom Auftrag unterscheidet.
- `SPEC-075` legt den Record `ArchitectureRule` fest. Die Regeln stehen als Zeilen in `SPEC-082` und `SPEC-111` und
  als Konfiguration von a-check; kein Satz nennt, wo die Records liegen und welcher Lauf sie liest.
- `SPEC-046` sagt „Dieselbe Festlegung wie `SPEC-012`; die Kennung bleibt als Verweis bestehen“. Es fehlt der Satz,
  der die Stelle als zurückgezogen führt (Status nach
  [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4 f)).
- `SPEC-136` beschreibt die Lesart der Spezifikation (Soll-Zustand der Gates; welche Targets bestehen, sagt
  `make help`). Es fehlt der Satz, was ein Fall, ein Gate oder ein Review an ihr prüft, oder ihre Führung als
  Festlegung eines Werkzeugs.
- `SPEC-280` legt fest, dass jede Kennung des Lastenhefts genau einmal in der Tabelle steht und einen Nachweis nennt.
  Es fehlt der Satz, wer das hält: Kein Gate prüft die Tabelle, und der Reviewer-Skill nutzt sie nur als
  Gebietszuordnung.

**Herkunft:**
[slice-491](../done/slice-491-positionen-der-spezifikation-bis-spec-199-ohne-nachweis-traegern-zuordnen.md)
ordnet diesem Slice die Positionen in **Bezug** zu (Klasse Spec-Lücke nach
[ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4).
[slice-492](../in-progress/slice-492-positionen-der-spezifikation-ab-spec-200-ohne-nachweis-traegern-zuordnen.md)
ordnet ihm `SPEC-280` zu, in derselben Klasse.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Produktcode und keine Fälle — ergänzt der Architect einen Satz, baut ihn ein eigener Slice, den die Closure
  nennt.
- Keine anderen Stellen — die Zuordnungen in slice-491 §3 und slice-492 §3 nennen deren Träger.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] Für `SPEC-021`, `SPEC-046`, `SPEC-075`, `SPEC-136` und `SPEC-280` steht je eine Entscheidung des Architects
      in der Spezifikation: ein ergänzter Satz, den ein Fall, ein Gate oder ein Review prüfen kann, oder der Status
      zurückgezogen mit Verweis auf die maßgebliche Stelle.
- [ ] Für jeden ergänzten Satz nennt §7 den Slice, der ihn baut und belegt; er nimmt die Stelle in **Berührte
      Spec-Stellen** und in seiner DoD an. Für eine zurückgezogene Stelle nennt §7 den Satz der Spezifikation, der
      den Status führt; die Matrix liest keine Klasse und führt die Stelle weiter.

### Abnahme- und Closure-Pflichten

- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8); unabhängige Verifikation belegt die DoD.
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
| `spec/specification.md` | update | Satz zu den fünf Stellen ergänzt oder Stelle als zurückgezogen geführt, mit Historie |
| `docs/plan/adr/` | neu, bedingt | Eine Entscheidung mit Architektur-Wirkung (etwa die Ablage der Regel-Records) |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Kein Slice in `in-progress/` ändert `SPEC-004`, `SPEC-012`, `SPEC-021`, `SPEC-046`,
`SPEC-075` oder `SPEC-136`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Entscheidung zu einer der Stellen verlangt eine ADR mit
  eigenem Abwägungsbedarf; der Planner teilt dann je Stelle.
- `in-progress` → `open` (blockiert — Carveout?): Die Entscheidung berührt das Lastenheft; dann wartet der Slice auf
  den Change Request.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Beide Stellen tragen eine Entscheidung in der Spezifikation, jeder ergänzte Satz hat einen Träger, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Satz einer anderen Stelle trägt die Festlegung doch, und die Stelle steht zu Unrecht als Spec-Lücke
  (`BEO-ALL/zusage-als-spec-luecke-gefuehrt`). — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert die Spezifikation.

**Vorgelagert — offene Beobachtungen sichten:** Beim Start gegen das [Register](../observations/README.md) zu
sichten; beim Anlegen gesichtet am 2026-12-17: `BEO-ALL/zusage-als-spec-luecke-gefuehrt` (§6).

Alle berührten Sub-Areas GF.

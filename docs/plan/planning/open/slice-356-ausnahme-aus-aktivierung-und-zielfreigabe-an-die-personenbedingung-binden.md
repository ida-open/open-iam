# Slice slice-356: Ausnahme aus Aktivierung und Zielfreigabe an die Personenbedingung binden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle. Vorgesehen für `wave-005-iam` (Zeile der
[Roadmap](../in-progress/roadmap.md#nächste-wellen), noch nicht eröffnet); er startet am Trigger in §4.

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) ·
[ADR-0046](../../adr/0046-urheber-und-prozessbefehle.md)

**Berührte Spec-Stellen:** SPEC-402 Nr. 9 b), e) und g) · SPEC-348 Nr. 5 · SPEC-386 Nr. 3 · SPEC-309 Nr. 3 h)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Zuweisungsschranke nimmt einen Urhebereintrag mit `onlyBy` `ACTIVATION` oder `TARGET_CHANGE` nur so lange
von den auslösenden Einträgen aus, wie nach dem Stand der Prüfung Ersteller und Freigebender bzw. Vorlegender und
Freigebender nicht dieselbe Person sind (SPEC-402 Nr. 9 e),
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g)). Das gilt für Zuweisen und Beenden, die
dieselbe Auswahl lesen.

Heute ist die Bedingung unerreichbar: Kein Hauptquelltext setzt `onlyBy` `ACTIVATION` oder `TARGET_CHANGE`; die
Aktivierung eines Regelpakets bildet ihre Einträge ohne `onlyBy`. Die Auswahl `triggering` in `AssignmentGate` nimmt
beide Arten aber ohne die Bedingung aus, und ihr KDoc nennt Nr. 9 e) als erfüllt (Verifikation von
[slice-300](../in-progress/slice-300-prozesszuweisung-und-entzug-geschuetzt-ausfuehren.md), V-2).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Der Schreiber von `onlyBy` `ACTIVATION` oder `TARGET_CHANGE` selbst (SPEC-402 Nr. 9 b)) — er ist der Trigger dieses
  Slice; Kandidat ist [slice-324](slice-324-aktivierung-mit-zwei-unterzeichnenden-belegen.md).
- `OWN_ASSIGNMENT` mit seiner Bedingung an die Zustimmenden — es braucht den Antragsweg;
  [slice-325](slice-325-zusammenwirken-selbst-beantragter-rollen-belegen.md).
- Die Person der Identität beim Stand des Auslösens —
  [slice-355](slice-355-person-der-betroffenen-beim-ausloesen-eines-prozessbefehls-festhalten.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Das KDoc von `AssignmentGate` (Klasse und `triggering`) nennt, was die Auswahl prüft; bis Liefer-Punkt 2 nennt
      es die Bedingung von SPEC-402 Nr. 9 e) als Grenze, nicht als erfüllt.
- [ ] `triggering` hält die Bedingung von Nr. 9 e) für `ACTIVATION` und `TARGET_CHANGE` am Stand der Prüfung. Fall:
      Ersteller und Freigebender sind beim Schritt dieselbe Person, der Eintrag ist auslösend und das Zuweisen an ihre
      Identität endet mit `OWN_ADVANTAGE_REJECTED`; Gegenfall: verschiedene Personen, der Eintrag ist nicht
      auslösend. Dasselbe beim Beenden.
- [ ] Woher die Schranke Ersteller, Freigebenden und Vorlegenden zum Bezug von `onlyBy` liest, steht in der
      Spezifikation; fehlt die Stelle, legt der Architect sie vor dem Code fest.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

**Erster Schritt:** das KDoc von `AssignmentGate` richten (Liefer-Punkt 1), vor jedem weiteren Code. Es sagt heute
„Auslösend ist jeder Eintrag ohne `onlyBy` der Art `ACTIVATION` oder `TARGET_CHANGE` (SPEC-402 Nr. 9 e) und g))“ und
beruft sich damit auf eine Bedingung, die die Stelle nicht prüft (`AGENTS.md` §3.7).

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `open-iam-access` `AssignmentGate` (KDoc, `triggering`) | update | Liefer-Punkte 1 und 2 |
| Lesesicht der Personen zum Bezug von `onlyBy` (Ersteller, Freigebender, Vorlegender) | neu / update | Punkt 3 |
| `AssignmentGateTest`, PostgreSQL-Durchstich | update | Fall und Gegenfall für Zuweisen und Beenden |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Start des Slice, der als erster `onlyBy` `ACTIVATION` oder `TARGET_CHANGE`
schreibt; jener Slice landet nicht vor diesem. Kandidat ist
[slice-324](slice-324-aktivierung-mit-zwei-unterzeichnenden-belegen.md). Abhängigkeit:
[slice-300](../in-progress/slice-300-prozesszuweisung-und-entzug-geschuetzt-ausfuehren.md) liegt in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): `TARGET_CHANGE` braucht die Freigabe von Zieländerungen
  (SPEC-408), die noch nicht gebaut ist; dann trägt ein eigener Slice diese Hälfte.
- `in-progress` → `open` (blockiert): Die Spezifikation nennt keine Quelle der Personen zum Bezug von `onlyBy`, und
  der Architect hat sie nicht festgelegt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

KDoc und Auswahl sagen dasselbe, die Fälle sind belegt, `make gates` und die Durchstiche nach
[ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) sind grün, und die Closure-Notiz
verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der erste Schreiber von `onlyBy` landet vor diesem Slice; dann nimmt die Schranke Einträge aus, deren Ersteller und
  Freigebender inzwischen dieselbe Person sind.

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

Die Closure-Notiz entsteht aus den Lauf- und Review-Belegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt die
Zuweisungsschranke in `open-iam-access`.

**Vorgelagert — offene Beobachtungen sichten:** Beim Start gegen `../observations/` zu sichten.

Alle berührten Sub-Areas GF.

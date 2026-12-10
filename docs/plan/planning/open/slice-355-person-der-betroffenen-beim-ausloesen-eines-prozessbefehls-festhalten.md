# Slice slice-355: Person der Betroffenen beim Auslösen eines Prozessbefehls festhalten

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle. Vorgesehen für `wave-005-iam` (Zeile der
[Roadmap](../in-progress/roadmap.md#nächste-wellen), noch nicht eröffnet).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) ·
[ADR-0046](../../adr/0046-urheber-und-prozessbefehle.md)

**Berührte Spec-Stellen:** SPEC-309 Nr. 3 h) · SPEC-348 Nr. 4 bis 6 · SPEC-402 Nr. 7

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

**Ziel:** Die Spezifikation legt Träger und Zeitpunkt der Person der zugewiesenen Identität beim Stand des Auslösens
fest; die Zuweisungsschranke reicht sie an `PrincipalIdentity.belongsTo` als frühere Person
([LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g)).

SPEC-309 Nr. 3 h) verweist auf SPEC-348 Nr. 6, dort zählt die beim früheren Stand festgehaltene Person der
betroffenen Identität; SPEC-348 Nr. 4 verlangt, dass ein Bezug auf einen Betroffenen dessen Person hält. An der
Instanz nennt SPEC-402 Nr. 7 allein `causes`, und die zugewiesene Identität steht oft erst mit den Befehlsfeldern des
Schritts fest. Für eine Dienstidentität ist die Person das Ziel von `identity_responsible`, und das hält heute keine
Datenquelle mit Stand fest (Entscheidungsvermerk des Architects zu F-3 in
[slice-300](../in-progress/slice-300-prozesszuweisung-und-entzug-geschuetzt-ausfuehren.md) §3).

Bis zu diesem Slice vergleicht die Schranke die Personen des Urhebers (beim Auslösen festgehalten und heute) mit der
heutigen Person der Identität. Offen ist allein eine Dienstidentität, deren Verantwortliche zwischen Auslösen und
Schritt vom auslösenden Urheber weg wechselt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Der produktive Schreiber von Benennung und Wegfall einer Verantwortlichen (`IdentityPort.assignResponsible`) — er
  gehört zu `open-iam-identity` in `wave-005-iam` und ist der Trigger dieses Slice, nicht sein Gegenstand.
- `END_ASSIGNMENT` und `DELETE_RELATION` mit `unknown` —
  [slice-354](slice-354-entziehende-prozessbefehle-mit-unbekannten-urhebern-begrenzen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Ein Architect-Durchgang zu Beginn legt Träger und Zeitpunkt der Person beim Auslösen fest, als Satz der
      Spezifikation mit Zeile in ihrer Historie oder als ADR, die die Stelle in `Schärft:` nennt.
- [ ] Der Träger hält die Person beim Auslösen fest, auch in PostgreSQL; eine Bestandsinstanz ohne den Wert hat einen
      festgelegten Ausgang.
- [ ] Die Schranke reicht die frühere Person an `belongsTo`. Fall: Die Verantwortliche einer Dienstidentität wechselt
      zwischen Auslösen und Schritt vom auslösenden Urheber weg, das Zuweisen endet mit `OWN_ADVANTAGE_REJECTED`;
      Gegenfall: Die Verantwortliche war beim Auslösen eine andere Person, das Zuweisen wirkt.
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

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` SPEC-348, SPEC-402 Nr. 7 und Historie | update | Träger und Zeitpunkt der Person |
| Träger nach der Festlegung (Instanz, `CauseSet` oder Befehlsfelder) mit Schema | update | Person beim Auslösen |
| `open-iam-access` `AssignmentGate`, `AssignmentPeople` | update | frühere Person an `belongsTo` |
| `AssignmentGateTest`, PostgreSQL-Durchstich | update | Fall und Gegenfall aus §2 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Start des Slice, der Benennung und Wegfall einer Verantwortlichen produktiv
schreibt, spätestens Start von `wave-005-iam`. Abhängigkeit:
[slice-300](../in-progress/slice-300-prozesszuweisung-und-entzug-geschuetzt-ausfuehren.md) liegt in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Träger ändert das Schema der Prozessinstanzen mit einer
  Migration des Bestands; dann trägt ein eigener Slice die Migration.
- `in-progress` → `open` (blockiert): Der Architect verlangt eine ADR, die eine `Accepted`-ADR ablöst.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Festlegung liegt vor, die Fälle sind belegt, `make gates` und die Durchstiche nach
[ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) sind grün, und die Closure-Notiz
verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die zugewiesene Identität steht oft erst mit den Befehlsfeldern des Schritts fest; ein Träger beim Anlegen der
  Instanz kennt sie dann nicht.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt Spezifikation,
Prozesskern und Zuweisungsschranke.

**Vorgelagert — offene Beobachtungen sichten:** Beim Start gegen `../observations/` zu sichten.

Alle berührten Sub-Areas GF.

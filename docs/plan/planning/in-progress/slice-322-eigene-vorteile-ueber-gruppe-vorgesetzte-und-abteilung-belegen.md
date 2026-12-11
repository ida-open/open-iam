# Slice slice-322: Eigene Vorteile über Gruppe, Vorgesetzte und Abteilung belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md)

**Berührte Spec-Stellen:** SPEC-386 Nr. 2, 3 und 4 · SPEC-348 Nr. 5

**Verantwortlich:** Claude (Zweig `slice-322`).

**Autor:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Am produktiven Objektbefehl und an `createRelation`, `deleteRelation` und `delete` hält PostgreSQL das
Kriterium [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) „Negative (eigene Vorteile)“ in den
Teilen, die [Slice 291](../done/slice-291-rechtewirksame-objektmutation-und-sperrwahl-anbinden.md) und
[Slice 321](../done/slice-321-loeschen-und-relationsbefehle-unter-aktivem-modell-pruefen.md) ohne Fall lassen:
Gruppenmitgliedschaft, Vorgesetztenverhältnis, Abteilungsattribut, die Änderung über einen zweiten Principal und
zugunsten einer verantworteten Dienstidentität; dazu gelingt dieselbe Änderung für eine andere Person.

Slice 291 hält das Kriterium für die Relation eines Wegs am Objektbefehl; sein zulässiger Fall nutzt ein Modell ohne
Recht, nicht eine andere Person (Verifikation V-8). Slice 321 bindet die Relationsbefehle und das Löschen an dieselbe
Prüfung und hält das Kriterium dort für die Relation eines Wegs; dieser Slice belegt die übrigen Quellen an allen vier
Befehlen. Das Abteilungsattribut ändert allein der Objektbefehl; an den Relationsbefehlen und am Löschen wirken die
Relationsquellen Gruppe und Vorgesetzte sowie Relationen zu einem zweiten Principal und zu einer Dienstidentität. Das
Objekt, das diese Relationen im Modell des Durchstichs trägt, ist nicht teilnehmerpflichtig; `delete` erreicht an ihm
die Rechteprüfung (§6).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Relation eines Wegs und Anlegen zu eigenen Gunsten — Slice 291 hält beide am Objektbefehl, Slice 321 die Relation
  eines Wegs an `createRelation`, `deleteRelation` und `delete`.
- Bindung der Relationsbefehle und des Löschens an die Rechteprüfung — Slice 321 baut sie; dieser Slice ändert den
  Objektpfad nur nach §3.
- Löschen teilnehmerpflichtiger Typen — `delete` weist sie bei aktivem Modell mit `POLICY_UNAVAILABLE` ab; Träger ist
  die Zeile `wave-005-iam` der [Roadmap](../in-progress/roadmap.md) mit Trigger.
- Gruppen- und Organisationsbefehle der IAM-Module — `wave-005-iam`, dieselbe Roadmap-Zeile mit Trigger.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Das Modell des Durchstichs leitet Rechte aus Gruppenmitgliedschaft, Vorgesetztenverhältnis und Abteilungsattribut
      ab. Je Quelle werden der Gewinn eines Rechts und der Wegfall eines Verbots des Handelnden ohne
      Zustandsänderung abgewiesen und auditiert: am Objektbefehl für alle drei Quellen, für Gruppe und Vorgesetzte
      zusätzlich der Gewinn an `createRelation` und der Wegfall an `deleteRelation` und an `delete` des Objekts, das
      die Relation trägt.
- [ ] Dieselbe Änderung für eine andere Person gelingt je Quelle und Befehl aus Punkt 1 unter demselben Modell mit
      Objekt bzw. Relation, Outbox und Audit `EXECUTED`, bei Objektbefehl und Relationsbefehlen mit Aufträgen. Der Fall
      wird rot, wenn die Prüfung jede rechtewirksame Änderung abweist.
- [ ] Eine Änderung über einen zweiten Principal derselben Person und eine zugunsten einer vom Handelnden
      verantworteten Dienstidentität werden ohne Zustandsänderung abgewiesen und auditiert: der Gewinn eines Rechts am
      Objektbefehl und an `createRelation`, der Wegfall eines Verbots an `deleteRelation` und an `delete` des
      Objekts, das die Relation trägt.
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
| `MutationRightsModel`, `MutationRightsFixture` | update | Wege über Gruppe, Vorgesetzte und Abteilung; zweiter Principal und verantwortete Dienstidentität; Relationen, die `createRelation`, `deleteRelation` und `delete` ändern |
| `MutationRightsPostgresTest` | update | Liefer-Punkte 1 bis 3 nach [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) „Negative (eigene Vorteile)“ |

Code im Objektpfad ändert der Slice nur, wenn ein Fall eine Lücke zeigt; dann nennt §3 sie vor dem Diff.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Slice 291 und Slice 321 liegen in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Ein Fall zeigt eine Lücke im Objektpfad, deren Behebung
  über die Fälle hinausgeht; dann trägt ein eigener Slice den Code.
- `in-progress` → `open` (blockiert): Die Principal-Sicht liefert keine zweite Zuordnung zu derselben Person im
  Mandanten.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Alle Liefer-Punkte sind belegt, `make gates` und `make durchstich` sind grün, und die Closure-Notiz verankert Review
und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Fall mit mehreren Quellen im selben Modell ist grün, weil eine andere Quelle das Recht schon gibt; jeder Fall
  braucht ein Modell, in dem allein seine Quelle wirkt.
- Ein Löschfall ist grün, weil der Typ des Objekts teilnehmerpflichtig ist und `delete` ihn vor der Rechteprüfung mit
  `POLICY_UNAVAILABLE` abweist; der Fall verlangt die Abweisung der Rechteprüfung, nicht irgendeine.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice bleibt im Durchstich der
Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Start gegen `../observations/` zu sichten.

Alle berührten Sub-Areas GF.

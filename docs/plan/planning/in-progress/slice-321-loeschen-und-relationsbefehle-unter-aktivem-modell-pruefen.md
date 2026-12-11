# Slice slice-321: Löschen und Relationsbefehle unter aktivem Modell prüfen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md)

**Berührte Spec-Stellen:** SPEC-386 Nr. 2, 5 und 6 · SPEC-440 Nr. 5 · SPEC-441

**Verantwortlich:** Claude (Zweig `slice-321`).

**Autor:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `delete`, `createRelation` und `deleteRelation` von `ObjectCommandPort` laufen bei aktivem Mandantenmodell
über Sperrwahl, Standabgleich und `RightsChangeGuard`, wie der Objektbefehl aus
[Slice 291](../done/slice-291-rechtewirksame-objektmutation-und-sperrwahl-anbinden.md).

Heute enden die drei Operationen bei aktivem Modell immer mit `POLICY_UNAVAILABLE`, auch mit gebundenem Guard. Das ist
fail-closed, aber SPEC-386 Nr. 2 nennt die Objekt- und Relationsports als geprüfte Wege, und [Slice
073](../open/slice-073-ausgelieferte-policy-statt-fester-zuteilung.md) setzt einen Relationswechsel und das Löschen
einer gelesenen Relation unter aktivem Modell voraus.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Anlegen und Ändern mit eingebetteten Relationen — Slice 291 hat sie gebunden.
- Gemeinsamer Rollenweg mit Keycloak und Umstellung der Referenzkomposition — Slice 073.
- Organisationsbefehle, `IdentityPort.create` und die übrigen Wege aus SPEC-386 Nr. 2 — `wave-005-iam` mit den
  IAM-Modulen, die sie anbieten.
- Prozessbefehle `ASSIGN_ROLE` und `END_ASSIGNMENT` —
  [Slice 300](../done/slice-300-prozesszuweisung-und-entzug-geschuetzt-ausfuehren.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Die Sperrwahl bestimmt für die drei Operationen die Sperrart aus Modell, Regelständen und Lesewegen: eine
      Relation eines Wegs oder eines Lesewegs und das Löschen eines Objekts mit rechterelevanten Attributen oder
      Relationen ergeben `ADVANCE`, eine übrige Relation `SHARED`. Fälle in `blf-engine`, rot unter konstantem
      Sperrmodus und unter Wegfall einer Quelle.
- [ ] Die drei Operationen halten die Reihenfolge nach SPEC-440 Nr. 5 mit `RightsChangeGuard`. Eine Abweisung nach
      SPEC-386 Nr. 5 hinterlässt keine Teilmutation und schreibt ihr Audit getrennt; die Prüfung der Rechte erreicht
      keine Abweisung der Versions- oder Wächterprüfung.
- [ ] `make durchstich` belegt je Operation einen zulässigen Fall mit Objekt bzw. Relation, Aufträgen, Outbox und
      Audit und einen abgewiesenen zu eigenen Gunsten mit unverändertem Bestand und Audit `REJECTED`, darunter das
      Löschen einer Relation, das ein Verbot des Handelnden entfallen lässt.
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
| `ObjectComponent` (`delete`, `createRelation`, `deleteRelation`), `ObjectMutationRights` | update | Vorbereitung, Sperre und Abgleich wie beim Objektbefehl statt `checkActiveModel` |
| `ModelRightsChangeGuard`, `MutationModelComparison` | update | Vorher- und Nachherbild für gelöschte Objekte und Relationen |
| Fälle in `blf-engine` und `MutationRightsPostgresTest` | neu / update | Liefer-Punkte 1 bis 3 nach [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) „Negative (eigene Vorteile)“ |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Slice 291 liegt in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Das Löschen eines Objekts verlangt eine eigene Bestimmung der
  betroffenen Relationen, die die Vorschau nicht liefert; dann trägt ein eigener vorgelagerter Slice sie.
- `in-progress` → `open` (blockiert): Die Spezifikation legt das Vorherbild einer gelöschten Relation für den Vergleich
  nicht fest; dann entscheidet der Architect zuerst.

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

- Das Löschen eines Objekts mit vielen Relationen überschreitet die Aufwandsgrenze nach SPEC-386 Nr. 5 und wird
  abgewiesen, obwohl kein Vorteil entsteht.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice bleibt im Objektpfad von
`blf-engine` und im Durchstich der Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Start gegen `../observations/` zu sichten.

Alle berührten Sub-Areas GF.

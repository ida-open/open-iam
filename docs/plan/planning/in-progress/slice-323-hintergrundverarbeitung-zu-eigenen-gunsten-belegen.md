# Slice slice-323: Hintergrundverarbeitung zu eigenen Gunsten belegen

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
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) ·
[ADR-0046](../../adr/0046-urheber-und-prozessbefehle.md)

**Berührte Spec-Stellen:** SPEC-386 Nr. 4 f) und Nr. 8 · SPEC-401 Nr. 3 · SPEC-402

**Verantwortlich:** Claude (Zweig `slice-323`).

**Autor:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** PostgreSQL hält [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) „Boundary
(Hintergrundverarbeitung)“: Neuberechnung und ein Prozess, der eine Beziehung anlegt, laufen für eine auslösende Person
unter einem Modell ohne Erlaubnis dafür. Zugunsten einer anderen Person wirken beide, zugunsten der auslösenden wird die
Änderung abgewiesen und auditiert, auch über mehrere Verarbeitungsschritte.

[Slice 291](../done/slice-291-rechtewirksame-objektmutation-und-sperrwahl-anbinden.md) bindet den
Objektbefehl und das Rückschreiben, nicht den Weg über Prozess und mehrere Schritte.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Zuweisungsschranke und Entzug am Prozessbefehl —
  [Slice 300](../done/slice-300-prozesszuweisung-und-entzug-geschuetzt-ausfuehren.md) bindet sie;
  dieser Slice nutzt sie.
- Urheber über Relationspfade und andere Auslöser als `ObjectChanged.v2` —
  [Slice 061](../open/slice-061-urheber-ueber-relationspfade-und-andere-ausloeser.md).
- Entscheiden auf dem Stand des Ereignisses —
  [Slice 057](../open/slice-057-entscheiden-auf-dem-stand-des-ereignisses.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Ein freigegebenes Regelpaket mit berechnetem Attribut und ein Prozess, der eine Beziehung anlegt, laufen am
      produktiven Einstieg zugunsten einer anderen Person: Wert und Beziehung stehen mit Aufträgen, Outbox und Audit.
- [ ] Zugunsten der auslösenden Person werden Rückschreiben und Prozessbefehl abgewiesen und auditiert, ohne Wert und
      Beziehung, mit mindestens zwei Verarbeitungsschritten zwischen Auslöser und Wirkung.
- [ ] Eine Gegenprobe, die die Urheber an einem der Schritte verliert, macht den Fall rot; sie steht mit Ergebnis in §3.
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
| Regelpaket und Prozessdefinition des Durchstichs | neu | Berechnetes Attribut und Prozess mit Beziehung |
| PostgreSQL-Durchstich der Hintergrundverarbeitung | neu | Liefer-Punkte 1 bis 3 nach [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) „Boundary (Hintergrundverarbeitung)“ |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Slices 291 und 300 liegen in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Prozess braucht eine Activity, die keine registrierte
  ausführt; dann wartet der Slice auf
  [Slice 297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md).
- `in-progress` → `open` (blockiert): Die Urheber gehen zwischen zwei Schritten verloren, und die Spezifikation legt
  den Träger nicht fest; dann entscheidet der Architect zuerst.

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

- Die Reihenfolge der Worker im Durchstich ist nicht erzwungen; ein Fall, der nur in einer Reihenfolge läuft, belegt
  die Zwischenschritte nicht.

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

**Vorgelagert — offene Beobachtungen sichten:** Beim Start gegen `../observations/` zu sichten, darunter
[Verhalten erst im ganzen Weg](../observations/BEO-ALL/verhalten-erst-im-ganzen-weg/state.md).

Alle berührten Sub-Areas GF.

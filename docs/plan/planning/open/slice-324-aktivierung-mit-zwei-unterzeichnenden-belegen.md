# Slice slice-324: Aktivierung mit zwei Unterzeichnenden belegen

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
[ADR-0050](../../adr/0050-regelpakete-unterschriften-bindung-und-reihenfolge.md)

**Berührte Spec-Stellen:** SPEC-386 Nr. 4 e) und Nr. 9 · SPEC-404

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

**Ziel:** Der ganze Weg hält [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) „Boundary
(Aktivierung eines Regelpakets)“: Ein von zwei Personen mit Identität unterzeichnetes Regelpaket, dessen berechnetes
Attribut eine Zuordnung im Ziel verlangt, gibt beiden wie allen anderen Wert und Zuordnung. Der Gegenfall „Negative
(Aktivierung ohne zwei Personen)“ läuft mit, weil die Boundary ohne ihn auch eine Regel hält, die alle Unterzeichnenden
ausnimmt.

[Slice 291](../done/slice-291-rechtewirksame-objektmutation-und-sperrwahl-anbinden.md) prüft das
Rückschreiben eines Aktivierungsauftrags mit dem Objekt als bestehendem; die Zuordnung im Ziel prüft der
`DerivedEffectGuard` nach SPEC-404, den die Referenzkomposition noch nicht bindet.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Umsetzung von `DerivedEffectGuard` selbst — sie gehört zu `open-iam-provisioning` in `wave-005-iam`; dieser
  Slice startet erst, wenn sie gebunden ist.
- Prozess-Wirkbeginn bei der Aktivierung —
  [Slice 289](../done/slice-289-prozess-wirkbeginn-und-abbrueche-bei-paketaktivierung-binden.md).
- Die Bedingung von SPEC-402 Nr. 9 e) an der Zuweisungsschranke (Ausnahme aus `ACTIVATION` nur, solange Ersteller
  und Freigebender beim Stand der Prüfung verschiedene Personen sind) —
  [slice-356](slice-356-ausnahme-aus-aktivierung-und-zielfreigabe-an-die-personenbedingung-binden.md). Schreibt dieser
  Slice als erster `onlyBy` `ACTIVATION` (SPEC-402 Nr. 9 b)), landet er nicht vor slice-356 (§4).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Nach der Aktivierung eines von zwei Personen mit Identität unterzeichneten Pakets tragen beide wie die übrigen
      Identitäten den berechneten Wert, mit Aufträgen und Audit in PostgreSQL.
- [ ] Die verlangte Zuordnung im Ziel entsteht für beide Unterzeichnenden; `DerivedEffectGuard` lässt sie zu.
- [ ] Unterzeichnet eine Person mit Identität und ein Principal ohne Identität, bleibt der Wert der Person unbestimmt
      und sie erhält daraus keine Zuordnung.
- [ ] **E2E-Szenarien:** `POL-E2E-049`, `POL-E2E-052` laufen vollständig in `make e2e-embedded`. Jeder Teilfall des
      Wortlauts hat einen Fall mit roter Mutation; sein `@spec`-Tag nennt die Kennung. §3 führt je Teilfall eine Zelle,
      bevor der Slice nach `in-progress/` geht.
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
| Regelpaket, Abbildung und Unterschriften des Durchstichs | neu | Zwei Unterzeichnende mit Identität; Gegenfall mit Principal ohne Identität |
| Durchstich des ganzen Wegs mit Ziel | neu / update | Liefer-Punkte 1 bis 3 nach [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Referenzkomposition bindet eine Umsetzung von `DerivedEffectGuard` nach
SPEC-404; ohne sie endet ihr Start mit `PORT_NOT_CONFIGURED`.
Schreibt der Slice als erster `onlyBy` `ACTIVATION`, liegt
[slice-356](slice-356-ausnahme-aus-aktivierung-und-zielfreigabe-an-die-personenbedingung-binden.md) in `done/` oder
läuft vor ihm; sonst nimmt die Zuweisungsschranke die Einträge der Unterzeichnenden ohne die Personenbedingung aus.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Zuordnung im Ziel braucht einen Connector-Pfad, den der
  Durchstich nicht aufbaut.
- `in-progress` → `open` (blockiert): Die Spezifikation legt nicht fest, wie die Unterzeichnenden als Urheber in den
  Vergleich nach SPEC-404 eingehen.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Alle Liefer-Punkte sind belegt, `make gates` und die bestehenden E2E-Targets nach
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b) sind grün, und die Closure-Notiz
verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der Wert der Unterzeichnenden hängt allein an der Herkunftsart `ACTIVATION` im Vergleich der Urheber; ein Fall,
  der nur den Wert prüft, unterscheidet das nicht von einer Ausnahme für alle Unterzeichnenden.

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

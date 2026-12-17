# Slice slice-380: Objekt- und Relationsbefehle eines Prozesses anbinden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) „Boundary (Hintergrundverarbeitung)“
· [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) · [ADR-0046](../../adr/0046-urheber-und-prozessbefehle.md)

**Berührte Spec-Stellen:** SPEC-401 Nr. 1 bis 3 b) und e) · SPEC-386 Nr. 4 d) · SPEC-402

**Verantwortlich:** Claude · Zweig `slice-380`

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Prozess führt die Objekt- und Relationsbefehle aus SPEC-401 Nr. 1 aus. SPEC-401 Nr. 3 b) sagt: „Die
Objektkomponente stellt die Objekt- und Relationsbefehle“; angebunden sind heute allein `ASSIGN_ROLE` und
`END_ASSIGNMENT` der Zuweisungsschranke. Ein Regelpaket mit `CREATE_RELATION` weist schon das Lesen ab („kein Befehl
dieses Wegs“, `RulePackage.commandStep`). Damit hält der Slice den Teil von
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) „Boundary (Hintergrundverarbeitung)“, den
[slice-323](../done/slice-323-hintergrundverarbeitung-zu-eigenen-gunsten-belegen.md) als Abweichung offen ließ:
einen Prozess, „der eine Beziehung anlegt“, der zugunsten einer anderen Person wirkt und zugunsten der auslösenden mit
den Urhebern der Instanz abgewiesen wird (SPEC-386 Nr. 4 d)).

Herkunft: §6 Eintrag 2 von [slice-323](../done/slice-323-hintergrundverarbeitung-zu-eigenen-gunsten-belegen.md),
Ausgang „eingetreten“ (Code-Review F-1, Nachschau N-1, Verifikation Auflage A-3). Die Objektbefehle stehen im selben
Satz von Nr. 3 b) und haben ebenfalls keinen Handler; sie gehen denselben Weg über die Objektkomponente und kommen
deshalb mit.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `REQUEST_ASSIGNMENT` — `open-iam-governance` stellt ihn (SPEC-401 Nr. 3 b)); er gehört zum Antragsweg in
  `wave-005-iam`, nicht zur Objektkomponente.
- Befehle aus einer Activity (`ProcessCommands`) —
  [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md); dieser Slice bindet die Handler, die
  beide
  Wege nutzen, und belegt sie über `APPLY_COMMAND`.
- Standwahl über Kandidaten (`ProcessCandidateCommandHandler`, SPEC-401 Nr. 4) —
  [slice-057](../open/slice-057-entscheiden-auf-dem-stand-des-ereignisses.md); bis dahin nutzt der Kern `execute`.
- Urheber über Relationspfade und andere Auslöser als `ObjectChanged.v2` —
  [slice-061](../open/slice-061-urheber-ueber-relationspfade-und-andere-ausloeser.md).
- `DELETE_RELATION` mit `unknown` (SPEC-402 Nr. 8) —
  [slice-354](../open/slice-354-entziehende-prozessbefehle-mit-unbekannten-urhebern-begrenzen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Die Objektkomponente stellt Handler für `CREATE_OBJECT`, `UPDATE_OBJECT`, `CREATE_RELATION`, `DELETE_RELATION`
      und `REPLACE_RELATION` (SPEC-401 Nr. 1, Nr. 3 b)), die Referenzkomposition bindet sie, und ein Regelpaket mit
      diesen Befehlen wird gelesen und aktiviert. Fälle in `make test` je Befehl: Wirkung, `NO_EFFECT` nach der
      Spalte der Tabelle in Nr. 1, verwalteter Typ bzw. verwaltete Relation (`MANAGED_TYPE_WRITE_REJECTED`), bei
      `UPDATE_OBJECT` ein `objectId` fremden Typs (`OBJECT_NOT_FOUND`); `REPLACE_RELATION` mit und ohne bisherige
      Relation.
- [ ] Die Handler prüfen nach SPEC-401 Nr. 2 mit den Urhebern der Instanz (SPEC-386 Nr. 4 d)). Zustandsraum je
      Relationsbefehl: Begünstigter ist die Person eines auslösenden Urhebers oder eine andere Person. Im ersten Stand
      endet der Befehl mit `OWN_ADVANTAGE_REJECTED`, die Instanz geht ohne Wiederholung nach `FAILED` (SPEC-401 Nr. 3
      e) (3)), Audit `REJECTED`, keine Relation; im zweiten wirkt er mit Audit `EXECUTED`.
- [ ] Ein Fall im PostgreSQL-Durchstich hält [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)
      „Boundary (Hintergrundverarbeitung)“ für einen Prozess, der eine Beziehung des Objektmodells anlegt: zugunsten
      einer anderen Person wirkt er, zugunsten der auslösenden wird er abgewiesen und auditiert, mit mindestens zwei
      Verarbeitungsschritten zwischen Auslöser und Wirkung. Der Fall nutzt den Aufbau von
      `MutationRightsBackgroundPostgresTest` ohne eigene Datenbank.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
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
| `blf-engine` `ObjectComponent` (Handler der Prozessbefehle) | update | Liefer-Punkte 1 und 2 (SPEC-401) |
| `referenzanwendung` `Basiskomposition` | update | Bindung der Handler (SPEC-401 Nr. 3 b)) |
| Tests in `blf-engine` | update | Fälle aus Liefer-Punkt 1 und 2 |
| `MutationRightsModel`, `MutationRightsBackgroundPostgresTest` | update | Liefer-Punkt 3 (Boundary) |
| `harness/sensors/durchstich.md` | update | Fall und §Grenze (heute: fehlender Relationsbefehl) |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |

Der Abgleich vor dem Code liest SPEC-401 Nr. 1 bis 3, SPEC-386 Nr. 4 d) und Nr. 9 b) und §3 von
[slice-323](../done/slice-323-hintergrundverarbeitung-zu-eigenen-gunsten-belegen.md) („Abgleich vor dem Code“,
„Befund beim ersten Lauf“). Die Fälle folgen dem Wortlaut der Spezifikation, nicht der Ausgabe.

- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-323](../done/slice-323-hintergrundverarbeitung-zu-eigenen-gunsten-belegen.md) liegt in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Objektbefehle brauchen mehr als die Bindung, etwa eine
  eigene Prüfung der `properties` beim Ausführen; dann gehen sie in einen eigenen Slice, und dieser behält die
  Relationsbefehle.
- `in-progress` → `open` (blockiert): Die Prüfung nach SPEC-401 Nr. 2 verlangt für Relationsbefehle aus einem Prozess
  eine Form, die die Spezifikation nicht festlegt; dann entscheidet der Architect zuerst.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` und `make e2e-embedded` sind grün, und die Closure-Notiz verankert Review
und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Jeder Fall im Durchstich verlängert ihn; die E2E-Targets nähern sich Trigger T3 von
  [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md)
  (`BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger`). Der Plan nennt die Dauer des Falls mit Stand.
- Der `DesiredStateRecorder` der Komposition lässt Zuweisungen über einen Prozess scheitern
  ([slice-246](../open/slice-246-rollenberechtigungen-als-typisierte-liste.md)); ein Fall, der Zuweisung und Beziehung
  verbindet, braucht den Teilnehmer `reported` der Fixture.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt
`blf-engine`, die Komposition und den Durchstich der Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Start gegen `../observations/` zu sichten, darunter
`BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger`.

Alle berührten Sub-Areas GF.

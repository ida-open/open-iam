# Slice slice-360: Bericht der Modellprüfung festlegen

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
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md).

**Berührte Spec-Stellen:** `SPEC-387` Nr. 9 b) (Bericht) · `SPEC-384` Nr. 3 · `SPEC-388` Nr. 1 c).

**Verantwortlich:** Claude (Zweig `slice-360`).

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `SPEC-387` Nr. 9 b) legt fest, wie der Bericht von `PolicyModelCompiler.checkCandidate` einen Verstoß nennt:
die Form des Feldpfads, die `ruleId` eines Verstoßes außerhalb einer Regel und bei doppelter `ruleId`, und den Bericht,
wenn `PackageRef` oder Inhalt nicht zum Stand in `checkedEnvelope` passt. Code und Fälle in `blf-policy` folgen dem
Satz.

Drei Spec-Lücken aus [slice-343](../done/slice-343-lesen-von-modellpaket-und-prueffaellen-belegen.md) §6
(Verifikation A-2): Nr. 9 b) nennt „Feldpfad ohne Wert“, aber keine Form und nicht, ob er das verletzte Feld oder das
umgebende Objekt nennt; beim unbekannten `typeId` eines geschützten Attributs nennt er den Eintrag. Die Fälle aus
slice-343 prüfen deshalb nur, dass der Pfad den Schlüssel enthält, und bleiben grün, wenn eine Mutation ein fehlendes
Behälterfeld durch `{}` ersetzt (Nachschau F-9, Proben X01, X03, X10, X25). Welche `ruleId` ein Verstoß außerhalb einer
Regel trägt, prüft kein Fall (Probe T05 grün). Für einen `PackageRef`, der nicht zum Inhalt passt, ist kein Bericht
festgelegt.

**Bündelung:** Alle drei Lücken liegen in derselben Stelle (Nr. 9 b)) und im selben Bericht; ein Architect-Durchgang
legt die Form eines Verstoßes in einem Zug fest. Drei Slices änderten dreimal denselben Helfer `rejected` der Fälle.

Zuerst ein **Architect-Durchgang**, danach baut der Implementer die Fälle zum Satz und gleicht den Code an.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Nicht „je Verstoß“ — die Abweichung, dass der Bericht nur den ersten Verstoß nennt, trägt
  [slice-363](../open/slice-363-jeden-verstoss-und-jedes-pflichtfeld-des-modells-melden.md); hier wird die Form eines
  einzelnen
  Verstoßes festgelegt, die er dann je Verstoß meldet.
- Keine Änderung am Lastenheft — die Form des Berichts ist eine technische Festlegung.
- Keine Fälle zur Auswertung des Modells — die trägt slice-330 aus `wave-011-testabdeckung`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Eine Entscheidung des Architects legt in `SPEC-387` Nr. 9 b) die Form des Feldpfads (verletztes Feld oder
      umgebendes Objekt), die `ruleId` eines Verstoßes außerhalb einer Regel und bei doppelter `ruleId` und den Bericht
      bei nicht passendem `PackageRef` oder Inhalt fest, mit Zeile in der Historie; eine ADR nur, wenn der Weg
      Architektur-Wirkung hat, dann mit `SPEC-387` in `Schärft:`.
- [ ] Code und Fälle in `blf-policy` folgen dem Satz: Der Helfer `rejected` prüft die festgelegte Form statt `key in
      path`; je Punkt ein Fall zu [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell). Die Proben
      X01, X03, X10, X25 und T05 aus slice-343 §3 werden rot oder sind mit dem Satz äquivalent; jedes Glied einzeln
      mutiert in einem eigenen Arbeitsbaum (`AGENTS.md` §6).
- [ ] `make gates` grün; ändert sich Hauptcode, fährt die Closure die drei Durchstiche nach
      [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a).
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
| `spec/specification.md` (`SPEC-387` Nr. 9 b), Historie) | update | Entscheidung des Architects |
| `blf/core/blf-policy/src/main/` (`TenantModelPolicy`, `ModelPackageReader`, `ModelCaseReader`) | update, falls der Bericht abweicht | Bericht folgt dem Satz |
| `blf/core/blf-policy/src/test/` (`ModelFixture`, `ModelPackageReadTest`, `ModelCaseReadTest`) | update | Fälle zum Satz |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

- Ausgang: Mutationstabelle in slice-343 §3 (T05, Gegenproben X01 bis X25 der Nachschau). Die Fälle prüfen heute
  `key in path` als Teilzeichenkette.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Kein Slice, der `blf-policy` ändert, liegt in `in-progress/`; aus
`wave-011-testabdeckung` hält weder slice-330 noch slice-331 `in-progress/`, weil beide den Helfer `rejected` nutzen.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Entscheidung ändert auch den Bericht von `check` bei der
  Aktivierung (`SPEC-384` Nr. 5) über `blf-policy` hinaus; dann trennt der Planner die Teile.
- `in-progress` → `open` (blockiert): Die Entscheidung braucht eine Änderung des Lastenhefts.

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

- Eine andere Form des Feldpfads ändert jeden Fall, der `rejected` nutzt; entfallen Zeilen, sinkt die Abdeckung von
  `blf-policy` gegen ihre Untergrenze.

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

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt die Spezifikation und
`blf-policy`.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-11 durchgegangen. Treffer:
`BEO-ALL/tragende-stelle-ohne-fall` (verkörpert) — jedes Glied einzeln mutieren;
`BEO-ALL/erwartungsmenge-aus-dem-ist-abgeleitet` (verkörpert) — Erwartungen aus dem Satz, nicht aus dem Ist.

Alle berührten Sub-Areas GF.

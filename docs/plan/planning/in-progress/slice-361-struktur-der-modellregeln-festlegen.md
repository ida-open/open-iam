# Slice slice-361: Struktur der Modellregeln festlegen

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

**Berührte Spec-Stellen:** `SPEC-384` Nr. 1 bis 3 (Struktur, Regel, Prüfung des Inhalts) und Nr. 5 ·
`SPEC-385` Nr. 7 a).

**Verantwortlich:** Claude (Zweig `slice-361`).

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `SPEC-384` Nr. 1 bis 3 legt fest, was die Struktur einer Regel des Modells heute offenlässt, und
`ModelPackageReader` und `ModelRelations` folgen dem Satz: der Standardwert von `onDenied`; ein Zieltyp einer
Relationsregel, der nicht zur Relation passt, und ein nicht eindeutiger Zieltyp einer Zielbedingung; ein leerer `path`
einer Regel; die Form von `ruleId` (`SPEC-461` gilt für Regelpakete) und von `definitionId`; ein doppeltes geschütztes
Attribut, eine leere und eine doppelte Aktion.

Spec-Lücken aus [slice-343](../done/slice-343-lesen-von-modellpaket-und-prueffaellen-belegen.md) §6 (Verifikation
A-2). Die Mutationen P12, P21, P50, P64, P65, P115, R02 und R17 in slice-343 §3 blieben grün, weil keine Zusage den Fall
trägt. `onDenied` hat zwei Lesarten: Die Struktur in Nr. 1 führt es ohne `?`, `SPEC-385` Nr. 7 a) nennt „ohne Angabe
`HIDE`“; die Fälle von slice-343 folgen der Struktur (Code-Review F-6).

**Übernommen aus [slice-360](../done/slice-360-bericht-der-modellpruefung-festlegen.md)** §3 („Benannt statt
gebaut“): Legt der Satz einen dieser Verstöße fest, nennt sein Fall den Feldpfad nach `SPEC-387` Nr. 9 b) (1), und der
Leser folgt: beim doppelten geschützten Attribut den späteren Eintrag `protectedAttributes[<Index>]` (heute
`$.policyModel`), bei der doppelten Aktion den späteren Eintrag `actions[<Index>]` (heute `actions`), beim Zieltyp, der
nicht zur Relation passt, `target.typeId` (heute `target`).

**Übernommen aus [slice-363](../done/slice-363-jeden-verstoss-und-jedes-pflichtfeld-des-modells-melden.md)**
§6: Seit der Bericht je Verstoß meldet, weist `RulePackageCatalog` bei der Übergabe mit dem ersten Eintrag der nach
`SPEC-387` Nr. 10 c) geordneten Liste ab. `SPEC-384` Nr. 3 und Nr. 5 legen nicht fest, welcher Code die Übergabe
abweist, wenn `RULE_PACKAGE_REJECTED` und `POLICY_RELATION_TARGET_MISSING` zugleich anstehen; der Durchgang legt es fest
oder hält die Freiheit ausdrücklich fest.

**Bündelung:** Alle Punkte liegen in der Struktur einer Regel (Nr. 1 bis 3) und in den Lesern `ModelPackageReader` und
`ModelRelations`; ein Architect-Durchgang über diese Struktur entscheidet sie zusammen. Die Prüffälle (Nr. 4) trägt
[slice-362](../open/slice-362-struktur-der-prueffaelle-festlegen.md), weil sie eine eigene Struktur und einen eigenen
Leser
haben.

Zuerst ein **Architect-Durchgang**, danach folgen Leser und Fälle dem Satz.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Prüffälle — [slice-362](../open/slice-362-struktur-der-prueffaelle-festlegen.md).
- Kein Bericht eines Verstoßes (Form des Feldpfads, `ruleId`) —
  [slice-360](../done/slice-360-bericht-der-modellpruefung-festlegen.md).
- Keine Erweiterung der Aktionen, Ressourcen oder Ausdrücke —
  [slice-364](../open/slice-364-ausdruecke-und-werte-des-modells-angleichen.md) und
  [slice-365](../open/slice-365-aktionen-und-datensaetze-im-modell-annehmen.md) gleichen das Profil an die bestehenden
  Sätze an;
  hier geht es um offene Sätze.
- Keine Änderung am Lastenheft — die Punkte sind technische Festlegungen der Struktur.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Eine Entscheidung des Architects legt in `SPEC-384` Nr. 1 bis 3 je Punkt aus §1 eine Zusage oder ausdrücklich die
      Freiheit fest, für `onDenied` zusammen mit `SPEC-385` Nr. 7 a), mit Zeile in der Historie; eine ADR nur, wenn der
      Weg Architektur-Wirkung hat, dann mit `SPEC-384` in `Schärft:`.
- [ ] Leser und Fälle folgen dem Satz: je Punkt ein Fall zu
      [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) mit `RULE_PACKAGE_REJECTED` oder Annahme;
      die Proben P12, P21, P50, P64, P65, P115, R02 und R17 aus slice-343 §3 werden rot oder sind mit dem Satz
      äquivalent; jedes Glied einzeln mutiert in einem eigenen Arbeitsbaum (`AGENTS.md` §6).
- [ ] `make gates` grün; ändert sich ein Auslöser, fährt die Closure die bestehenden E2E-Targets nach
      [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b).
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
| `spec/specification.md` (`SPEC-384` Nr. 1 bis 3, `SPEC-385` Nr. 7 a), Historie) | update | Entscheidung des Architects |
| `blf/core/blf-policy/src/main/` (`ModelPackageReader`, `ModelRelations`) | update, falls ein Satz vom Code abweicht | Leser folgt dem Satz |
| `blf/core/blf-policy/src/test/` (`ModelPackageReadTest`) | update | Fälle zum Satz |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

- Ausgang: Mutationstabelle in slice-343 §3. Heute weist der Code in jedem Punkt strenger ab, als ein Satz es
  verlangt; ein Punkt, der frei wird, macht den Leser nachsichtiger.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Kein Slice, der `blf-policy` ändert, liegt in `in-progress/`; aus
`wave-011-testabdeckung` hält weder slice-330 noch slice-331 `in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Ein Punkt verlangt eine Änderung der Auswertung
  (`SPEC-385`) über `onDenied` hinaus; dann trennt der Planner ihn ab.
- `in-progress` → `open` (blockiert): Ein Punkt braucht eine Änderung des Lastenhefts.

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

- Wird eine heute abgewiesene Form zulässig, nimmt der Leser Modelle an, die er bisher abwies; die Fälle aus
  slice-343 zu dieser Abweisung ändern sich mit.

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
`BEO-ALL/lesart-ohne-kennzeichnung-im-text` (verkörpert) — jede Lesart steht als solche im Satz.

Alle berührten Sub-Areas GF.

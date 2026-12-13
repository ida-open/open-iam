# Slice slice-362: Struktur der Prüffälle festlegen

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

**Berührte Spec-Stellen:** `SPEC-384` Nr. 4 (Prüffälle) · `SPEC-382` Nr. 1 h) · `SPEC-460` Nr. 4.

**Verantwortlich:** Claude (Zweig `slice-362`).

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `SPEC-384` Nr. 4 legt fest, was die Struktur eines Prüffalls heute offenlässt, und `ModelCaseReader` folgt dem
Satz: ob `action` zur Ressource passen muss; `objectId` nur bei `OBJECT`; `typeId` genau bei `OBJECT` und `NEW`;
`proposed` und `proposedRelations` nur bei `NEW`; die Grenzen eines Attributs (Skala, Präzision) für Werte eines
Prüffalls; leere und doppelte `caseId`; doppelte Kennungen in `identities`, `roles`, `principals` und `relations`; ein
doppeltes Objekt in `objects` (gleiche `typeId` und `objectId`); Identität und Objekt mit gleicher Kennung; ein Wert
zugleich konkret und unbestimmt.

Spec-Lücken aus [slice-343](../done/slice-343-lesen-von-modellpaket-und-prueffaellen-belegen.md) §6 nach
`580d6447f` (Verifikation A-2, A-6). Die Mutationen P14, C02, C42, C47, C47b, C49, C54b, C62, C67 bis C71, C79, C85 und
C86 in slice-343 §3 blieben grün, weil keine Zusage den Fall trägt. Die doppelte Berechtigung einer Rolle gehört nicht
dazu: Sie trägt `SPEC-308` Nr. 1 a), slice-343 hat den Fall (Nachverifikation, H-3).

**Übernommen aus [slice-360](../done/slice-360-bericht-der-modellpruefung-festlegen.md)** §3 („Benannt statt
gebaut“): Legt der Satz einen dieser Verstöße fest, nennt sein Fall den Feldpfad nach `SPEC-387` Nr. 9 b) (1), und der
Leser folgt: bei der doppelten `caseId` `testCases[<Index>].caseId` des späteren Falls (heute `$.policyModel`), bei der
doppelten Identität bzw. Rolle `identityId` bzw. `roleId` des späteren Eintrags (heute der Eintrag), beim doppelten
Objekt `objectId` des späteren Eintrags oder, als Bedingung über `typeId` und `objectId`, den Eintrag, je nach
Festlegung (heute der Eintrag `….state.objects[<Index>]`), bei der doppelten Beziehung den späteren Eintrag
`relations[<Index>]` und bei Identität und Objekt mit gleicher Kennung das Feld der Kennung (heute beide `state`), bei
`typeId`, das nicht zur Art der Ressource passt, `resource.typeId` (heute `resource`), bei der Grenze eines Attributs
(Präzision, Skala) in einem Listenwert den Eintrag `….amounts[<Index>]` (heute das Feld `….attributes.amounts`).
`ModellKatalogTest` aus slice-395 legt heute `….attributes.amounts` fest; dieser Slice stimmt den Fall mit dem Leser ab.

**Bündelung:** Alle Punkte liegen in der Struktur `TestState` und `TestRequest` von Nr. 4 und im Leser
`ModelCaseReader`; ein Architect-Durchgang über diese Struktur entscheidet sie zusammen. Die Struktur der Regeln trägt
[slice-361](../done/slice-361-struktur-der-modellregeln-festlegen.md).

Zuerst ein **Architect-Durchgang**, danach folgen Leser und Fälle dem Satz.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Struktur der Regeln — [slice-361](../done/slice-361-struktur-der-modellregeln-festlegen.md).
- Keine Datensätze (`records`, `recordKind`) im Prüffall —
  [slice-365](../open/slice-365-aktionen-und-datensaetze-im-modell-annehmen.md) nimmt sie nach `SPEC-384` Nr. 4 b) an.
- Keine Wahrheitswerte und Wertformen nach `SPEC-460` Nr. 4 — die Abweichung trägt
  [slice-364](../open/slice-364-ausdruecke-und-werte-des-modells-angleichen.md).
- Keine Änderung am Lastenheft — die Punkte sind technische Festlegungen der Prüffälle.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Eine Entscheidung des Architects legt in `SPEC-384` Nr. 4 je Punkt aus §1 eine Zusage oder ausdrücklich die
      Freiheit fest, mit Zeile in der Historie; eine ADR nur, wenn der Weg Architektur-Wirkung hat, dann mit `SPEC-384`
      in `Schärft:`.
- [ ] Leser und Fälle folgen dem Satz: je Punkt ein Fall zu
      [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell); die Proben aus §1 werden rot oder sind
      mit dem Satz äquivalent; jedes Glied einzeln mutiert in einem eigenen Arbeitsbaum (`AGENTS.md` §6).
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
| `spec/specification.md` (`SPEC-384` Nr. 4, Historie) | update | Entscheidung des Architects |
| `blf/core/blf-policy/src/main/` (`ModelCaseReader`) | update, falls ein Satz vom Code abweicht | Leser folgt dem Satz |
| `blf/core/blf-policy/src/test/` (`ModelCaseReadTest`) | update | Fälle zum Satz |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

- Ausgang: Mutationstabelle in slice-343 §3. Heute weist der Code in jedem Punkt strenger ab oder entscheidet
  ohne Satz; ein Punkt, der frei wird, macht den Leser nachsichtiger.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Kein Slice, der `blf-policy` ändert, liegt in `in-progress/`; aus
`wave-011-testabdeckung` hält weder slice-330 noch slice-331 `in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Grenzen eines Attributs verlangen eine Festlegung über
  die Prüffälle hinaus (Typen nach `SPEC-460`); dann trennt der Planner sie ab.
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

- Eine Zusage zu `action` und Ressource kann Prüffälle in ausgelieferten Modellen ungültig machen; der Plan sucht vor
  dem Code nach Modellen im Repo, die solche Fälle tragen.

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

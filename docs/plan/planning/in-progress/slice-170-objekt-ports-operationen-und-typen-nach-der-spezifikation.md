# Slice slice-170: Objekt-Ports: fehlende Operationen und Typen nach der Spezifikation

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:**
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung);
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) (Scope);
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
(Scope);
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-440` · `SPEC-001` · `SPEC-025` · `SPEC-279`

**Verantwortlich:** Claude Code (open-iam-w2), Zweig slice-170

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `ObjectCommandPort`, `ObjectQueryPort` und `ObjectInstance` in `blf-api` tragen die Operationen und
Typen von `SPEC-440` Nr. 1 und `SPEC-001`, die `slice-140` beim Abgleich gegen die Spezifikation als Abweichung benannt
hat (dort §3, „Abgleich“, ohne Träger), und die Fälle der Operationen laufen im Gerüst von `slice-134` gegen ein
Testdouble:

- `ObjectCommandPort`: `delete`, `createRelation` und `deleteRelation`; `ObjectCreation` um `schemaVersion?` und
  `relations[]`, `ObjectUpdate` um `schemaVersion?`, `addRelations[]` und `removeRelations[]`; neu `ObjectDeletion`,
  `RelationCreation`, `RelationDeletion` und `RelationWriteResult`; `ObjectWriteResult` um `schemaVersion`,
  `relations[]` und `decisions[]`.
- `ObjectQueryPort`: `list`, `getRelation` und `listRelations`; neu `RelationQuery` und `RelationPage`; `ObjectPage`
  (`slice-140` legt ihn für `findByAttribute` an; der Rest, den `list` nach `SPEC-440` Nr. 4 b) verlangt, kommt hinzu).
- `ObjectInstance`: Feld `id` statt `objectId`, dazu `tenantId` und `schemaVersion` nach `SPEC-001`.

Der Slice trägt damit den Rest, den `slice-149` für ausgehende Relationen offen lässt, **soweit die Spezifikation ihn
am Driving Port festlegt**: `delete` entfernt die ausgehenden Relationen in derselben Transaktion (`SPEC-440` Nr. 2 f)),
eingehende Referenzen weisen mit `OBJECT_REFERENCED` ab, `createRelation` mit fehlender Quelle weist mit
`OBJECT_NOT_FOUND` ab (Nr. 3). Was `RelationStore` und `ObjectStore` bei ausgehender Relation und fehlender Quelle
melden (`OBJECT_REFERENCED`, `RELATION_INVALID`), legt `SPEC-441` Nr. 4 c) nicht ausdrücklich fest; das bleibt die
Lücke von `slice-149` und die Frage an den Architect, kein Gegenstand hier.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `ObjectStore`, `RelationStore` und ihre Fälle — `slice-149`; andere Familie (Driven Ports).
- `SchemaQueryPort` und die Typregistratur — `slice-145`.
- Umsetzung in `blf-engine` (Object-Komponente), Berechtigung, Audit-Ereignisse und Ereignisse der Outbox —
  `wave-004-kern`; hier Deklaration, Doubles und die Fälle, die der Port allein beantwortet.
- Die Verträge der Object-Komponente (`AuthorizationStep`, `CatalogView`, `SPEC-440` Nr. 6) — gehören nicht zur
  öffentlichen API; die Object-Komponente baut sie, `wave-004-kern`.
- REST-Adapter über diese Operationen (`SPEC-467`) — Komposition, `wave-007-kompositionen`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `ObjectCommandPort`, `ObjectQueryPort` und `ObjectInstance` führen die Operationen, Typen und Felder der Liste
      in §1; jeder Aufrufer in Kern, IAM-Modulen und Referenzanwendung ist nachgezogen, `make durchstich` und die
      beiden anderen Durchstiche grün.
- [ ] Die Fälle der neuen Operationen (je Operation Happy, Boundary — `limit`, `cursor`, `expectedVersion` — und
      Negative nach `SPEC-440` Nr. 3, soweit der Port sie allein beantwortet) laufen im Gerüst von `slice-134` grün
      gegen ein vertragskonformes Testdouble und rot gegen eines mit Verletzung (Katalog der Verletzungen je Zusage).
- [ ] `make gates` grün.
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist (`docs/user/eigenen-adapter-schreiben.md`).
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-api/src/main` (`Objects.kt`, `Runtime.kt`) | update | Operationen und Typen der Liste in §1; `ObjectInstance` ändert Feldnamen |
| Aufrufer in `blf-engine`, `blf-process`, `blf-security`, `open-iam-*`, Referenzanwendung | update | mechanisch, eine Ursache: `ObjectInstance.id` und die neuen Felder und Operationen |
| `blf/testing/blf-testing` | update | Fälle der Operationen, Double, Katalog der Verletzungen |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

Der Implementer ergänzt die Zeilen nach seiner Lesung. Vor dem Code gelesen wird: `SPEC-440` Nr. 1 bis 4, `SPEC-001`,
`SPEC-025` (`ObjectPage`), `SPEC-125`; was die Spezifikation nicht festlegt (Form von `ObjectPage` für `list`, ob die
Elemente `ObjectInstance` oder Kennung und `version` sind), steht im Bericht als benannte Spec-Lücke und wird nicht
erfunden.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-140` liegt in `done/` (die Ports, die dieser Slice ändert, sind
gebaut), und kein Slice, der dieselbe Datei in `blf-api` ändert, liegt in `in-progress/`. Der Slice geht `slice-147`
voraus: Der Signaturstand legt die Abweichung von `SPEC-440` nicht ab. Er geht `slice-149` nicht voraus und folgt ihm
nicht; beide ändern verschiedene Dateien in `blf-api`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Nachzug der Aufrufer wächst über die mechanische
  Änderung hinaus (mehr als eine Ursache); die Fälle trennen sich dann von der Deklaration.
- `in-progress` → `open` (blockiert — Carveout?): `SPEC-440` Nr. 1 oder `SPEC-001` wird in Name, Operation oder Typ
  geändert.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- `ObjectInstance` ändert Feldnamen und trifft viele Aufrufer; ein übersehener Aufrufer bricht ein Modul —
  **Ausgang:** bei Closure.
- Die Spezifikation legt die Form von `ObjectPage` für `list` nicht fest — **Ausgang:** bei Closure.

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

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen: `BEO-ALL/dod-sagt-ungebautes-zu`
(verkörpert): die DoD sagt nur zu, was `SPEC-440` am Port festlegt; `BEO-ALL/tragende-stelle-ohne-fall` (verkörpert):
je Zusage ein Fall mit Einbau im Katalog; `BEO-ALL/randwert-ohne-fall` (verkörpert): `limit` und `cursor` sind Ränder.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

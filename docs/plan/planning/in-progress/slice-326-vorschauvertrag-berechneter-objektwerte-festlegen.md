# Slice slice-326: Vorschauvertrag berechneter Objektwerte festlegen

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

**Berührte Spec-Stellen:** SPEC-388 Nr. 1 d) · SPEC-386 Nr. 4 f) · `ARC-085`

**Verantwortlich:** Claude (Zweig `slice-326`).

**Autor:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Spezifikation, Sicht und `blf-api` führen denselben Vertrag für die Vorschau berechneter Werte.

SPEC-388 Nr. 1 d) zeigt einen Vertrag `CalculatedValuePreview` mit `PreviewValues { before: ObjectValue?, after:
ObjectValue? }`. Der Code führt `CalculatedValuePreview` mit skalaren Werten weiter und trägt die Form der
Spezifikation unter dem zweiten Namen `CalculatedObjectValuePreview`
([Slice 291](../done/slice-291-rechtewirksame-objektmutation-und-sperrwahl-anbinden.md), Verifikation V-5).
Der Architect entscheidet zwischen zwei Wegen: Die Spezifikation nennt beide Verträge und ihr Verhältnis, oder
`CalculatedValuePreview` trägt `ObjectValue`, und der skalare Vertrag samt zweitem Namen entfällt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Verhalten der Vorschau — Slice 291 hat es gebunden; hier geht es um Name und Form des Vertrags.
- Öffentliche API — die Verträge in `blf-api` sind nach SPEC-440 Nr. 6 keine; ein Doku-Update für Anwender entfällt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Eine Entscheidung des Architects legt Name und Form des Vorschauvertrags fest, als Satz der Spezifikation mit
      Zeile in ihrer Historie oder als ADR, die SPEC-388 in `Schärft:` nennt.
- [ ] `blf-api`, die Umsetzung in `blf-engine` und der Signaturstand (`make port-signaturen-check`) folgen der
      Entscheidung; die Vertragsfälle der Vorschau laufen gegen den festgelegten Vertrag.
- [ ] Die Sicht nennt den Vertrag in `ARC-085` und in der Tabelle der Verträge mit dem festgelegten Namen.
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
| `spec/specification.md` SPEC-388 Nr. 1 d), Fall `CVP-CT-01` in SPEC-304 und Historie | update (Architect, erledigt) | Festlegung des Vertrags |
| `spec/architecture.md` `ARC-085` und Vertragstabelle | keine Änderung | Beide nennen schon `CalculatedValuePreview` in `blf-engine` |
| `blf-api` `CalculatedValuePreview.kt` | update | `PreviewValues` trägt `ObjectValue?` |
| `blf-api` `CalculatedObjectValuePreview.kt` | delete | Zweiter Name und skalare Projektion entfallen |
| `blf-engine` `RuleGraphCalculationPreview` | update | Setzt `CalculatedValuePreview.preview` um |
| `blf-policy` `ModelRightsChangeGuard`, `MutationModelComparison`, `MutationModelComparisonTest` | update | Typnamen; kein Verhalten |
| `blf-testing` `CalculatedValuePreviewContract`, `memory/MemoryPreview`, `memory/PolicyDefect`, `PolicyViolationTest` | update | `CVP-CT-01` mit Listenwert, Gegenprobe |
| `tools/repo/ports/signaturstand.txt` | update | `make port-signaturen-schreiben` |

**Vermerk des Architects (2026-12-11).** Entschieden ist Variante 2: `CalculatedValuePreview` ist der einzige
Vorschauvertrag, `PreviewValues` trägt `ObjectValue?`; `CalculatedObjectValuePreview` mit `ObjectValuePreviewResult`,
`PreviewedObjectValue` und `ObjectPreviewValues` entfällt. Festgelegt in SPEC-388 Nr. 1 d) und im Fall `CVP-CT-01`
(SPEC-304), Historie 2026-12-11. Keine ADR: Die Entscheidung bringt den Code auf die schon spezifizierte Form eines
Vertrags in `blf-api` und ändert weder Modulabhängigkeiten noch Schichtung noch Fitness Functions.

Verglichen:

- Variante 1, die Spezifikation nennt beide Verträge — verworfen. Die skalare Projektion bildet jeden Listenwert auf
  `MissingInput` ab (`TypedValue` hat keine Listenvariante, SPEC-001); die Spezifikation müsste dieser Antwort eine
  zweite Bedeutung neben der fehlenden Referenz geben. Einziger Aufrufer des skalaren Vertrags sind der Fallkatalog und
  die Speicher-Umsetzung in `blf-testing`; die Fälle prüften damit eine Form, die `blf-policy` nicht verwendet.
- Variante 2 — gewählt. Ein Name in Spezifikation, Sicht, Code und Fallkatalog; `blf-policy` ändert nur Typnamen,
  `blf-engine` den Methodennamen. `TypedValue` ist Untertyp von `ObjectValue`, die bestehenden Erwartungen der Fälle
  bleiben gültig.
- Spezifikation übernimmt den Namen `CalculatedObjectValuePreview` — verworfen. Gleiche Codeänderung wie Variante 2,
  dazu Spezifikation, Sicht, Fallkennung `calculated-value-preview` und `docs/user/eigenen-adapter-schreiben.md`
  umbenannt, ohne Gewinn.
- Skalarer Vertrag bleibt als Hilfe in `blf-testing` — verworfen. Der Fallkatalog prüfte weiter eine Projektion statt
  des Vertrags (§6).

**Rückführung nach §4 tritt nicht ein.** Der Wegfall des skalaren Vertrags trifft allein `blf-testing`, dessen
Umstellung §6 verlangt; `blf-policy` verwendet schon die Objektform und bekommt nur Typnamen, die Referenzanwendung
baut `RuleGraphCalculationPreview` und bleibt unverändert.

**Schritte des Implementers:**

1. `blf-api`: In `CalculatedValuePreview.kt` `PreviewValues(before: ObjectValue?, after: ObjectValue?)`; KDoc nennt,
   dass jede Form nach SPEC-001 steht. `CalculatedObjectValuePreview.kt` löschen.
2. `blf-engine`: `RuleGraphCalculationPreview : CalculatedValuePreview`, `previewObjectValues` wird `preview` mit
   `PreviewResult`, `PreviewedValue`, `PreviewValues`. Kein Verhalten ändert sich.
3. `blf-policy`: Konstruktorparameter `preview: CalculatedValuePreview`, Aufruf `preview.preview(...)`, Typen in
   `MutationModelComparison` und `MutationModelComparisonTest` nachziehen.
4. `blf-testing`: `PreviewWorld.activateStand` legt zusätzlich ein berechnetes Attribut `PreviewContract.SCORES`
   (`IntegerList`, Wert `[score]`) an, KDoc nachziehen. `CVP-CT-01` wählt `score` und `SCORES` und erwartet für
   `SCORES` die Paare als `ObjectValue.IntegerList`; `ISO-01` bleibt bei `score`. `MemoryPreview` berechnet `SCORES`.
5. Gegenprobe: neuer `PolicyDefect.PREVIEW_LIST_AS_MISSING` (Speicher-Umsetzung liefert `MissingInput`, sobald ein
   Listenwert vorkommt) und `PREVIEW_LIST_AS_SCALAR` (liefert `TypedValue.Integer` des ersten Elements); beide als
   Zeilen in `PolicyViolationTest`, erwartet rot in `CVP-CT-01`.
6. `make port-signaturen-schreiben`, danach `make port-signaturen-check`; `grep -rn CalculatedObjectValuePreview`
   außerhalb von `docs/plan/planning/done/` und `docs/reviews/` ist leer.
7. `make test`, `make contract-test`, `make gates`.

**Muss rot werden:** die beiden Defekte aus Schritt 5 in `CVP-CT-01`; eine Erwartung von `SCORES` als
`TypedValue` statt `IntegerList` (Mutation im Fallkatalog, `sameEntries` meldet die Abweichung); die bestehenden
Defekte der Vorschau in `PolicyViolationTest` bleiben rot. Nicht rot werden kann ein Fehler in
`RuleGraphCalculationPreview`: Der Fallkatalog läuft allein gegen die Speicher-Umsetzung. Fälle gegen die Engine
schließt §1 aus (Verhalten), und `slice-334` schließt sie mit Verweis auf diesen Slice aus; die Closure nennt deshalb
ihren Träger.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Slice 291 liegt in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Wegfall des skalaren Vertrags trifft Aufrufer außerhalb
  von `blf-engine`; dann trägt ein eigener Slice deren Umstellung.
- `in-progress` → `open` (blockiert): Der Architect verlangt eine Entscheidung, die eine Accepted-ADR ablöst.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Entscheidung liegt vor, Spezifikation, Sicht und Code nennen denselben Vertrag, `make gates` ist grün, und die
Closure-Notiz verankert den Review.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Vertragsfälle `CVP-CT-01` und `ISO-01` laufen gegen den skalaren Vertrag; ein Umbenennen ohne Umstellung der
  Fälle lässt sie grün, ohne die Objektwerte zu prüfen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt Spezifikation, Sicht
und die Ports von `blf-api`.

**Vorgelagert — offene Beobachtungen sichten:** Beim Start gegen `../observations/` zu sichten.

Alle berührten Sub-Areas GF.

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

- Verhalten der Vorschau — Slice 291 hat es gebunden; hier geht es um Name und Form des Vertrags. Fälle gegen
  `RuleGraphCalculationPreview` gehören dennoch in diesen Slice: Sie ändern kein Verhalten, sondern halten fest, was
  der Vertrag zusagt, und ohne sie fiele die entfernte skalare Projektion in der Engine nicht auf (Review F-4).
  `slice-334` schließt die Vorschau mit Verweis auf diesen Slice aus, und `wave-011-testabdeckung` legt ihre Fälle
  dem Slice zu, der ihren Vertrag festlegt; einen anderen Träger gibt es nicht.
- Öffentliche API — die Verträge in `blf-api` sind nach SPEC-440 Nr. 6 keine. Für Anwender ändert sich allein der
  Aufbau des Testkits: `PreviewWorld.activateStand` verlangt das Attribut `scores`; das steht in
  `docs/user/eigenen-adapter-schreiben.md` (Review F-6).
- Fälle am Guard (`ModelRightsChangeGuard`, `MutationModelComparison`) — ihr Träger ist `slice-331` (§6).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Eine Entscheidung des Architects legt Name und Form des Vorschauvertrags fest, als Satz der Spezifikation mit
      Zeile in ihrer Historie oder als ADR, die SPEC-388 in `Schärft:` nennt.
- [x] `blf-api`, die Umsetzung in `blf-engine` und der Signaturstand (`make port-signaturen-check`) folgen der
      Entscheidung; die Vertragsfälle der Vorschau laufen gegen den festgelegten Vertrag.
- [x] Die Sicht nennt den Vertrag in `ARC-085` und in der Tabelle der Verträge mit dem festgelegten Namen.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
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
| `blf-engine` `RuleGraphCalculationPreviewTest` (`src/test`) | new | Fälle gegen die Vorschau der Engine (Review F-4) |
| `docs/user/eigenen-adapter-schreiben.md` | update | Aufbau `PreviewWorld.activateStand` mit `scores` (Review F-6) |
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
Defekte der Vorschau in `PolicyViolationTest` bleiben rot. Ein Fehler in `RuleGraphCalculationPreview` wird
in den Fällen von `blf-engine` rot (Fortschreibung nach dem Review unten).

**Fortschreibung des Implementers (2026-12-11, vor dem Code).**

Ist-Stand gegen den Plan: Den skalaren Vertrag verwenden allein `CalculatedValuePreviewContract` und `MemoryPreview` in
`blf-testing`; `CalculatedObjectValuePreview` verwenden `RuleGraphCalculationPreview`, `ModelRightsChangeGuard`,
`MutationModelComparison` und `MutationModelComparisonTest`. Die Referenzanwendung übergibt
`RuleGraphCalculationPreview` an `ModelRightsChangeGuard` und bleibt unverändert. Die Datei-Tabelle gilt so; in
`blf-testing` steht `PreviewContract` in `CalculatedValuePreviewContract.kt`. `ContractGateTest`,
`PolicyMemoryContracts`, `ModuleScopeViolationTest` und `docs/user/eigenen-adapter-schreiben.md` nennen nur den
Vertragsnamen `CalculatedValuePreview` und die Fallkennung und bleiben unverändert.

Verhalten: In `blf-engine` und `blf-policy` ändern sich allein Namen und Typen; die Engine berechnet schon
`ObjectValue`, und `blf-policy` liest schon diese Form. Es entfällt allein die Projektion `legacy()` in `blf-api`, die
außer dem Fallkatalog niemand aufruft. Das Testdouble `MemoryPreview` gewinnt das Attribut `scores`; das ist Aufbau des
Falls, kein Verhalten des Produkts.

Form des Falls, gegen SPEC-388 Nr. 1 d) und SPEC-304 Nr. 1 gerechnet:

- `PreviewContract.SCORES = "scores"`, berechnet als `ObjectValue.IntegerList([score])` desselben Objekts; der
  gespeicherte Stand eines Objekts trägt `scores` passend zu `score`.
- `CVP-CT-01` fragt unter A mit der Auswahl `{score, scores}`, Kandidat wie bisher `pending/score`. Unter A ist
  `pending` nicht ausstehend, also zwei Einträge für `changed`: `score` 7 → 11 und `scores` `[7]` → `[11]`, je in beiden
  Sichten gleich (die Beziehung unter A ruht nicht), `pending = false`.
- `ISO-01` bleibt bei der Auswahl `{score}`; seine Erwartungen und Aufwände ändern sich nicht.
- `MemoryPreview` liefert je gewählter Definition des Typs einen Eintrag, `scores` nur, wenn die Auswahl es nennt.
  `PREVIEW_WRITES_*` schreibt den Wert unter die Attributkennung seines Eintrags.
- `PREVIEW_LIST_AS_MISSING`: `preview` liefert `MissingInput`, sobald ein Eintrag eine Liste trägt. Marker „vor
  bestätigtem Commit liefert MissingInput“, rot allein `CVP-CT-01`.
- `PREVIEW_LIST_AS_SCALAR`: `preview` ersetzt jede Liste durch `TypedValue.Integer` ihres ersten Elements. Marker
  „attributeId=scores), all=PreviewValues(before=Integer(value=7)“, rot allein `CVP-CT-01`.

Kriterien von [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) h): Der Slice ändert kein
Verhalten der Prüfung auf eigene Vorteile; ihre Boundary- und Negative-Kriterien tragen weiter die Fälle und Tests von
`blf-policy`, die dieser Slice nur in Typnamen berührt. Kein neues ungehaltenes Verbot.

Mutationen (Wegwerfkopie): die beiden neuen Defekte; Erwartung von `scores` als `TypedValue`; `MemoryPreview` liefert
`scores` immer (erwartet rot `ISO-01`) und nie (erwartet rot `CVP-CT-01`); `CVP-CT-01` ohne `scores` in Auswahl und
Erwartung (erwartet: beide Defekte grün, also `PolicyViolationTest` rot); Vertauschen von `MissingInput` und
`LimitExceeded` in `ModelRightsChangeGuard.values`; ein falscher Wert in `RuleGraphCalculationPreview` (erwartet grün,
akzeptierte Lücke oben).

Gelesen wurden: SPEC-001, SPEC-304 Nr. 1, SPEC-386 Nr. 4 f), `ARC-085` und die Vertragstabelle der Sicht.

**Ergebnis der Mutationen** (Wegwerfkopie auf dem Code-Commit, je `make test`):

| Mutation | Ergebnis | Begründung |
|---|---|---|
| Erwartung von `scores` als `TypedValue` | rot `CVP-CT-01` | `sameEntries` meldet die Abweichung |
| `MemoryPreview` liefert `scores` immer | rot `ISO-01` | zusätzlicher Eintrag ohne Auswahl |
| `MemoryPreview` liefert `scores` nie | rot `CVP-CT-01` | Eintrag fehlt |
| `scores` als Einzelwert berechnet | rot `CVP-CT-01` | Form der Liste |
| Schlüssel der Einträge allein die Objektkennung | rot `CVP-CT-01` | `scores` fällt weg |
| Bedingung „ausstehend“ der Kandidaten umgekehrt | rot `ISO-01` | |
| `CVP-CT-01` ohne `scores` | rot die Zeilen beider Listendefekte in `PolicyViolationTest` | Fall prüft die Form nicht mehr |
| Listendefekt prüft nur `all` bzw. nur `before` | grün | gleichwertig im Aufbau: beide Sichten und beide Seiten tragen die Liste |
| Einzelwertdefekt ersetzt nur in `all` | grün | `all` allein färbt `CVP-CT-01` schon rot |
| `ModelRightsChangeGuard.values`: Fehlerkennungen vertauscht, Aufwand nicht verbucht, Vorschau übersprungen | grün | kein Fall in `make test` führt den Guard über die Vorschau (§6) |
| `MutationModelComparison`: Sichten vertauscht | grün | ebenso (§6) |
| `RuleGraphCalculationPreview`: Werte und Ausgänge vertauscht | grün | vor den Fällen der Engine, siehe unten |

**Fortschreibung nach dem Code-Review (2026-12-11, vor dem Code).**

- Historie (F-1): Der Commit `6faa142ac` trägt neben dem Plan die Löschung von `CalculatedObjectValuePreview.kt`;
  der Stand übersetzt für sich nicht, erst `781783d09` stellt Engine und Guard um. Der Verlauf bleibt; die Closure
  nimmt das auf.
- Fälle der Engine (F-4): neue Datei `RuleGraphCalculationPreviewTest.kt` unter `blf-engine/src/test/`, gegen
  `RuleGraphCalculationPreview.preview` mit Fakes der schmalen Ports (`PolicyDataSource` mit eigener Lesesicht,
  `RecalculationStore`, `StubCatalog` mit aktivem Stand), kein JDBC. Aufbau: Typ `team` mit berechnetem
  `points` (`LIST` von `INTEGER`) = `score` über die Relation `member` (0..n) zu `person`; zwei Personen mit
  `score` 3 und 5, die Änderung setzt die erste auf 7.
  - Liste in ihrer Form: ein Eintrag `team/points` mit `IntegerList([3, 5])` → `IntegerList([5, 7])` in beiden
    Sichten, `pending = false`; die Reihenfolge vorher/nachher ist damit zugleich belegt.
  - Fehlende Referenz: Die Änderung legt zusätzlich eine Beziehung zu einer unbekannten Person an → `MissingInput`;
    ebenso ein Kandidat mit unbekanntem Objekt.
  - Grenze: `remainingEffort` gleich dem gemeldeten Aufwand liefert die Werte mit genau diesem Aufwand, eins
    darunter `LimitExceeded`.
  - Rot werden müssen: Mutation M1 des Reviewers (ein Wert, der kein `TypedValue` ist, wird `MissingInput`), m15
    (vorher und nachher vertauscht), m16 (Ausgänge vertauscht).
- Abdeckung: Hebt der Zuwachs von `blf-engine` nach der Regel die Untergrenze, folgen `untergrenzen.txt` und
  SPEC-539 gleich, mit einer Zeile der Historie ohne ADR- oder Slice-Verweis.
- KDoc von `MissingInput` (F-2): Die Form eines Werts löst nie `MissingInput` aus.
- SPEC-388 Nr. 1 d) (F-3): Gegenstand des Satzes ist die Vorschau berechneter Objektwerte, abgegrenzt von
  `UndeterminedValuePort.preview` (SPEC-403 Nr. 1); Zeile in der Historie.
- `toString` der Listen (F-7): unterbleibt, siehe §6.

**Ergebnis nach dem Review** (Wegwerfkopie, je `make test`):

| Mutation | Ergebnis | Fall |
|---|---|---|
| M1 des Reviewers: ein Wert, der kein `TypedValue` ist, wird `MissingInput` | rot | Listenwert in seiner Form; Aufwand an der Grenze |
| m15: vorher und nachher vertauscht | rot | Listenwert in seiner Form |
| m16: `LimitExceeded` und `MissingInput` vertauscht | rot | fehlende Referenz; Aufwand an der Grenze |
| Grenze inklusiv (`consumed > max` statt `>=`) | rot | Aufwand an der Grenze |

Abdeckung `blf-engine`: Zeilen 64,2 % vor, 71,2 % nach den Fällen; die Untergrenze steigt nach der Regel von 60 auf 70.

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
  **Ausgang: entfallen.** `CVP-CT-01` fragt den Listenwert `scores` als `ObjectValue.IntegerList` ab; die Defekte
  `PREVIEW_LIST_AS_MISSING` und `PREVIEW_LIST_AS_SCALAR` sind in `PolicyViolationTest` rot, und die Mutationen der
  Tabellen in §3 zur Form der Liste sind rot.
- Kein Fall in `make test` führt `ModelRightsChangeGuard` über die Vorschau: Vertauschte Fehlerkennungen von
  `MissingInput` und `LimitExceeded`, ein nicht verbuchter Aufwand, eine übersprungene Vorschau und vertauschte
  Ruhenssichten in `MutationModelComparison` bleiben grün. Die Stellen bestanden vor diesem Slice; er ändert dort nur
  Typnamen. Ohne Fall sind: die Abbildung `MissingInput` → `POLICY_UNAVAILABLE` und `LimitExceeded` →
  `POLICY_LIMIT_EXCEEDED`, die Buchung des Vorschauaufwands im Budget der Prüfung und die Wahl von `all` gegen
  `withoutDormant` in `MutationModelComparison`. `slice-331` sagt davon nur einen Teil zu. Träger: Die Closure
  erweitert die DoD von `slice-331` um diese vier Punkte (Review F-5).
  **Ausgang: weiter offen, Träger
  [slice-331](../done/wave-011-testabdeckung/slice-331-rechtewaechter-und-aenderungsvergleich-der-policy-belegen.md).**
  Dessen DoD nennt
  die vier Punkte im Liefer-Punkt „Vorschau im Wächter“.
- `ObjectValue.IntegerList`, `TextList` und `DecimalList` haben kein `toString`; eine rote Meldung nennt die Liste als
  `IntegerList@<hash>`. Ein `toString` änderte den Textstand der Ports (`make port-signaturen-check`) und die Ausgabe
  jedes Listenwerts in Diagnosen, über den Gegenstand dieses Slice hinaus; er unterbleibt hier (Review F-7).
  **Ausgang: weiter offen, im Register** als `BEO-ALL/fehlermeldung-ohne-werte`
  ([Beleg](../observations/BEO-ALL/fehlermeldung-ohne-werte/evidence/slice-326.md)). Die Begründung aus F-7 gilt
  fort: Der Marker von `PREVIEW_LIST_AS_SCALAR` greift auch ohne `toString`.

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

- **Was hat funktioniert:** Ein Vertrag statt zweier: `CalculatedValuePreview` mit `PreviewValues` aus `ObjectValue?` in
  Spezifikation (`SPEC-388` Nr. 1 d), `CVP-CT-01`), Sicht, `blf-api`, `blf-engine`, `blf-policy` und Fallkatalog;
  `CalculatedObjectValuePreview` und die skalare Projektion sind entfernt. `CVP-CT-01` prüft einen Listenwert, zwei neue
  Defekte in `PolicyViolationTest` sind rot. `RuleGraphCalculationPreviewTest` belegt die Engine mit drei Fällen; die
  Untergrenze von `blf-engine` ist nach `SPEC-539` von 60 auf 70 angehoben (2278 von 3178 Zeilen, 71,68 % auf dem
  Closure-Stand).
- **Was ging anders als geplant:** Zweimal übersetzte ein Stand des Zweigs nicht. Der Commit des Plans `6faa142ac` trägt
  die Löschung von `CalculatedObjectValuePreview.kt`, erst `781783d09` stellt Engine und Guard um (F-1). Der Merge
  `47f3f0cc5` von `main` lief ohne Konflikt und ohne `make gates`; eine Testdatei aus `main` nannte den entfernten Typ
  (V-1, HIGH). `47f3f0cc5` ist verworfen und hat keinen geteilten Zweig erreicht; an seiner Stelle steht der Merge
  `011bd59c9` mit `main` `f99574bf3` und der Korrektur in `MutationModelComparisonTest.kt:76` (`PreviewResult.Values`).
  Fälle gegen die Engine nahm §1 erst nach dem Review herein, weil slice-326, slice-334 und `wave-011-testabdeckung` sie
  im Kreis ausschlossen (F-4).
- **Nicht übersetzbare Commits des Zweigs:** allein `6faa142ac` (F-1, angenommen: der Verlauf bleibt, der Stand geht so
  nach `main`).
- **Doku-Update:** `blf-api` ist nach `SPEC-440` Nr. 6 keine öffentliche API; den Aufbau des Testkits
  (`PreviewWorld.activateStand` mit `scores`) nennt `docs/user/eigenen-adapter-schreiben.md` (F-6).
- **Review:** [Code](../../../reviews/2026-12-11-slice-326-code.md) ·
  [Nachschau](../../../reviews/2026-12-11-slice-326-nachschau.md).
- **Verifikation:** [Bericht](../../../reviews/2026-12-11-slice-326-verifikation.md), Verdikt auf `47f3f0cc5`: DoD nicht
  erfüllt allein wegen V-1. Die Auflagen A-1 bis A-5 erfüllt diese Notiz mit den Läufen darunter.
- **Gate-Belege mit Commit** (A-1): `make gates` grün auf `011bd59c9`, die Stempel des Laufs in `96c1f32bb`; ein zweiter
  `make gates` auf `83d415e19` grün ohne Diff unter `stempel/`. Der Lauf auf dem Closure-Stand steht im Commit der
  Stempel bzw. in der Übergabe dieser Closure.
- **Durchstiche** (A-2, [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a),
  `AGENTS.md` §6): belegt auf `47f3f0cc5` durch die Verifikation, `make durchstich` 432 Fälle in 802 s,
  `make durchstich-keycloak` 13 Fälle in 72 s, `make durchstich-ganzer-weg` 1 Fall in 54 s, je Exit 0 ohne
  Fehlschlag. `git diff --name-only 47f3f0cc5` bis zum Closure-Stand ändert außer Markdown unter `docs/`, `harness/`,
  `.claude/` und
  `stempel/` allein: `MutationModelComparisonTest.kt` unter `blf/core/blf-policy/src/test/` (die Durchstiche übersetzen
  ohne die Testquellen von `blf-policy`), `tools/repo/environment-inventory.txt` (liest `make environment-check-repo`),
  `tools/repo/solid-check.sh`, `tools/repo/solid-fixtures.sh` und `tools/repo/solid/pruefer/detekt/build.gradle.kts`
  (eigener Build von `make solid-check`). Die Markdown-Dateien sind
  [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) mit ADR-Index, Roadmap, `wave-011-testabdeckung`,
  slice-371 mit Register und Reviews, die Verifikation dieses Slice, `harness/README.md`,
  `harness/sensors/solid-check.md` und `.claude/agents/verifier.md`, `.claude/commands/implement-slice.md`, dazu diese
  Closure. Keine davon lesen die Durchstiche; sie laufen nicht neu.
- **Finding-Klassen mit Ausgang:**
  - Code-Review: Code-Änderung in Plan-Commit (F-1, angenommen) · KDoc verkürzt die Spec-Aussage ins Ungenaue (F-2,
    behoben) · Ausschließlichkeit ohne Gegenstand (F-3, behoben) · Ausschluss im Kreis zwischen Slices (F-4, behoben) ·
    Lücke ohne vollständigen Träger (F-5, Träger slice-331) · Pflicht des Testkit-Aufbaus ohne Anwender-Doku (F-6,
    behoben) · Fehlermeldung ohne Werte (F-7, angenommen, §6).
  - Nachschau: Ausgangszahl eines offenen Slice überholt (N-1, in slice-334 §1 nachgezogen).
  - Verifikation: Stand des Zweigs übersetzt nicht (V-1, behoben mit `011bd59c9`) · Negativseite einer Allein-Aussage
    ohne Fall (V-2, Träger slice-334) · Orakel aus dem Lauf (V-3, Träger slice-334) · H-1 ohne Klasse, kein eigener
    Code-Pfad je Listenart · Port weicht von der Wertform der Spezifikation ab (H-2, Folge-Slice slice-379) · H-3 Träger
    slice-331 (Untergrenze `blf-policy`) · Ausgangszahl eines offenen Slice überholt (H-4, wie N-1).
- **Träger in offenen Slices** (A-3, A-4):
  [slice-331](../done/wave-011-testabdeckung/slice-331-rechtewaechter-und-aenderungsvergleich-der-policy-belegen.md)
  trägt im
  Liefer-Punkt „Vorschau im Wächter“ die vier Punkte aus §6 Risiko 2;
  [slice-334](../done/wave-011-testabdeckung/slice-334-objektbefehle-und-rechtepruefung-der-engine-belegen.md)
  trägt im Liefer-Punkt „Vorschau“
  V-2 und V-3 mit je einem Fall, den die Probe V1 bzw. V2 rot macht, und in §1 die Zahlen aus N-1 und H-4.
- **Steering-Loop-Eintrag (geschärfte Regel, verkörpert):** Ein Merge von `main` in den Zweig ist ein eigener Stand und
  hat vor der Übergabe an Review oder Verifikation einen grünen `make gates`, auch ohne Konflikt; ein Commit des Plans
  trägt keinen Code (F-1, V-1).
  — liegt in `.claude/commands/implement-slice.md` Schritt 18, „In diesem Repo“ · seit slice-326.
- **Steering-Loop-Eintrag (benannte Spec-Lücke):** `RecalculationBlock.baseline` ist `TypedValue?`, `SPEC-386` Nr. 9
  verlangt den letzten bestimmten `ObjectValue`; ein blockierter Listenwert erreicht die Vorschau nie (H-2). Träger
  [slice-379](../done/slice-379-ausgangswert-eines-neuberechnungsvermerks-in-seiner-form-fuehren.md).
- **Beobachtungs-Register** (A-5): neu `BEO-ALL/stand-des-zweigs-uebersetzt-nicht` (F-1, V-1;
  [Beleg](../observations/BEO-ALL/stand-des-zweigs-uebersetzt-nicht/evidence/slice-326.md); 1×, zwei Auftreten in einem
  Vorgang, die Regel ist vor der Schwelle verkörpert) · neu `BEO-ALL/fehlermeldung-ohne-werte` (F-7;
  [Beleg](../observations/BEO-ALL/fehlermeldung-ohne-werte/evidence/slice-326.md); 1×) ·
  `BEO-ALL/tragende-stelle-ohne-fall` (F-4, F-5, V-2, V-3;
  [Beleg](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-326.md); verkörpert) ·
  `BEO-ALL/erwartungsmenge-aus-dem-ist-abgeleitet` (V-3;
  [Beleg](../observations/BEO-ALL/erwartungsmenge-aus-dem-ist-abgeleitet/evidence/slice-326.md); verkörpert) ·
  `BEO-ALL/uebergebener-befund-ohne-traeger` (F-4, F-5, H-2;
  [Beleg](../observations/BEO-ALL/uebergebener-befund-ohne-traeger/evidence/slice-326.md); verkörpert) ·
  `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus` (H-2;
  [Beleg](../observations/BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus/evidence/slice-326.md); offen) ·
  `BEO-ALL/kommentar-beschreibt-nicht-den-code` (F-2;
  [Beleg](../observations/BEO-ALL/kommentar-beschreibt-nicht-den-code/evidence/slice-326.md); verkörpert) ·
  `BEO-ALL/doku-nennt-festlegung-der-spezifikation-nicht` (F-6;
  [Beleg](../observations/BEO-ALL/doku-nennt-festlegung-der-spezifikation-nicht/evidence/slice-326.md); verkörpert).
  Ohne Register-Eintrag: F-3 (Satz ohne Gegenstand, behoben, keine Klasse über den Befund hinaus), N-1 und H-4 (die
  Ausgangszahl eines offenen Slice ist dort als Ausgang deklariert, der Lauf misst neu), H-1 und H-3 (ohne Befund am
  Slice). Lese-Schritt: `umsetzung-laesst-zusage-des-port-vertrags-aus` steht über der Schwelle und offen; ihren Ausgang
  setzt die Closure von [wave-004-kern](../wave-004-kern.md). Kein weiterer Eintrag überschreitet mit diesem Slice die
  Schwelle, die übrigen darüber sind verkörpert.
- **Folge-Slice:**
  [slice-379](../done/slice-379-ausgangswert-eines-neuberechnungsvermerks-in-seiner-form-fuehren.md)
  in `wave-004-kern` §4.
- **Risiken aus §6:** eines entfallen, zwei weiter offen (Träger slice-331; Register `fehlermeldung-ohne-werte`), siehe
  §6.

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

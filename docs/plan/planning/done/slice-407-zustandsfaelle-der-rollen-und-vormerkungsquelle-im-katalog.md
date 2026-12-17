# Slice slice-407: Zustandsfälle der Rollen- und Vormerkungsquelle im Katalog

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität).

**Berührte Spec-Stellen:** `SPEC-304` Nr. 1 (Tabelle der Modulverträge) · `SPEC-388` Nr. 1 e) (1) und (2) als
Orakel, unverändert.

**Verantwortlich:** Claude (Zweig `slice-407`).

**Autor:** Claude (Architect, aus dem Lerneintrag der Closure von `slice-394`). **Datum:** 2026-12-12.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Katalog des Testkits hält die Zustandsfilter der Modulverträge `EffectiveRoleSource` und
`PlannedRelationSource`. Heute legen ihre Fälle nach `SPEC-304` Nr. 1 allein `ISO-01` an, nur mit geplanten Sätzen ohne
Ende; eine eigene Umsetzung ohne Zustandsfilter besteht den Katalog. Danach führt die Tabelle der Modulverträge je
Vertrag einen eigenen Fall nach dem Muster von `CVP-CT-01`, und eine Umsetzung, die beendete Zuweisungen, das Ende
des Intervalls oder nicht vorgemerkte Zugriffe übergeht, färbt ihn rot.

Entscheidung des Architects: Der Katalog wächst. Er ist nach `SPEC-299` der Nachweis, mit dem eine eigene Umsetzung
ihre Konformität zeigt; eine Zusage aus `SPEC-388` Nr. 1 e), die er nicht prüft, ist dort keine. Die beiden Fälle in
`AccessSourcesContractTest` von `open-iam-access` halten allein die ausgelieferte Umsetzung. Ort ist `SPEC-304` Nr. 1,
weil die Tabelle der Modulverträge mit `CVP-CT-01` schon einen Fall außerhalb der Isolation führt. Die Präzisierung
landet mit dem Code, weil sie die Fixture-Schnittstellen des Testkits ändert.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Zustandsfälle für `ResponsibilitySource` — ihre Zusage (Ruhen nach `SPEC-388` Nr. 1 e) (3)) prüft `ISO-01`
  schon mit Ruhemarken; der Lerneintrag nennt allein die beiden anderen Quellen.
- Keine Änderung an `SPEC-388` — die Zusage steht dort vollständig; es fehlt allein ihr Fall.
- Kein Umbau der ausgelieferten Quellen in `open-iam-access` — sie halten die Filter schon; der Slice bindet sie
  zusätzlich an die neuen Fälle.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] `SPEC-304` Nr. 1 führt in der Tabelle der Modulverträge je einen Zustandsfall für `EffectiveRoleSource` und
      `PlannedRelationSource` mit Aufbau, Orakel nach `SPEC-388` Nr. 1 e) (1) bzw. (2) und Gegenprobe.
- [x] Die Fälle laufen im Katalog von `blf-testing` gegen das gebundene Double und gegen die Quellen von
      `open-iam-access` in `make test` und `make contract-test`; je Gegenprobe ein eingespielter Defekt mit Sollmenge,
      der den Fall rot färbt.
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` | update | `SPEC-304` Nr. 1: zwei Zeilen der Tabelle der Modulverträge, Satz zu den eigenen Fällen neben `CVP-CT-01` |
| `EffectiveRoleSourceContract.kt`, `PlannedRelationSourceContract.kt` (Hauptquellen von `blf-testing`) | update | Fixture-Schnittstellen `RoleAssignments` und `PlannedAccess` stellen beendete Zuweisungen und Vormerkungen mit Zustand und Ende her; je ein Fall neben `ISO-01` |
| `MemoryAccessSources.kt`, `PolicyDefect` (Test-Fixtures), Verletzungsfälle | update | Das Double hält die Zustände; je Gegenprobe ein Defekt mit Sollmenge |
| `AccessSourcesContractTest` in `open-iam-access` | update | Fixture hält die neuen Schnittstellen; die beiden Filterfälle gehen in den Katalog über oder bleiben mit Begründung |
| `tools/repo/ports/module.tsv` | update | Pflichtfälle der Vertragsverzeichnisse: `ERS-CT-01` und `PRS-CT-01`; `make contract-test` weist sonst einen unbekannten Pflichtfall ab |
| `PolicyViolationTest` (Test von `blf-testing`) | update | Zeilen der Sollmengen je eingespieltem Defekt; „jeder Fall ist durch eine Verletzung gedeckt“ verlangt sie |
| `docs/user/eigenen-adapter-schreiben.md` | update | Tabelle der Modulverträge nennt die neuen Fälle und die neuen Fixture-Funktionen |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |
| `stempel/` | update | Stempel der Test-Tasks |

### Messung am Start (Schritt 12)

Gemessen am Kopf `c45e779a2` des Zweigs. `ISO-01` legt in `EffectiveRoleSourceContract` allein nicht beendete
Zuweisungen an (`RoleAssignments.assign`: „nicht beendete Zuweisung“); `PlannedRelationSourceContract` legt allein
`reserve` an. Der Katalog führt je Vertrag genau einen Fall (`ISO-01`). Die Fixture des Katalogs implementieren
`MemoryRoleAssignments` und `MemoryPlannedAccess` (Test-Fixtures von `blf-testing`) und `AccessContractFixture`
(Test von `open-iam-access`); die Umsetzungen von `RoleAssignments`/`PlannedAccess` in `iam/` und `referenzanwendung/`
sind andere Schnittstellen gleichen Namens (`RoleAssignmentPort`), keine Umsetzung. Das Testkit steht nicht im
Signaturstand der Ports (`tools/repo/ports/signaturstand.txt` nennt `blf/testing` nicht). Die beiden Filterfälle in
`AccessSourcesContractTest` („Rollenquelle übergeht beendete Zuweisungen“, „Vormerkungsquelle liefert allein geplante
Vormerkungen vor ihrem Ende“) halten die ausgelieferte Umsetzung.

### Entscheidung zu §6 (Fixture-Schnittstellen)

Die neuen Funktionen `RoleAssignments.assignEnded`, `PlannedAccess.reserveExisting` und `PlannedAccess.reserveEnded`
bekommen eine Voreinstellung, die mit `UnsupportedOperationException` abbricht, und sind kein neuer Typ neben dem
alten: Eine eigene Fixture übersetzt weiter, `ISO-01` besteht unverändert, und der neue Fall nennt als `FAIL` mit dem
Namen der Ausnahme, welche Funktion fehlt. Ohne Voreinstellung bräche jede eigene Umsetzung beim Übersetzen.

### Fälle und Orakel

- `ERS-CT-01` (`EffectiveRoleSource`): A führt die Zuweisung `live` (Rolle L, `start` bis `end`) und zwei beendete
  (`ended-open` Rolle E ab `start` ohne Ende, `ended-bounded` Rolle L von `start` bis `end`); B führt `ended-open`
  (gleiche Kennung wie in A) unbeendet. Orakel nach `SPEC-388` Nr. 1 e) (1): `effective` unter A bei `start` und bei
  `end` minus 1 s nur `live`; `unended` unter A nur `live`; unter B `effective` bei `start` und `unended` nur
  `ended-open` mit den Berechtigungen von B.
- `PRS-CT-01` (`PlannedRelationSource`): A führt den Zugriff `r1` vorgemerkt, `r2` bestehend, `r3` beendet; B führt
  `r1` bestehend, `r2` und `r3` vorgemerkt. Orakel nach `SPEC-388` Nr. 1 e) (2): `planned` unter A nur `r1`, unter B
  `r2` und `r3`.
- Eingespielte Defekte (je ein Fall, Sollmenge allein der neue Fall): `EFFECTIVE_INCLUDES_ENDED`,
  `UNENDED_INCLUDES_ENDED`, `ENDED_STATE_FROM_OTHER_TENANT` (Zustand je Kennung über Mandanten),
  `PLANNED_INCLUDES_EXISTING`, `PLANNED_INCLUDES_ENDED`, `PLANNED_STATE_FROM_OTHER_TENANT`.

### Stand der Zeile `spec/specification.md`

Gebaut: `SPEC-304` Nr. 1 führt `ERS-CT-01` und `PRS-CT-01` mit Aufbau, Orakel und Gegenprobe neben `CVP-CT-01`,
den Satz zu den eigenen Fällen und eine Zeile Historie.

### Abweichungen (benannt, nicht entschieden)

- **Ende der Vormerkung (`validTo` ≤ jetzt) in `planned`:** `AccessSourcesContractTest` „Vormerkungsquelle liefert
  allein geplante Vormerkungen vor ihrem Ende“ hält fest, dass eine `SCHEDULED`-Vormerkung mit `validTo` ≤ `now` fehlt.
  `SPEC-388` Nr. 1 e) (2) nennt kein Ende; `SPEC-424` Nr. 4 sagt, „Berichte, Katalog und Prüfungen“ behandelten
  einen Datensatz mit `validTo` ≤ `now` als beendet, ohne `planned` zu nennen. Die Operation `planned` hat kein `at`,
  der Katalog keine Uhr der Umsetzung; der Katalogfall `PRS-CT-01` prüft darum allein den Zustand (`SCHEDULED`,
  `ACTIVE`, `ENDED`). Der Fall bleibt in `AccessSourcesContractTest`, ohne Tag. Träger der Entscheidung (Spec
  nennt es oder der Fall bleibt Ist): Nr. 9 in
  [slice-446](../open/slice-446-abweichungen-zwischen-faellen-und-festlegungen-von-blf-testing-entscheiden.md).
- **Grenze `at` = `validTo` in `effective`:** hält `ISO-01` („effective unter A am Ende“) mit der Gegenprobe
  `EFFECTIVE_END_INCLUSIVE`; kein neuer Fall.
- Der Fall „Rollenquelle übergeht beendete Zuweisungen“ bleibt neben `ERS-CT-01`: er liest die Antwort der Tabelle
  `iam_role_assignment` mit `ENDED` direkt; `make umzugsbilanz` verlangt, dass kein Fall wegfällt.

### Mutationen (elf Proben, alle rot)

Proben im Wegwerf-Arbeitsbaum des committeten Stands; die Doppel-Defekte laufen über `PolicyViolationTest` mit der
exakten Menge fehlschlagender Fälle, die Mutationen der Quellen über `:open-iam-access:test`.

| Nr. | Änderung | Rot |
|---|---|---|
| 1 | Defekt `EFFECTIVE_INCLUDES_ENDED` im Double | allein `ERS-CT-01` |
| 2 | Defekt `UNENDED_INCLUDES_ENDED` im Double | allein `ERS-CT-01` |
| 3 | Defekt `ENDED_STATE_FROM_OTHER_TENANT` im Double | allein `ERS-CT-01` |
| 4 | Defekt `PLANNED_INCLUDES_EXISTING` im Double | allein `PRS-CT-01` |
| 5 | Defekt `PLANNED_INCLUDES_ENDED` im Double | allein `PRS-CT-01` |
| 6 | Defekt `PLANNED_STATE_FROM_OTHER_TENANT` im Double | allein `PRS-CT-01` |
| 7 | `RecordEffectiveRoles.effective` ohne Filter auf `ENDED` | drei Tests, darunter der Zustandsfall |
| 8 | `RecordEffectiveRoles.unended` ohne Filter auf `ENDED` | dieselben drei Tests |
| 9 | `RecordPlannedAccess`: `== SCHEDULED` zu `!= ENDED` | drei Tests, darunter der Zustandsfall |
| 10 | `RecordPlannedAccess`: `== SCHEDULED` zu `!= ACTIVE` | dieselben drei Tests |
| 11 | `RecordPlannedAccess` mit festem Mandanten `contract-b` | vier Tests, darunter der Zustandsfall |

- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Kein Slice, der `blf-testing` oder `open-iam-access` ändert, liegt in
`in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `open` (blockiert): Die Erweiterung der Fixture-Schnittstellen bricht den ABI-Vergleich des
  Testkits so, dass eine Entscheidung über die Kompatibilität nötig ist; dann trägt sie der Architect.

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

- `RoleAssignments` und `PlannedAccess` sind öffentliche Schnittstellen des Testkits; eine neue Funktion ohne
  Voreinstellung bricht jede eigene Umsetzung der Fixture. Der Plan in §3 nennt vor dem Code, ob sie eine
  Voreinstellung bekommt oder als neue Schnittstelle neben die alte tritt.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

- **Stand der Closure:** Kopf des Implementers `766c763b2`, Review `7f32d3a15`, Verifikation `d7cc26080`
  (Text-Nacharbeit bis `ecba57050`); `main` liegt im Zweig
  (Merge `96a5d2ff9`, `main` brachte allein den Anspruch auf slice-433). Die
  Closure ändert weder Testquelle noch Spezifikation.
- **Gegenstand und Ergebnis:** `SPEC-304` Nr. 1 führt `ERS-CT-01` (`EffectiveRoleSource`) und `PRS-CT-01`
  (`PlannedRelationSource`) mit Aufbau, Orakel nach `SPEC-388` Nr. 1 e) (1) bzw. (2) und Gegenprobe neben `CVP-CT-01`;
  `tools/repo/ports/module.tsv` führt beide als Pflichtfälle. Der Katalog von `blf-testing` führt sie neben `ISO-01`,
  `RoleAssignments` und `PlannedAccess` tragen drei Funktionen mit Voreinstellung (`UnsupportedOperationException`),
  die Doubles halten Zustände, sechs neue Defekte stehen in `PolicyDefect` und `PolicyViolationTest` mit Sollmenge
  allein des neuen Falls. Zwei Fälle in `AccessSourcesContractTest` binden die ausgelieferten Quellen an den Katalog.
  `docs/user/eigenen-adapter-schreiben.md` nennt Fälle und Funktionen.
- **Spec-Änderung gehörte zum Gegenstand:** `SPEC-304` Nr. 1 und `module.tsv` stehen in §3 und im Ziel (die
  Präzisierung „landet mit dem Code“). Der Auftrag an den Implementer hatte sie fälschlich ausgeschlossen; der Plan
  trug sie schon.
- **Zahlen:** Fälle 2309 gegen 2311 (`make umzugsbilanz`, keine Befunde, kein Fall fällt weg); `make spec-abdeckung`:
  1245 Fälle mit Kennung, 0 Befunde; die Matrix nach dem Merge von `main` neu erzeugt, unverändert gegenüber der
  committeten (`SPEC-304` 2→4, `SPEC-388` 27→29).
- **Mutationsproben** (Wegwerfkopie): elf Proben des Plans (§3), alle rot; die Verifikation fuhr den Grundlauf, eine
  Probe am Double (Nr. 5) und die Mutationen der Quellen (Nr. 7 bis 10) nach und fand dieselben Farben. Eine fremde
  Fixture ohne die drei Funktionen übersetzt; die neuen Fälle melden `FAIL` mit dem Namen der fehlenden Funktion,
  `ISO-01` besteht.
- **Review:** [Review](../../../reviews/2026-12-14-slice-407-review.md): 0 HIGH, 1 MEDIUM, 3 INFO. F-1 (MEDIUM, der
  benannte Träger slice-446 führte die Abweichung nicht): geschlossen durch Nr. 9 in
  [slice-446](../open/slice-446-abweichungen-zwischen-faellen-und-festlegungen-von-blf-testing-entscheiden.md). F-2
  (INFO, Mutationstabelle fehlte): in §3 ergänzt. F-3 (INFO, Name nennt weniger als der Fall prüft): plankonform, kein
  Eingriff. F-4 (INFO, ABI des Testkits): die Voreinstellung ließ `make gates` grün (unten).
- **Verifikation:** [Verifikation](../../../reviews/2026-12-14-slice-407-verifikation.md), Verdikt erfüllt, keine
  Auflagen; der Hinweis, die Matrix nach einem Merge von `main` neu zu erzeugen, ist erledigt, sie blieb gleich.
- **Abweichung zwischen Fall und Festlegung** (an den Träger, kein neuer Slice): Ende der Vormerkung (`validTo` ≤ jetzt)
  in `planned`; `SPEC-388` Nr. 1 e) (2) nennt kein Ende, der Fall in `AccessSourcesContractTest` bleibt ohne Tag.
  Träger: Nr. 9 in
  [slice-446](../open/slice-446-abweichungen-zwischen-faellen-und-festlegungen-von-blf-testing-entscheiden.md)
  (Architect, offen).
- **Risiken aus §6, Ausgang:** (1) Neue Funktion ohne Voreinstellung bricht eigene Fixtures: entfallen, die drei
  Funktionen tragen eine Voreinstellung (§3 „Entscheidung zu §6“); die Probe der Verifikation belegt, dass eine fremde
  Fixture übersetzt. Der Rückführungs-Trigger aus §4 (ABI-Vergleich bricht) trat nicht ein.
- **Was hat funktioniert:** Die Mutationstabelle mit Sollmenge je Defekt, die Voreinstellung statt eines neuen Typs
  und die Probe mit fremder Fixture in der Verifikation.
- **Was ging anders als geplant:** (a) Der Auftrag schloss Spezifikation und `module.tsv` aus, der Plan führte beide;
  der Lauf folgte dem Plan. (b) Der Plan nannte slice-446 als Träger der Abweichung, ohne dass dort eine Nummer sie
  führte; erst das Review fand es (F-1), der Plan prüfte den benannten Träger nicht gegen dessen Inhalt. (c) Die
  Mutationstabelle stand erst nach dem Review im Plan (F-2).
- **Doku-Update:** `docs/user/eigenen-adapter-schreiben.md` (Tabelle der Modulverträge, Fixture-Funktionen); Validator:
  n/a (interne Erweiterung des Testkatalogs).
- **Folge-Slices dieser Closure:** keiner. Die Abweichung geht als Nr. 9 an slice-446.
- **Steering-Loop-Eintrag (Lerneintrag):** Keine neue Regel. Benannte Lücke: Ein Plan, der eine Abweichung an einen
  „Träger der Entscheidung“ gibt, prüft nicht, ob der Träger sie führt; hier fand es erst das Review (F-1). Träger der
  Beobachtung: `BEO-ALL/uebergebener-befund-ohne-traeger` (Evidence `slice-407.md`); die Regel dazu steht in
  `.claude/commands/implement-slice.md` Schritt 24 („seit wave-001-geruest-und-gates“) und trifft den übergebenen
  Befund, nicht den Plan. Ein weiterer Satz wäre dieselbe Forderung erneut; die Wellen-Closure liest den Eintrag.
- **Beobachtungs-Register:** Evidence `slice-407.md` in `BEO-ALL/uebergebener-befund-ohne-traeger`. Keine neue
  Beobachtung.
- **Belege:** `make gates` Exit 0 am Stand nach dem Merge von `main` (`96a5d2ff9`, kein Stempel geändert), danach
  `make spec-abdeckung` Exit 0 (0 Befunde, Matrix unverändert), `make umzugsbilanz` Exit 0 (2309 gegen 2311). Kein
  Auslöser nach `SPEC-542` Anm. 10 Nr. 7 (kein Pfad unter `referenzanwendung/`, kein Rahmen, kein Skript der
  E2E-Targets), also kein E2E; `make stempel-check` im Gate-Lauf gültig.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`).

**Vorgelagert — offene Beobachtungen sichten:** gesichtet im Register `BEO-ALL` am 2026-12-12.

- `BEO-ALL/fake-eines-ports-ohne-vertragslauf` (offen): Die neuen Fälle laufen gegen das gebundene Double und die
  ausgelieferten Quellen; ein eigener Fake entsteht nicht.

Alle berührten Sub-Areas GF.

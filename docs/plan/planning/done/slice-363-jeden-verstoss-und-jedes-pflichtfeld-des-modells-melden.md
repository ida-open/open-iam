# Slice slice-363: Jeden Verstoß und jedes Pflichtfeld des Modells melden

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

**Berührte Spec-Stellen:** `SPEC-387` Nr. 9 b), darin neu (4), und Nr. 10 c) · `SPEC-384` Nr. 1 und Nr. 4 (Struktur).

**Verantwortlich:** Claude (Zweig `slice-363`).

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Bericht von `PolicyModelCompiler.checkCandidate` nennt je Verstoß Code, Regel und Feldpfad, wie
`SPEC-387` Nr. 9 b) es sagt, nicht nur den ersten; und die Leser in `blf-policy` lesen jedes Feld, das `SPEC-384` Nr. 1
und Nr. 4 ohne `?` führen, als Pflicht: `testCases`; `identities`, `principals`, `objects`, `relations`, `roles` und
`records` der Ausgangslage; `undetermined` eines Objekts; `systemRoles` eines Principals; `owners` einer Rolle.

Abweichungen aus [slice-343](../done/wave-011-testabdeckung/slice-343-lesen-von-modellpaket-und-prueffaellen-belegen.md)
§6 (Code-Review
F-4, Verifikation A-2): Der Code weicht von der Spezifikation ab, der Slice gleicht den Code an. Kein
Architect-Durchgang; die Spezifikation bleibt.

**Bündelung:** Beide Punkte ändern die Fehlerbehandlung derselben Leser (`ModelPackageReader`, `ModelCaseReader`) und
den Bericht in `TenantModelPolicy`, und beide ändern dieselbe Erwartung der Fälle: Der Helfer `rejected` in
`ModelFixture` verlangt genau einen Verstoß (`contentErrors.singleOrNull()`). Getrennte Slices zögen dieselbe Anpassung
des Helfers zweimal nach.

**Hinweis aus der Verifikation von slice-343 (H-2):** Meldet der Bericht jeden Verstoß, können Fälle mit
Folgeverstößen rot werden, etwa ein Pfad mit unbekannter Relation, der dann auch nicht bei `identity` endet. Der Plan
legt vor dem Code fest, wie `rejected` die Menge der Verstöße prüft, und nennt jeden Fall, dessen Erwartung sich
dadurch ändert.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Form des Feldpfads und keine `ruleId` außerhalb einer Regel — die Lücke trägt
  [slice-360](../done/slice-360-bericht-der-modellpruefung-festlegen.md); dieser Slice meldet jeden Verstoß in
  der Form, die
  dort steht.
- Keine weiteren Felder — die Liste in §1 ist der Stand der Nachschau von slice-343 (Frage 2: kein Feld ohne `?` ohne
  Fehlt-Fall und ohne Eintrag in §6).
- Keine Annahme von Datensätzen — ein Pflichtfeld `records` heißt hier: es fehlt nicht; was darin stehen darf, trägt
  [slice-365](../in-progress/slice-365-aktionen-und-datensaetze-im-modell-annehmen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Je Verstoß: `checkCandidate` meldet jeden Verstoß nach `SPEC-387` Nr. 9 b); ein Fall zu
      [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) mit zwei Verstößen in einem Paket nennt
      beide, und die Mutation „nur der erste“ wird rot; `rejected` prüft die Menge, wie §3 sie vor dem Code festlegt.
- [x] Pflichtfelder: Jedes Feld aus §1 fehlt einzeln in den Pflichtfeld-Fällen aus slice-343 und wird abgewiesen; die
      Mutation „optional mit gültigem Ersatzwert“ wird je Feld rot, in einem eigenen Arbeitsbaum (`AGENTS.md` §6).
- [x] `make gates` grün; ändert sich ein Auslöser, fährt die Closure die bestehenden E2E-Targets nach
      [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (`SPEC-387` Nr. 9 b) (4), Historie) | update | Präzisierung „je Verstoß“ (unten) |
| `blf/core/blf-policy/src/main/` (`ModelPackageReader`, `ModelCaseReader`, `ModelRelations`, `TenantModelPolicy`, neu `ModelViolations`) | update | Bericht je Verstoß, Pflichtfelder |
| `blf/domain/blf-model/src/main/` (`RulePackage.kt`: Ausdruck der Policy) | update | Form eines Ausdrucks je Verstoß; Regelpakete unverändert |
| `blf/core/blf-policy/src/test/` (`ModelFixture`, `ModelPackageReadTest`, `ModelCaseReadTest`, neu `ModelViolationReportTest`) | update | Fälle; Helfer `rejected` |
| `blf/testing/blf-testing/src/test/` (`ModellKatalogTest`) | update | Prüffälle mit jedem Pflichtfeld |
| `referenzanwendung/src/main/` (`BlfModelMeasurement`), `referenzanwendung/src/durchstich/` (Modelle der E2E) | update | Prüffälle mit jedem Pflichtfeld; Auslöser der E2E nach `SPEC-542` Anm. 10 Nr. 7 |
| `docs/user/autorisierung-einrichten.md` | update | Bericht je Verstoß, Pflichtfelder der Ausgangslage |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

- Vor dem Code: im Repo nach Modellen suchen, die eines der Felder aus §1 weglassen (Durchstiche, Referenzanwendung,
  Beispiele); jedes bekommt das Feld, sonst wird es nicht mehr aktivierbar. Ergebnis der Suche (`testCases`, `state`,
  `undetermined`, `systemRoles`, `owners` in Kotlin- und JSON-Dateien): Ausgangslagen nur mit `objects` und Objekte
  ohne `undetermined` in `BlfModelMeasurement`, `ModelWritePermissionFixture`, `ProzessRechteFixture`,
  `MutationRightsModel`, `TenantModelPostgresTest`, `TenantPolicyRuleDurchstichTest` und `ModellKatalogTest`;
  `TenantPolicyGraphModel` führt jede Liste, aber `principals` ohne `systemRoles`. Die Seeds in `blf-testing`
  (`PolicyQueryModelCases`, `PolicyModelCompilerContract`) laufen gegen das Double, nicht gegen den Leser;
  `DecisionFixture` liest ohne Prüffälle. Kein Modell liegt als Datei im Repo.

**Präzisierung des Architects** (Wortlaut in `SPEC-387` Nr. 9 b) (4), keine ADR: Der Satz legt fest, welche Verstöße
der Bericht einer Operation nennt, und berührt weder Modulgrenze noch Abhängigkeit noch eine Eigenschaft des Builds).
„Je Verstoß“ verlangt, nach dem ersten weiterzuprüfen; ohne Regel nennte der Bericht Folgeverstöße, etwa nach einer
unbekannten Relation in einem Weg auch dessen Ende (H-2 aus slice-343), und welche er nennt, hinge von der Reihenfolge
der Prüfungen ab (F-6 aus slice-360). (4) legt deshalb nicht die Reihenfolge fest, sondern, welche Prüfung entfällt:
die, deren Gegenstand fehlt oder nicht die verlangte Art hat, und die, die den Wert eines Felds mit Verstoß liest. Je
Fall gibt es so genau eine Menge; die Ordnung der Liste steht schon in Nr. 10 c). Ausgenommen bleiben die Form der Datei
(ohne lesbares JSON gibt es kein Feld) und der Kopf (endet vor dem Abgleich nach (3)).

**Helfer `rejected`:** Er vergleicht `contentErrors` als Liste mit der erwarteten Liste ganzer Verstöße (`code`,
`ruleId`, Feldpfad) in der Ordnung nach Nr. 10 c); mit einem Verstoß ist sie einelementig wie bisher. Ein Fall mit
zusätzlichem Verstoß wird damit rot, ebenso ein fehlender und eine andere Ordnung.

**Matrix der Stände** (Erwartung aus (4), nicht aus dem Ist; `R` = `$.policyModel.rules[1]`, `C` = `$.policyModel
.testCases[0]`, `S` = `C.state`, `Q` = `C.request`):

| Zelle | Stand | Erwartung | Stelle |
|---|---|---|---|
| J1 | zwei Regeln mit je einem Verstoß, dazu ein Verstoß im Prüffall | alle drei, geordnet nach `ruleId`, Pfad | (4), Nr. 10 c) |
| J2 | eine Regel: unbekannte Aktion und unbekanntes Attribut in `condition` | beide | (4) |
| J3 | zwei unbekannte Felder in einem Objekt | beide | (4) |
| J4 | Ausdruck: unzulässige Funktion in `args[0]` und `args[1]`; `add` mit zwei Argumenten `TEXT` | je beide | (4), (1) |
| J5 | Kopf: `formatVersion` und `packageId` ungültig, Stand passt nicht | beide, nicht `$` | (4), (3) |
| J6 | Datei kein JSON; doppelter Schlüssel und ungültige Regel | allein der Verstoß der Form | (4) |
| J7 | Beziehung mit zwei nicht geführten Enden (`PARENT`, `PARENT`) | `sourceId` und `targetId` | (4), (1) |
| J8 | Verstoß in `principals` bei einer Anfrage mit `process` | der Verstoß | (4) |
| J9 | ein Verstoß in jeder der drei Listen von `policyModel` | alle drei | (4) |
| K1 | fehlendes Feld, Feld an unzulässiger Stelle (`path` bei `TENANT`) mit ungültigem Inhalt, unbekanntes Feld mit ungültigem Inhalt, `rules` keine Liste | allein das Feld | (4) erster Punkt |
| K2 | unbekannter Typ der Ressource einer Regel mit unbekanntem Attribut in `attributes`, einem Schritt, der nicht am Typ beginnt, `condition` über `resource.*` und einer Aktion der anderen Art | allein `R.resource.typeId` | (4) dritter und vierter Punkt |
| K3 | Ressource ohne Wert, Aktion keiner Art | Aktion und `resource` | (4) dritter Punkt |
| K4 | Schritt mit unbekannter Relation, Weg endet sonst nicht bei `identity` | allein `….path[0].relation` | (4) vierter Punkt |
| K5 | Argument mit Verstoß unter `and` | allein das Argument | (4) vierter Punkt |
| K6 | zwei leere `caseId` (bei `ruleId` fiele der Doppel auf den Pfad des Verstoßes selbst) | allein die beiden `caseId` | (4) fünfter Punkt |
| K7 | Objekt mit unbekanntem Typ, auf das Ressource und Beziehung zeigen | allein `typeId` des Objekts | (4) sechster Punkt |
| K8 | Beziehung mit unbekannter Relationsart und nicht geführten Enden | allein `relationTypeId` | (4) sechster Punkt |
| K9 | `assignedTo` bei Identität mit ungültiger `identityId` | allein die `identityId` | (4) sechster Punkt |
| K10 | Effekt ungültig bei Relationsregel ohne `target` | allein `effect` | (4) dritter Punkt |
| K11 | zwei Bedingungen über die Felder der Anfrage verletzt | `Q` einmal | (4), Nr. 10 c) |
| P1 | je Feld aus §1 fehlend: `testCases`; `identities`, `principals`, `objects`, `relations`, `roles`, `records`; `undetermined`; `systemRoles`; `owners` | allein das fehlende Feld | `SPEC-384` Nr. 1, Nr. 4; (1) |

Abgleich und Pfadform aus slice-360 (P0 bis P7, F1 bis F8, R1 bis R4) bleiben; ihre Fälle laufen mit dem neuen Helfer.
J1 bis J6, J8, J9 und K1 bis K11 stehen in `ModelViolationReportTest`, J7 in `ModelCaseReadTest`, P1 in den Fällen der
Pflichtfelder von `ModelPackageReadTest` (`testCases`) und `ModelCaseReadTest` (übrige).

**Fälle mit geänderter Erwartung** (Ist vor dem Code gegen (4); was der Lauf darüber hinaus findet, kommt vor dem Commit
der Fälle in diese Liste): `ModelCaseReadTest` „Verweise der Ausgangslage auf nicht gefuehrte Objekte werden
abgewiesen“ (Zelle J7: beide Enden statt `sourceId`, F-6 aus slice-360); der Fall der Pflichtfelder des Prüffalls
verliert seine Grenze im KDoc (P1). Der Lauf fand dazu: In „Verweise der Anfrage auf nicht gefuehrte Objekte werden
abgewiesen“ nennt `targetRef` ohne `relationTypeId` neben `request` auch `request.action` (`relation.create` passt
ohne Relation nicht zur Ressource; die Prüfung liest den Wert „fehlt“), und `targetRef` selbst entfällt, weil ohne
Relationsart kein Typ des Ziels besteht — dafür nennt (4) den Fall jetzt ausdrücklich („fehlt sie, entfällt der
Verweis“). In „relationTypes ausserhalb von relation-Regeln oder fremd wird abgewiesen“ steht bei `relation.create`
und `object.read` ohne `target` neben `relationTypes` auch `POLICY_RELATION_TARGET_MISSING` an `target`: Beide
Prüfungen lesen `actions`, und deren Wert ist gültig.

**Code** (ein Grund für alle: Der Leser endete am ersten Verstoß): Ein Sammler `ModelViolations` nimmt jeden Verstoß
mit Pfad auf, `ModelField` meldet jedes unbekannte Feld; jede Prüfung läuft in einem eigenen Versuch, und eine
abhängige Prüfung läuft nur, wenn ihr gelesenes Feld nach (4) einen Wert hat (kein Verstoß an oder unter seinem Pfad).
Der Ausdruck der Policy bekommt in `blf-model` eine sammelnde Form neben der bisherigen; Regelpakete lesen unverändert
bis zum ersten Verstoß. `TenantModelPolicy` prüft den Kopf vor `PackageEnvelope.read` je Feld, ordnet nach Nr. 10 c)
und entfernt gleiche Einträge. `principals` liest der Leser mit der Ausgangslage, nicht erst mit der Anfrage.

**Benannt statt gebaut** — abschließend gegen jede Meldestelle der Leser gelesen: Die Meldungen ohne Festlegung aus
slice-360 §3 (doppeltes geschütztes Attribut, doppelte Aktion, Zieltyp, doppelte `caseId`, Identität, Rolle, Objekt,
Identität und Objekt mit gleicher Kennung, doppelte Beziehung, `typeId` zur Art der Ressource, Grenze eines Listenwerts)
behalten ihren Pfad und ihre Träger slice-361 und slice-362; dieser Slice meldet sie je Vorkommen mit. Nicht gebaut:
`RulePackageCatalog` weist bei der Übergabe mit dem ersten Eintrag der geordneten Liste ab (`SPEC-384` Nr. 3 und Nr. 5
legen den Code der Abweisung bei mehreren Verstößen nicht fest); dazu der offene Punkt aus slice-360 §6 zu Nr. 10 c)
und dem optionalen `fieldPath` (Risiko unten).

Gelesen wurden: `SPEC-384` Nr. 1 bis 4, `SPEC-387` Nr. 9 b) (1) bis (3) und Nr. 10 c) und d), `SPEC-388` Nr. 1 c),
`SPEC-460` Nr. 5 und 6, `SPEC-463` Nr. 1 und 2, `SPEC-542` Anm. 10 Nr. 6 und 7, und
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) bis k). Keines ihrer Boundary- und
Negative-Kriterien nennt die Zahl der gemeldeten Verstöße; e) („Ein Stand ohne Prüffälle … wird nicht aktiviert“)
hält P1 für `testCases`.

**Mutationsproben** nach dem Commit der Fälle im Wegwerfbaum `open-iam-s363-mut` neben dem Repo, je Probe
`:blf-policy:test` mit `ModelPackageReadTest`, `ModelCaseReadTest` und `ModelViolationReportTest`: „nur der erste“
(Sammler gibt nach dem ersten auf), je Feld aus §1 „optional mit gültigem Ersatzwert“, je Lese-Regel aus (4) die
Abhängigkeit entfernt (K2 bis K10), die Prüfung unter einem Feld nach dem ersten Punkt von (4) nicht ausgelassen (K1),
Ordnung nach Nr. 10 c) entfernt, Doppel nicht entfernt, Kopf beim ersten Verstoß beendet (J5), sammelnde Form des
Ausdrucks durch die bisherige ersetzt (J4).

**Rücksprung aus `make gates`** (6→4): `solid-check` fand `MAX_CYCLOMATIC_COMPLEXITY` an `ModelCaseReader.read`,
`resource` und dem Wert eines Attributs sowie an `expr` in `RulePackage.kt`; die Funktionen sind geteilt, ohne
Verhaltensänderung (engster Sensor grün).

**Ergebnis der Mutationsproben** (Wegwerfbaum auf `99e0219cc`, Grundlauf grün): Alle 28 Proben enden mit Exit 1, jede
mit dem roten Fall ihrer Zelle — „nur der erste“ (zwölf Fälle), `testCases`, je Liste der Ausgangslage, `undetermined`,
`systemRoles` und `owners` (Fälle der Pflichtfelder), K1 bis K5, K7 bis K10, Ordnung (J1, J9, K3), Doppel (K11), Kopf
(J5), Ausdruck (J4) und Doppel an `caseId` (K6). Die Probe am Doppel der `ruleId` wird allein über „ein Verstoss ohne
ruleId als Zeichenkette nennt keine Regel“ rot; ein Fall in `ModelViolationReportTest` kann sie nicht sehen (K6).

**Nacharbeit nach dem Review** (F-1 bis F-5 des Reviews vom 2026-12-13): Vier Lese-Regeln aus (4) waren nicht
umgesetzt (F-1): Die Relationsfrage von `relationTypes` und `target` und das Fehlen von `target` lasen `resource` nicht,
das Doppel der Beziehungen verglich Enden mit Verstoß. Die Klasse wird geschlossen, indem jede Lese-Regel aus (4) einen
Fall bekommt, der ihren Folgeverstoß ausschließt (F-2), in `ModelViolationReportTest` „jede Lese-Regel einer Regel …“
und „jede Lese-Regel eines Prueffalls …“: `attributes`, `relationTypes` und `target` lesen `resource` und `actions`,
Einträge von `relationTypes` lesen `resource`, das Fehlen von `target` liest `resource`, `actions` und (K10) `effect`,
ein leeres `target` liest `effect`, `typeId`, `path` und `target.*` des Ziels lesen `relationTypes`, `path` liest
`resource`, `process` liest jedes seiner sechs Felder, `attributeId` eines geschützten Attributs liest `typeId`, die
Prüfung auf ein boolesches Ergebnis liest den obersten Knoten; im Prüffall das Doppel von Objekten und Beziehungen,
`attributes` und `undetermined` lesen `typeId`, `undetermined` liest `attributes`, `objectId`, `targetRef` und
`targetId` einer vorgeschlagenen Beziehung lesen ihr Feld, `proposed` und `objectId` lesen `kind`, `proposed` und
`attributeId` lesen `typeId`, `action` liest `kind`, `attributeId` und `relationTypeId`. Die übrigen Lese-Regeln halten
K2 bis K10 und J7.

F-3 ist in (4) entschieden, der Lesart des Codes folgend: Entfällt eine Prüfung, hat das Feld, an dem sie steht, keinen
Wert. Der Fall „relationTypeId ohne Typ der Ressource hat keinen Wert“ hält es (unbekannter Typ, `relationTypeId` `foo`,
`targetRef` auf ein geführtes Objekt, `object.read`: allein `typeId`). Der Code folgt dem Satz auch an `attributes`,
`relationTypes`, `path`, `target` und der Bedingung einer Regel und an `attributeId` und `relationTypeId` der Anfrage.
F-4: Die Doku nennt die Form nach `SPEC-463` Nr. 1 und 2 und das Feld an unzulässiger Stelle. F-5 (Kopf an zwei
Stellen) bleibt, unten in §6.

**Mutationsproben der Nacharbeit** (Wegwerfbaum, je Probe die drei Testklassen): je Lese-Regel aus der Liste oben die
Abhängigkeit entfernt, so dass die Prüfung ohne den Wert läuft — darunter Mutation A des Reviews (`target` ohne Wert von
`actions`) —, dazu die vier Stellen aus F-1 in ihrer Form vor der Nacharbeit und der Satz aus F-3 (`relationTypeId`
ohne Typ mit Wert).

**Ergebnis der Mutationsproben der Nacharbeit** (Wegwerfbaum auf `61c6badcb`, Grundlauf grün): Alle 38 Proben enden
mit Exit 1, jede rot an einem der beiden Fälle „jede Lese-Regel …“ oder, für `effect` beim fehlenden Ziel, an K10;
Mutation A an „target liest actions“. Nach der Teilung des Ziel-Lesens unter die Komplexitätsschwelle liefen die sechs
Proben am Ziel (A, `resource` an Relationsfrage, Einträgen und fehlendem Ziel, `effect` am fehlenden und am leeren
Ziel) auf `1034d325f` erneut, alle Exit 1, jede rot an ihrem benannten Teilfall.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-360](../done/slice-360-bericht-der-modellpruefung-festlegen.md) liegt in `done/`,
weil beide den Helfer `rejected` ändern; kein Slice, der `blf-policy` ändert, liegt in `in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Je Verstoß zu melden verlangt, das Lesen über einen
  ersten Verstoß hinaus fortzusetzen, und das trägt der Leser nicht ohne Umbau; dann trennt der Planner die Teile.
- `in-progress` → `open` (blockiert): Ein ausgeliefertes Modell ohne eines der Felder lässt sich nicht nachziehen.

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

- Ein gespeicherter oder ausgelieferter Stand ohne eines der Felder wird nach der Angleichung abgewiesen. Ausgang:
  **entfallen** — jedes Modell im Repo führt die Felder (Suche in §3, Verifikation), und beide E2E-Targets aktivieren
  ihre Modelle grün (§7); ein ausgelieferter Stand außerhalb des Repos besteht nicht.
- Mehrere Verstöße bei der Übergabe: `RulePackageCatalog` nennt den ersten der geordneten Liste; welcher Code die
  Übergabe bei `RULE_PACKAGE_REJECTED` und `POLICY_RELATION_TARGET_MISSING` zugleich abweist, legt die Spezifikation
  nicht fest. Ausgang: **weiter offen**, Träger
  [slice-361](../done/slice-361-struktur-der-modellregeln-festlegen.md) (§1 „Übernommen aus slice-363“).
- Aus slice-360 §6 übernommen: Nr. 10 c) ordnet Verstöße ohne Feldpfad, und `ModelContentError.fieldPath` ist optional,
  obwohl der Compiler nach (1) stets einen nennt; (4) ändert daran nichts, die Seeds in `PolicyQueryModelCases` bleiben.
  Ausgang: **weiter offen**, Träger
  [slice-411](../done/slice-411-jede-lese-regel-des-modellberichts-in-beiden-richtungen-belegen.md)
  (§1, erste Zeile
  der DoD).
- Der Diff ändert Dateien unter `referenzanwendung/`; die Closure fährt die E2E-Targets (`SPEC-542` Anm. 10 Nr. 6 b)).
  Ausgang: **eingetreten**, beide E2E-Targets liefen an der Closure grün (§7).
- Der Kopf der Datei steht an zwei Stellen, in `TenantModelPolicy.header` und in `PackageEnvelope.read`; eine Änderung
  an `formatVersion`, `packageId` oder `version` muss beide treffen (F-5 des Reviews, INFO). Ausgang: **akzeptiert**
  von der Closure. `PackageEnvelope.read` liest den Kopf auch der Regelpakete und endet am ersten Verstoß, wie
  `checkedActive` es braucht; `TenantModelPolicy.header` meldet je Verstoß, wie (4) es für den Bericht verlangt. Eine
  Änderung am Kopf ist eine Änderung von `SPEC-463`, deren Slice beide Leser nennt; J5 hält den Kopf im Bericht. Ein
  Träger entsteht erst, wenn der Kopf sich ändert; slice-411 schließt den Punkt in §1 aus.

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

- **Was hat funktioniert:** Die Matrix in §3 vor dem ersten Fall und der Helfer `rejected`, der die ganze Liste
  vergleicht, machten jede der 28 Proben des ersten Laufs und der 38 der Nacharbeit rot; die Pflichtfelder hielten in
  der Verifikation je Feld (V-M3 bis V-M12). Die Präzisierung (4) kam ohne ADR aus.
- **Was ging anders als geplant:** Die Matrix nannte die Lese-Regeln aus (4) als Zellen K2 bis K10, nicht je Regel in
  beiden Richtungen. Das Review fand vier nicht umgesetzte Lese-Regeln (F-1) und Regeln ohne Fall (F-2); die Nacharbeit
  schloss sie, öffnete aber unter `target` ohne Wert von `resource` eine neue Lücke (N-1), und das Doppel der
  Beziehungen blieb ohne Fall (N-2). (4) ließ die Lesart zum Wert nach entfallener Prüfung offen (F-3, in (4)
  entschieden) und lässt die Körnung „bekannt“ gegen „passt“ offen (V-3).
- **Doku-Update:** `SPEC-387` Nr. 9 b) (4) mit Zeilen in der Historie; `docs/user/autorisierung-einrichten.md` nennt
  Bericht je Verstoß, Ordnung, Form der Datei, Kopf und Pflichtfelder der Ausgangslage.
- **Review:** [Review](../../../reviews/2026-12-13-slice-363-review.md) mit einer Nachschau.
  - F-1 und F-2 (MEDIUM): behoben in `92d12ba89`, `61c6badcb` und `1034d325f`; Fälle „jede Lese-Regel …“.
  - F-3 (MEDIUM): in (4) entschieden, ein Feld mit entfallener Prüfung hat keinen Wert; Fall „relationTypeId ohne Typ
    der Ressource hat keinen Wert“.
  - F-4 (LOW): behoben in der Nutzerdoku.
  - F-5 (INFO): akzeptiert, Begründung in §6.
  - N-1 und N-2 (MEDIUM, nicht blockierend nach der einen Nachschau): Träger
    [slice-411](../done/slice-411-jede-lese-regel-des-modellberichts-in-beiden-richtungen-belegen.md),
    mit der Auflage
    der Nachschau, die Klasse vollständig abzudecken, jede Lese-Regel in beiden Richtungen mit Fall.
- **Verifikation:** [Verifikation](../../../reviews/2026-12-13-slice-363-verifikation.md), DoD bis zur Closure erfüllt,
  nicht blockierend.
  - V-1 (MEDIUM): behoben an dieser Closure, `make integration-test` fuhr die drei Integrationseinheiten mit `PASS`,
    Stempel in `6a8af01cf`.
  - V-2 (LOW) und V-3 (INFO): Träger slice-411; V-3 legt der Architect dort vor den Fällen zu N-1 fest.
- **Benannt statt gebaut, mit Träger:** der Code der Abweisung durch `RulePackageCatalog` bei mehreren Verstößen in
  [slice-361](../done/slice-361-struktur-der-modellregeln-festlegen.md); Nr. 10 c) und der optionale `fieldPath`
  in
  slice-411.
- **Belege mit Commit:** Dreimal `git merge main`, Konflikte nur in der Historie der Spezifikation, beide Seiten
  behalten: `872c3559a` (slice-409, Claim von slice-408), `a57a6c6e9` (slice-342; ändert
  `referenzanwendung/src/durchstich/` und eine Integrationseinheit, daher alle Läufe erneut) und `4877f4651`
  (die Folge-ADR zu Stand und Träger des E2E-Laufs, Integrationsstempel nach slice-342; allein Dokumente und
  `stempel/`, ohne Konflikt; nach
  [ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) Nr. 1 kein erneuter E2E-Lauf).
  Die Läufe zwischen dem ersten und zweiten Merge (`make gates`, `make contract-test` mit 556 Fällen,
  `make integration-test`, beide E2E-Targets, `make stempel-check`, alle Exit 0) belegen einen Stand, der nicht nach
  `main` geht. Die tragenden Läufe, nacheinander, je mit `systemd-run`-Deckel:
  - `make gates` (12G) auf `a57a6c6e9`: Exit 0, contract-test 556 Fälle `PASS`; Stempel in `1a8f655ea`. Er nannte die
    drei ungültigen Integrationsstempel aus V-1.
  - `make integration-test` (8G) auf `1a8f655ea`: Exit 0, 5 Einheiten `PASS` — die drei Integrationseinheiten
    gelaufen, `ddl-blf-archive-postgresql` übernommen, `ddl-blf-persistence-postgresql` als Stichprobe; Stempel in
    `6a8af01cf`.
  - `make e2e-embedded` (8G) auf `6a8af01cf`: Exit 0, 171 Fälle in 42 Klassen, 0 Fehler, 0 übersprungen.
  - `make keycloak-e2e-embedded` (8G) auf `4877f4651`: Exit 0, Provisionierung 12 Fälle, ganzer Weg 1 Fall, 0 Fehler.
  - `make stempel-check` (8G) auf `4877f4651`: Exit 0, „Selbstprobe und Stempel gueltig“, keine Integrations- oder
    Generator-Einheit ohne gültigen Stempel; kein Lauf danach änderte `stempel/`.
  Auslöser nach `SPEC-542` Anm. 10 Nr. 7 sind `referenzanwendung/src/main/` und `src/durchstich/`; die E2E liefen
  nach dem letzten Merge von `main`, der einen Auslöser ändert, und vor dem Merge nach `main`.
- **Lerneintrag (geschärfte Regel, benannt, nicht verkörpert):** Schreibt ein Slice eine Lese- oder Abhängigkeitsregel
  in die Spezifikation, bekommt jede Regel in §3 zwei Zellen: Das gelesene Feld ohne Wert lässt die lesende Prüfung
  entfallen, und eine Prüfung am selben Ort, die es nicht liest, läuft weiter. Eine Zelle je Regel prüft nur die erste
  Richtung; die Nacharbeit schloss sie und öffnete die zweite (N-1). Die Regel steht als Auflage in slice-411 und wird
  verkörpert, sobald `BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder` an der Closure von wave-004 gelesen wird.
  Benannte Spec-Lücke: die Körnung „bekannt“ gegen „passt“ in (4) (V-3), Träger slice-411.
- **Beobachtungs-Register:**
  - neu `BEO-ALL/praezisierung-laesst-lesart-offen`
    ([Eintrag](../observations/BEO-ALL/praezisierung-laesst-lesart-offen/observation.md)), Beleg `evidence/slice-363.md`
    (F-3, V-3); ein Beleg, unter der Schwelle. `BEO-ALL/praezisierung-quantifiziert-weiter-als-ihr-traeger` passt nicht,
    dort legt ein Satz einem fremden Träger ein Verhalten bei.
  - `evidence/slice-363.md` ergänzt in
    [`BEO-ALL/tragende-stelle-ohne-fall`](../observations/BEO-ALL/tragende-stelle-ohne-fall/observation.md) (F-2, N-2),
    [`BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder`](../observations/BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder/observation.md)
    (F-1 und F-2 kehren als N-1 und N-2 wieder),
    [`BEO-ALL/korrektur-erzeugt-neue-luecke`](../observations/BEO-ALL/korrektur-erzeugt-neue-luecke/observation.md)
    (N-1 aus `61c6badcb`),
    [`BEO-ALL/festlegung-folgt-dem-code-ohne-lesung`](../observations/BEO-ALL/festlegung-folgt-dem-code-ohne-lesung/observation.md)
    (F-1, N-1: Regel im Code nicht umgesetzt) und
    [`BEO-ALL/doku-nennt-festlegung-der-spezifikation-nicht`](../observations/BEO-ALL/doku-nennt-festlegung-der-spezifikation-nicht/observation.md)
    (F-4, V-2).
- **Paarungen:** prüft nach der DoD die Closure der Welle; das Kästchen bleibt offen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt `blf-policy`.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-11 durchgegangen. Treffer:
`BEO-ALL/tragende-stelle-ohne-fall` (verkörpert) — jedes Glied einzeln mutieren;
`BEO-ALL/fall-legt-verstoss-gegen-die-spezifikation-fest` (verkörpert) — Fälle prüfen die Zusage.

Alle berührten Sub-Areas GF.

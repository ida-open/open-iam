# Slice slice-411: Jede Lese-Regel des Modellberichts in beiden Richtungen belegen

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

**Berührte Spec-Stellen:** `SPEC-387` Nr. 9 b) (4), alle sechs Punkte, und Nr. 10 c).

**Verantwortlich:** Claude (Zweig `slice-411`).

**Autor:** Claude (Planner). **Datum:** 2026-12-13.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Bericht von `PolicyModelCompiler.checkCandidate` folgt jeder Lese-Regel aus `SPEC-387` Nr. 9 b) (4), und
jede Lese-Regel hat einen Fall in beiden Richtungen: Ihr Folgeverstoß entfällt, wenn das gelesene Feld keinen Wert hat,
und eine Prüfung am selben Ort, die das Feld nicht liest, läuft weiter und meldet ihren Verstoß.

Herkunft: Nachschau des Reviews und Verifikation von
[slice-363](../done/slice-363-jeden-verstoss-und-jedes-pflichtfeld-des-modells-melden.md). Übernommen werden:

- **N-1** (MEDIUM): Ohne Wert von `resource` prüft `ModelPackageReader` nichts unter einem eingeschränkten `target`,
  auch keine Prüfung, die `resource` nicht liest — eine unbekannte Funktion in `target.condition`, ein unbekannter
  Schritt in `target.path`, ein unbekannter `target.typeId`. Bei der Regel selbst laufen dieselben Prüfungen. Der
  Bericht verschweigt damit Verstöße, die (4) verlangt; die Abweisung bleibt.
- **N-2** (MEDIUM): Kein Fall belegt, dass das Doppel der Beziehungen eines Prüffalls ohne Wert von `objects` entfällt
  (`ModelCaseReader`, Mutation M2 der Nachschau und V-M13 der Verifikation überleben). Hier nicht mehr zu bauen:
  [slice-362](../done/slice-362-struktur-der-prueffaelle-festlegen.md) belegt ihn mit der Zelle D7 (Probe C42c)
  und die Gegenrichtung der Doppel aus `SPEC-384` Nr. 4 e) (5) mit D8 bis D10; beide zählen für die Auflage der
  Nachschau wie die Fälle aus slice-363 und stehen in der Satztabelle beim Fall.
- **V-2** (LOW): `docs/user/autorisierung-einrichten.md` fasst die Folgeverstöße enger als (4): Sie nennt nicht, dass
  ein Feld, dessen eigene Prüfung entfallen ist, keinen Wert hat, und nicht die Regel unter einem Knoten mit
  unbekannter Funktion.
- **V-3** (INFO): (4) legt nicht fest, ob die Prüfung, dass eine Relation oder ein Typ bekannt ist, dieselbe Prüfung ist
  wie die, ob der Schritt oder `target.typeId` zum Typ passt („ein Schritt liest den Typ, an dem der Weg beginnt“). Der
  Code liest in `path` einer Regel nur die Passung als abhängig, unter `target` beides.

- **N-3** (Fund des Laufs, MEDIUM): Mit einem Verstoß der Form in einem Ausdruck (unzulässige Funktion, unbekanntes
  Feld, Tiefe) endete der Leser der Bedingung vor der Typprüfung; ein unbekanntes Attribut in einem Argument daneben
  fehlte im Bericht, obwohl (4) „jede andere“ Prüfung laufen lässt. Hier behoben: `RulePackageReader` liefert die
  Teilbäume ohne Verstoß, die Typprüfung läuft in ihnen.

**Übernommen aus slice-363 §6** (zuvor slice-360 §6, Review F-4): Nr. 10 c) ordnet Verstöße ohne Feldpfad, und
`ModelContentError.fieldPath` ist optional, obwohl der Compiler nach (1) stets einen nennt; die Seeds in
`PolicyQueryModelCases` führen einen Verstoß ohne Feldpfad. Der Architect entscheidet im selben Durchgang wie V-3, ob
Nr. 10 c) und der Typ nachgezogen werden, oder hält die Freiheit ausdrücklich fest.

**Reihenfolge:** Zuerst legt der Architect die Lesart zu V-3 in (4) fest, mit Zeile in der Historie; erst danach
entstehen Matrix und Fälle zu N-1, sonst hält ein Fall eine der beiden Lesarten fest
(`BEO-ALL/fall-legt-verstoss-gegen-die-spezifikation-fest`).

**Auflage der Nachschau:** Die Klasse wird vollständig geschlossen, nicht N-1 und N-2 einzeln. Jede Lese-Regel aus (4)
— dritter bis sechster Punkt, dazu die Regel des ersten Punkts für Felder und Knoten ohne Prüfung darunter — bekommt
einen Fall in jeder Richtung; was slice-363 schon belegt (K1 bis K11, J7, „jede Lese-Regel …“) und slice-362 (D7 bis
D10), zählt mit und wird in
der Satztabelle beim Fall genannt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein zweiter Ort für den Kopf der Datei: `TenantModelPolicy.header` und `PackageEnvelope.read` prüfen
  `formatVersion`, `packageId` und `version` beide (F-5 aus slice-363); slice-363 nimmt das als bekannt hin, ein
  Änderungsbedarf am Kopf entsteht hier nicht.
- Kein Code der Abweisung durch `RulePackageCatalog` bei mehreren Verstößen — `SPEC-384` Nr. 3 und Nr. 5, Träger
  [slice-361](../done/slice-361-struktur-der-modellregeln-festlegen.md).
- Keine Form des Feldpfads und keine neuen Felder — tragen slice-360 und slice-361 bzw. slice-362.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Lesart: (4) legt fest, ob „bekannt“ und „passt zum Typ“ eine Prüfung oder zwei sind (V-3), und Nr. 10 c)
      entscheidet über den optionalen `fieldPath` (entschieden: Zusage jeder Umsetzung), mit Zeile in der Historie; die
      Nutzerdoku nennt den Wert eines Felds nach entfallener Prüfung und die Regel unter einem Knoten mit unbekannter
      Funktion (V-2).
- [x] Code: Unter einem Feld ohne Wert läuft jede Prüfung, die es nicht liest; unter `target` ohne Wert von `resource`
      melden `condition`, `path` und `typeId` ihre Verstöße, soweit sie nach der Lesart `resource` nicht lesen (N-1);
      die Typprüfung eines Ausdrucks läuft in den Teilen ohne Verstoß der Form weiter (N-3).
- [x] Fälle zu [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell): §3 trägt vor dem ersten Fall
      den Zustandsraum — je Lese-Regel aus (4) die Stände „gelesenes Feld mit Wert“ und „ohne Wert“, je Stand eine
      Prüfung, die es liest, und eine, die es nicht liest — und die Satztabelle: jeder Satz von (4) mit Zelle und Fall
      oder Ausnahme mit Grund. Je Lese-Regel ist die Mutation in beiden Richtungen rot (Abhängigkeit entfernt;
      Abhängigkeit über die Regel hinaus ausgedehnt), in einem eigenen Arbeitsbaum
      (`AGENTS.md` §6).
- [x] `make gates` grün; ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die
      bestehenden E2E-Targets nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b);
      `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel.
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
| `spec/specification.md` (`SPEC-387` Nr. 9 b) (4), Nr. 10 c), Historie) | update | Lesart zu V-3, Freiheit des `fieldPath` |
| `blf/core/blf-policy/src/main/` (`ModelPackageReader`) | update | N-1: `target` ohne Wert von `resource`; N-3 |
| `blf/domain/blf-model/src/main/` (`RulePackageReader`) | update | N-3: `readPolicyExpressionParts` |
| `blf/core/blf-policy/src/test/` (`ModelRuleReadingTest`, `ModelCaseReadingTest`, `ModelDuplicateReadingTest`, `ModelReadings`) | neu | Fälle beider Richtungen je Lese-Regel; die Doppel D01 bis D04 |
| `blf/core/blf-policy/src/test/` (`ModelViolationReportTest`) | update | Erwartung „target liest resource“ (N-1) |
| `blf/testing/blf-model-tests/src/test/` (`PolicyExpressionPartsTest`) | neu | Teile eines Ausdrucks (N-3) |
| `docs/user/autorisierung-einrichten.md` | update | V-2 |
| `stempel/` | update | Stempel aus `make gates` (`AGENTS.md` §3.8) |

Gelesen wurden: `SPEC-387` Nr. 9 b) (1) bis (4) und Nr. 10 c), `SPEC-384` Nr. 2 bis 4, `SPEC-460` Nr. 5 und 6,
`SPEC-463` Nr. 1 und 2, [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) bis k) und
`ModelPackageReader`, `ModelCaseReader`, `ModelRelations`, `ModelViolations`, `RulePackageReader.readPolicyExpression`.

**Lesart zu V-3** (Architect bestätigt, in (4) und der Historie; keine ADR, sie berührt weder Modulgrenze noch
Abhängigkeit noch den Build): Bei einem Schritt von `path` und bei `target.typeId` sind „bekannt“ und „passt zum Typ“
zwei Prüfungen; die erste liest nichts, die zweite den Typ, an dem der Weg beginnt bzw. `relationTypes` und `resource`.
Bei einem Eintrag von `relationTypes`, `relationTypeId` der Anfrage und `relationTypeId` einer vorgeschlagenen Beziehung
ist es eine Prüfung (die Relation gehört zum Typ der Ressource), die diesen Typ liest. Sie ist Festlegung der
Spezifikation, nicht Beschreibung des Ist; der Wortlaut in (4) trägt den Code. Ob `target` leer sein darf, liest
`resource` und `effect`, nicht `actions` (wie der Code).

**Feldpfad (Architect, F-4):** Nr. 9 b) gilt für jede Umsetzung: Zu jedem Verstoß steht ein `fieldPath`; allein
`ruleId` darf fehlen. Die Freiheit „Umsetzung ohne Modellprüfung“ entfällt, der Satz in Nr. 10 c) ist ersetzt, und
die Historie trägt die Zeile. Keine ADR und keine Änderung des Typs: `fieldPath?` bleibt in `blf-api` stehen, weil
ein Typwechsel die Signatur des Ports ändert (`make port-signaturen-check`,
[ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)) und nichts gewinnt, das
ein Fall nicht schon hält. Akzeptiertes Negativ: Der nullbare Typ bleibt als Rest, die Ordnung bestimmt ihn
weiter; die Seeds in `PolicyQueryModelCases` (ein Verstoß ohne Feldpfad) prüfen diese Ordnung am Typ und bleiben
unverändert. Der Code und die Fälle von slice-411 ändern sich nicht.

**Zustandsraum.** Je Lese-Regel aus (4) vier Stände eines Falls; „Ursache“ nimmt dem gelesenen Feld den Wert (ein
Verstoß an oder unter ihm), „liest“ ist die Prüfung, die es liest, „frei“ eine Prüfung am selben Ort, die es nicht
liest:

| Stand | Erwartung | Gilt für |
|---|---|---|
| mit Wert, liest | der Verstoß der lesenden Prüfung | (4) zweiter Punkt: „liest ein Feld mit Wert“ |
| ohne Wert, liest | allein die Ursache; die lesende Prüfung entfällt | (4) zweiter Punkt: „entfällt“ |
| mit Wert, liest nicht | der Verstoß der freien Prüfung | (4) zweiter Punkt: „jede andere läuft“ |
| ohne Wert, liest nicht | Ursache und freier Verstoß, geordnet nach Nr. 10 c) | (4) zweiter Punkt: „jede andere läuft“, auch an demselben Objekt |

Erwartung aus (4), nicht aus dem Ist; jeder Stand vergleicht die ganze Liste (`assertReadings`). Die Zeilen der Matrix
sind Fälle; ihr Wortlaut steht als Name des `Reading` im Test (`RR` = `ModelRuleReadingTest`, `CR` =
`ModelCaseReadingTest`, `VR` = `ModelViolationReportTest`). In Spalte „frei“ steht der Verstoß, der neben der Ursache
bleibt; wo (4) eine Prüfung am selben Ort nennt, die das Feld nicht liest, ist es diese.

| Zelle | Lese-Regel (4) | Ursache | liest | frei |
|---|---|---|---|---|
| R01 | Aktion liest `resource` | `resource.typeId` unbekannt | `schema.read` an `document` | Aktion `nope` |
| R02 | `attributes` liest `resource` | `resource.typeId` | `attributes` bei `object.read` | Eintrag kein Text |
| R02b | Eintrag von `attributes` liest `resource` | `resource.typeId` | unbekanntes Attribut | Eintrag kein Text |
| R03 | `attributes` liest `actions` | `actions[0]` unbekannt | `attributes` bei `object.read` | Eintrag kein Text |
| R04 | `relationTypes` liest `resource` | `resource.typeId` | `relationTypes` bei `object.read` | Eintrag kein Text |
| R05 | `relationTypes` liest `actions` | `actions[0]` | `relationTypes` bei `object.read` | Eintrag kein Text |
| R06 | Eintrag von `relationTypes` liest `resource` | `resource.typeId` | unbekannte Relation | Eintrag kein Text |
| R07 | `target` liest `resource` | `resource.typeId` | `target` bei `object.read` | `target.typeId` unbekannt (N-1) |
| R08 | `target` liest `actions` | `actions[0]` | `target` bei `object.read` | `target.typeId` unbekannt |
| R09 | fehlendes `target` liest `resource` | `resource.typeId` | `POLICY_RELATION_TARGET_MISSING` | Feld `x` |
| R10 | fehlendes `target` liest `actions` | `actions[1]` | `POLICY_RELATION_TARGET_MISSING` | Feld `x` |
| R11 | fehlendes `target` liest `effect` | `effect` | `POLICY_RELATION_TARGET_MISSING` | Feld `x` |
| R12 | leeres `target` liest `resource` | `resource.typeId` | `POLICY_RELATION_TARGET_MISSING` | Feld `x` |
| R13 | leeres `target` liest `effect` | `effect` | `POLICY_RELATION_TARGET_MISSING` | Feld `x` |
| R14 | `target.typeId` passt liest `relationTypes` | `relationTypes[0]` | `target.typeId` passt nicht | `target.path[0].relation` unbekannt |
| R15 | `target.typeId` passt liest `resource` | `resource.typeId` | `target.typeId` passt nicht | `target.path[0].relation` unbekannt (N-1) |
| R16 | `target.path` ohne `typeId` liest `relationTypes` | `relationTypes[0]` | Anschluss des Schritts | `path[0].direction` |
| R17 | `target.*` liest `target.typeId` | `target.typeId` | unbekanntes Attribut | `condition.op` (N-1) |
| R18 | `target.*` ohne `typeId` liest `relationTypes` | `relationTypes[0]` | Quelle nicht eindeutig | `condition.op` (N-1) |
| R19 | `path` liest `resource` | `resource.typeId` | Anschluss des Schritts | `path[0].relation` unbekannt |
| R20 | `attr` der Quelle `resource` liest `resource` | `resource.typeId` | unbekanntes Attribut | `condition.args[1].op` (N-3) |
| R21 | Schritt liest die Schritte davor | `path[0].relation` | Anschluss von `path[1]` | `path[0].repeat` |
| R22 | Ende bei `identity` liest alle Schritte | `path[1].relation` | `path` endet nicht bei `identity` | `path[0].repeat` |
| R23 bis R29 | `process` liest `resource`, `actions`, `permission`, `path`, `condition`, `target.path`, `target.condition` | je der Verstoß am gelesenen Feld | `process` | `process.definitionId` |
| R30 | Typprüfung eines Knotens liest die Argumente | `condition.args[0].args[0]` | `condition.args[0]` | `condition.args[1].op` (N-3) |
| R31 | boolesches Ergebnis liest den obersten Knoten | `condition.args[0]` | `condition` | Feld `x` |
| R32 | `attributeId` eines geschützten Attributs liest `typeId` | `typeId` | `attributeId` | `onDenied` |
| C01 | Ende einer Beziehung liest `objects` | `objects[0].typeId` | `sourceId` nicht geführt | `dormant` |
| C02 | `objectId` der Ressource liest `objects` | `objects[0].typeId` | `objectId` nicht geführt | Feld `x` |
| C03 | `targetRef` liest `objects` | `objects[0].typeId` | `targetRef` nicht geführt | Feld `x` |
| C04 | Ziel einer vorgeschlagenen Beziehung liest `objects` | `objects[0].typeId` | `targetId` nicht geführt | Feld `x` |
| C05 | `identityId` eines Principals liest `identities` | `identities[0].identityId` | `identityId` unbekannt | `systemRoles[0]` |
| C06 | `assignedTo` einer Rolle liest `identities` | `identities[0].identityId` | `assignedTo[0]` unbekannt | `permissions[0]` |
| C07 | Doppel von Objekten liest `typeId` und `objectId` | `objects[0].typeId` | `objects[1]` doppelt | `objects[0].objectId` |
| C08 | Doppel von Beziehungen liest die Enden | `sourceId` beider | `relations[1]` doppelt | `relations[1].dormant` |
| C09 | Ende auf eine Identität liest `identities` | `identities[0].identityId` | `targetId` nicht geführt | `dormant` |
| C10 | Ende liest `relationTypeId` | `relationTypeId` | `sourceId` nicht geführt | `dormant` |
| C11 | `attributes` liest `typeId` | `objects[0].typeId` | `attributes.rank` ungültig | `objectId` |
| C12 | `undetermined` liest `typeId` | `objects[0].typeId` | `undetermined[0]` unbekannt | `objectId` |
| C13 | `undetermined` liest `attributes` | `attributes.rank` | `undetermined[0]` zugleich konkret | `undetermined[1]` |
| C14 bis C18 | `typeId`, `objectId`, `proposed`, `proposedRelations` der Ressource und `action` lesen `kind` | `resource.kind` | je das Feld an falscher Art | Feld `x` |
| C19 | `proposed` liest `typeId` der Ressource | `resource.typeId` | `proposed.rank` ungültig | Feld `x` |
| C20 | `attributeId` liest `typeId` | `resource.typeId` | `attributeId` unbekannt | Feld `x` |
| C21 | `relationTypeId` der Anfrage liest `typeId` | `resource.typeId` | `relationTypeId` unbekannt | Feld `x` |
| C22 | `relationTypeId` einer vorgeschlagenen Beziehung liest `typeId` | `resource.typeId` | `relationTypeId` unbekannt | Feld `x` |
| C23 | `targetRef` liest `relationTypeId` | `request.relationTypeId` | `targetRef` nicht geführt | `targetRef` kein UUID |
| C24 | `targetId` einer vorgeschlagenen Beziehung liest `relationTypeId` | `relationTypeId` | `targetId` nicht geführt | Feld `x` im Eintrag |
| C25 | `objectId` liest `typeId` | `resource.typeId` | `objectId` nicht geführt | Feld `x` |
| C26 | `action` liest `attributeId` | `request.attributeId` | `action` passt nicht | Feld `x` |
| C27 | `action` liest `relationTypeId` | `request.relationTypeId` | `action` passt nicht | Feld `x` |

Zu R23 bis R29 und C14 bis C18: je Lese-Regel eine Zeile im Test (sieben bzw. fünf `Reading`); die Spalten nennen den
Verstoß der jeweiligen Regel. Die Teile einer Bedingung stehen einzeln: `process` liest sechs Felder, und seine
Bedingung hat sieben Teile (Ressource ohne Objekttyp, Aktion außerhalb der Prozessaktionen, `permission`, `path`,
`target.path`, Quelle der `condition`, Quelle der `target.condition`), je Teil ein Stand „mit Wert, liest“.

**Satztabelle** (jeder Satz von `SPEC-387` Nr. 9 b) (4); `J` und `K` aus
[slice-363](../done/slice-363-jeden-verstoss-und-jedes-pflichtfeld-des-modells-melden.md), `D` aus
[slice-362](../done/slice-362-struktur-der-prueffaelle-festlegen.md)):

| Satz | Zelle und Fall |
|---|---|
| prüft weiter, jeden Verstoß, geordnet, einen gleichen einmal | J1, J2, J3, J9, K11 (`VR`) |
| vor dem Abgleich: Form allein; Kopf je Verstoß | J5, J6 (`VR`) |
| unter einem fehlenden, unzulässigen, unbekannten oder falsch geformten Feld nichts; Knoten mit unzulässiger Funktion, jenseits der Tiefe | K1, K5 (`VR`); Geschwister laufen weiter: `RR` „neben einem Feld mit Verstoss“; Tiefe: `ModelConditionNestingTest` |
| ein Feld mit Verstoß hat keinen Wert; fehlendes Wahlfeld hat den Wert „fehlt“; entfallene Prüfung nimmt dem Feld den Wert; jede andere läuft | alle Zellen R und C; „fehlt“: R23 bis R29 (Wahlfelder `permission`, `path`, `condition`, `target` fehlen im Stand „mit Wert, liest nicht“) |
| Aktionen lesen `resource`; Aktion keiner Art bleibt Verstoß | R01, K3 (`VR`) |
| `attributes`, `relationTypes`, `target` lesen `resource`, `actions`; Einträge `resource`; `path`, `attr` lesen `resource` | R02 bis R08, R19, R20; `path` liest `actions` nicht: R34 |
| `target` fehlen, leer: `effect` | R09 bis R13, K10 (`VR`) |
| `typeId` passt: `relationTypes`, `resource`; `path` ohne `typeId`, `target.*` | R14 bis R18 |
| unter `target` ohne Wert von `resource` oder `actions` laufen die Prüfungen, die beide nicht lesen | R07, R08, R15, R17, R18, R33 (N-1); `target` mit `path` falscher Art ist nicht leer: R35 |
| `process` liest sechs Felder | R23 bis R29 |
| `attributeId` liest `typeId` | R32 |
| Schritt liest Typ am Beginn und die Schritte davor; Ende bei `identity` | R19, R16, R21, R22 |
| Typprüfung eines Knotens liest die Argumente; boolesches Ergebnis den obersten Knoten; Teile daneben | R30, R31, R20 (N-3); Teile unter einem Knoten mit Verstoß an sich: R36 |
| Doppel liest die Werte, die es vergleicht | C07, C08, D01 bis D04 (dieser Slice), D7 bis D10 (slice-362) |
| Verweis liest `typeId`, `objectId`, `identityId` und `relationTypeId` | C01 bis C06, C09, C10, C23, C24 |
| `attributes`, `undetermined` lesen `typeId`; `undetermined` liest `attributes` | C11 bis C13 |
| Anfrage: Felder der Ressource lesen `kind`; Felder der Anfrage lesen den Typ; `action` liest `kind`, `attributeId`, `relationTypeId` | C14 bis C22, C25 bis C27 |

**Fälle mit geänderter Erwartung** (Ist vor dem Code gegen (4)): `ModelViolationReportTest` „jede Lese-Regel einer Regel
schliesst ihren Folgeverstoss aus“, Fall „target liest resource“: Das `typeId` `nope` unter `target` war ein
Verstoß, den (4) bei unbekannter Ressource verlangt (N-1, R07); der Fall nennt jetzt `role`, einen bekannten Typ, den
die Passung ohne Wert von `resource` nicht prüft. Die Fälle K2 und K4 und die übrigen Fälle „jede Lese-Regel …“
behalten ihre Erwartung.

**Benannt statt gebaut:** `RulePackageCatalog` weist bei mehreren Verstößen mit dem ersten ab (`SPEC-384` Nr. 3 und
Nr. 5, Träger [slice-361](../done/slice-361-struktur-der-modellregeln-festlegen.md)); der Kopf der Datei an zwei Stellen
(§1); Aktionen (Träger slice-365) und Doppel innerhalb eines Eintrags (Träger slice-415) tragen andere Teile.

**Mutationsproben** nach dem Commit der Fälle im Wegwerfbaum `open-iam-s411-mut` neben dem Repo, je Probe die Klassen
`ModelRuleReadingTest`, `ModelCaseReadingTest`, `ModelViolationReportTest`, `ModelPackageReadTest` und
`ModelCaseReadTest` von `:blf-policy:test`: je Lese-Regel A „Abhängigkeit entfernt“ (die lesende Prüfung läuft ohne
Wert) und B „über die Regel hinaus ausgedehnt“ (eine freie Prüfung entfällt ohne den Wert), dazu je Teil einer
Bedingung die Prüfung entfernt. Eine Probe ist „gleichwertig“, wenn kein Fall sie unterscheiden kann, und vom
Compiler gehalten, wenn sie nicht übersetzt.

**Nacharbeit nach dem Review (F-1 bis F-3, I-1, I-2).** Neue Zellen und Fälle, Gegenseite je Zelle:

| Zelle | Lese-Regel (4) | Fall | Erwartung |
|---|---|---|---|
| D01 | Doppel von `ruleId` liest den Wert | `ModelDuplicateReadingTest` | Doppel und weiterer Verstoß der Regel |
| D02 | Doppel geschützter Attribute liest den Schlüssel | dito | Doppel und Verstoß von `onDenied` |
| D03 | Doppel von `caseId` liest den Wert | dito | Doppel und weiterer Verstoß des Prüffalls |
| D04 | Doppel in Objekten, Identitäten, Beziehungen der Ausgangslage | dito | Doppel und weiterer Verstoß des Eintrags |
| R33 | Bedingung unter `target` liest `resource` nicht | `ModelRuleReadingTest` | unzulässige Funktion neben unbekanntem Typ |
| R34 | `path` der Regel liest `resource`, nicht `actions` | dito | Verstoß in `path` (Schritt, `TENANT`) neben Aktion |
| R35 | `target` mit `path` falscher Art ist nicht leer | dito | allein `target.path` |
| R36 | Knoten mit Verstoß an sich nimmt den Teilen darunter den Typ nicht | dito, `PolicyExpressionPartsTest` | unbekanntes Feld, falsche Argumentzahl |

Die Fälle zu den Lese-Regeln tragen `@spec` der Festlegung auf der Klasse (`SPEC-545` Anm. 12); ein Tag mit
Kriterium von [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) steht an keinem,
weil kein Fall genau ein Kriterium prüft.

**Benannt statt gebaut (I-2):** Der dritte Schlüssel der Ordnung nach Nr. 10 c) (`code`) hat keinen Fall. Der Compiler
stellt `POLICY_RELATION_TARGET_MISSING` und `RULE_PACKAGE_REJECTED` nie an denselben Feldpfad derselben Regel, und die
Stelle liegt außerhalb des Diffs.

**Ergebnis der Proben** (Wegwerfbaum, `:blf-policy:test` und, wo `RulePackage.kt` berührt war, `:blf-model-tests:test`;
rot heißt: mindestens ein Fall der genannten Klasse ist rot geworden):

| Probe | Ergebnis |
|---|---|
| `ruleTarget` ohne Wert von `resource` oder `actions` prüft nichts (Stand vor N-1) | rot `ModelRuleReadingTest` (R07, R15) |
| `typeId` unter `target` ohne Wert von `resource` gemeldet; `possible` liest `relationTypes` nicht; Eintrag von `relationTypes` liest `resource` nicht; `candidates` liest `type` nicht | rot (`ModelRuleReadingTest`, `ModelViolationReportTest`, `ModelPackageReadTest`) |
| `checkEmpty` liest `resource` nicht; leeres `target` liest `effect` nicht, mit und ohne Wert in `complete` | rot (R12, R13, `ein leeres Ziel ohne Wert des Effekts …`) |
| `relationTypes` hat Wert ohne `actions`; Einträge von `attributes`, `relationTypes` entfallen ohne `actions` | rot (`Eintraege lesen actions nicht …`) |
| `attributes` / `relationTypes` / `rulePath` hat Wert ohne `resource` oder `actions` (`A1`, `A2`, `R2`, `P1`) | grün, gleichwertig: kein Leser außer der fertigen Regel, die ohne die Felder entfällt |
| `process` liest `actions`, `permission`, `path`, `target.path`, `target.condition`, `condition` nicht (je einzeln) | rot (`process liest jedes seiner sechs Felder`) |
| `process` liest den Typ von `resource` nicht (`X1`) | grün, gleichwertig: eine Regel mit `TENANT` hat keine Aktion aus `process`, ihre Aktionen haben keinen Wert |
| fehlendes `target` liest `resource`, `actions`, `effect` nicht | rot (R09 bis R11, `ModelViolationReportTest`) |
| `complete` ohne `path` oder `condition` von `target` (`T5`, `T6`) | grün, gleichwertig: das Feld mit Verstoß hat durch `violations.value` keinen Wert |
| `complete` ohne `possible` (`T4`) und `ruleTarget` liest nur `resource` (`N1b`) | grün, gleichwertig: `target` ohne diese Werte ist nur im Ergebnis der fertigen Regel sichtbar |
| Typprüfung der Teile entfällt; nur der erste Teil; Bedingung nicht boolesch ungemeldet | rot (R20, R30, `alle Teile neben …`, `ModelPackageReadTest`) |
| `partsBelow` ohne Rekursion; unter unbekannter Funktion; ohne ganzen Ausdruck | rot (`PolicyExpressionPartsTest`, `RightsChangeGuardTest`) |
| Tiefengrenze in `partsBelow` | entfällt: das Lesen des Teilbaums prüft sie selbst, die eigene Prüfung war überzählig und ist entfernt |
| Prüffall: Ende, `targetRef`, `targetId` ohne Wert von `relationTypeId` oder `kind` (`relationId`, `kind`, `objects` je einzeln) | rot (`ModelCaseReadingTest`, `ModelCaseReadTest`) |
| Prüffall: ein Ende liest das andere (B, `sourceId`, `targetId`) | rot (`die Enden einer Beziehung lesen einander nicht`) |
| Nacharbeit: `target.condition` entfällt ohne `resource` (U1); `path` der Regel entfällt ohne `actions` (V3, mit `TENANT`-Fall) | rot (R33, R34) |
| Nacharbeit: Doppel von `protectedAttributes`, `ruleId`, `caseId`, Listen der Ausgangslage und Beziehungen verlangt einen Eintrag ohne anderen Verstoß (U2, U3, U6, U9, U9b) | rot (D01 bis D04) |
| Nacharbeit: `target` mit `path` falscher Art gilt als leer (U7) | rot (R35) |
| Nacharbeit: `partsBelow` liefert nichts unter Knoten mit unbekanntem Feld oder falscher Argumentzahl (U4, U8) | rot (R36, `PolicyExpressionPartsTest`) |
| Prüffall: Bedingung `source`/`target`/`targetId`/`objectId`/`type` (`L328`, `L358`, `L385`, `L432`, `L433`) einzeln entfernt | grün, gleichwertig: der Wert entsteht nur mit dem Leser und die Meldung am selben Pfad bleibt eine; die übrigen vom Compiler gehalten |


## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): slice-363 liegt in `done/`, und kein Slice, der `blf-policy` ändert, liegt in
`in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `open` (blockiert): Die Lesart zu V-3 verlangt eine Änderung über (4) hinaus, etwa an `SPEC-384`
  oder am Lastenheft; dann wartet der Slice auf die Entscheidung.
- `in-progress` → `next` (zu groß): Die Satztabelle ergibt mehr Lese-Regeln ohne Fall, als ein Lauf belegt; dann
  trennt der Planner Regel und Prüffall.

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

- Die Lesart zu V-3 ändert die Erwartung bestehender Fälle aus slice-363 (K2, K4, „jede Lese-Regel …“). Ausgang:
  **eingetreten**, im Slice behoben: Allein der Fall „target liest resource“ änderte seine Erwartung (`role` statt
  `nope`), er steht in §3 unter „Fälle mit geänderter Erwartung“; K2, K4 und die übrigen behielten sie. Kein Rest.
- N-2 trägt [slice-362](../done/slice-362-struktur-der-prueffaelle-festlegen.md) mit der Zelle D7 und der Probe C42c,
  die
  Gegenrichtung der Doppel mit D8 bis D10. Ausgang: **entfallen** — §1 und §2 sind abgeglichen, die Erwartung der Fälle
  ändert sich nicht.
- Die Fälle beider Richtungen vervielfachen die Fälle von `ModelViolationReportTest`; die Komplexitätsschwelle von
  `solid-check` kann Helfer verlangen. Ausgang: **eingetreten**, im Slice behoben: `08b3dc2c0` zerlegte Fälle und das
  Ziel-Lesen unter die Schwellen; `make gates` ist grün, kein Rest.
- Der Fall „Gegenseite ohne die Eingabe, die sie freistellen soll“ am Prüffall (F-5, V-1): `identityId` ohne Wert von
  `issuer` (N4), `call` ohne Wert von `caseId` (N6), `assignedTo` nur mit Wert von `permissions` (M4) haben keinen
  Fall. Ausgang: **weiter offen**, Träger
  [slice-433](../in-progress/slice-433-nachbarfelder-der-lese-regeln-des-modellberichts-belegen.md) (fünfter Stand
  „mit Wert, liest, und frei“ in `assertReadings`, vollständig für Regeln und Prüffall).
- Nr. 10 c): `ModelContentError.fieldPath` bleibt nullbar (F-4). Ausgang: **akzeptiert** vom Architect (§3 „Feldpfad“):
  Die Zusage steht in der Spezifikation, der Typ ändert die Signatur des Ports und gewinnt nichts, das kein Fall hält.
- Der dritte Schlüssel der Ordnung (`code`) hat keinen Fall (I-2, V-4). Ausgang: **entfallen** als Risiko des Slices:
  Der Compiler stellt beide Codes nie an denselben Feldpfad derselben Regel, und die Stelle liegt außerhalb des Diffs
  (§3 „Benannt statt gebaut“); die Grenze bleibt dort genannt.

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

- **Was hat funktioniert:** Die Lesart zu V-3 und der Feldpfad standen vor den Fällen in Spezifikation und Historie,
  kein
  Fall hielt eine ungewählte Lesart. Die Matrix aus Zustandsraum, Zellen und Satztabelle vor dem ersten Fall und der
  Helfer `assertReadings`, der die ganze Liste vergleicht, machten die Mutationen je Lese-Regel in beiden Richtungen
  rot; die Mutationen M1 bis M3 der Verifikation aus fremden Klassen waren rot.
- **Was ging anders als geplant:** Der Implementer fand N-3 (der Leser einer Bedingung endete mit einem Verstoß der Form
  vor der Typprüfung) und behob ihn mit N-1. Das Review fand F-1 bis F-3, alle Gegenseiten einer Lese-Regel (Ziel-
  Bedingung, `path` einer Regel, Teile unter einem Knoten), die Nachschau F-5 und die Verifikation V-1 dieselbe Klasse
  am
  Prüffall. Die Matrix führte je Lese-Regel den Stand „ohne Wert, liest nicht“, nie die Nachbarbeziehung „mit Wert,
  liest, neben einem Verstoß am Nachbarfeld“; die Entscheidung nach der Nachschau: der Rest wird Folge-Slice.
- **Doku-Update:** `SPEC-387` Nr. 9 b) (4) (Lesart „bekannt“ gegen „passt“) und Nr. 10 c) (Feldpfad als Zusage jeder
  Umsetzung), je mit einer Zeile in der Historie; `docs/user/autorisierung-einrichten.md` nennt den Wert eines Felds
  nach
  entfallener Prüfung und die Regel unter einem Knoten mit unbekannter Funktion (V-2 der Herkunft).
- **Review:** [Review](../../../reviews/2026-12-13-slice-411-review.md) mit einer Nachschau.
  - F-1 bis F-3 (MEDIUM): behoben mit Fällen R33 bis R36 und D01 bis D04, Mutationen U1 bis U9 rot.
  - F-4 (Spezifikation, Feldpfad): vom Architect entschieden, `52ba12a20`; der nullbare Typ `fieldPath?` bleibt als
    akzeptierter Rest (§6).
  - I-1 und I-2 (INFO): geschlossen; I-2, der Schlüssel `code`, ist Grenze in §3.
  - F-5 (MEDIUM, nicht blockierend nach der einen Nachschau): Träger
    [slice-433](../in-progress/slice-433-nachbarfelder-der-lese-regeln-des-modellberichts-belegen.md).
- **Verifikation:** [Verifikation](../../../reviews/2026-12-13-slice-411-verifikation.md), die Liefer-Punkte der DoD
  erfüllt, nichts blockiert.
  - V-1 (MEDIUM, nicht blockierend): erweitert F-5 um M4; Träger slice-433 (fünfter Stand für Regeln und Prüffall).
  - V-2 (LOW): an dieser Closure behoben, Satztabelle und Datei-Tabelle in §3 führen R33 bis R36 und D01 bis D04 und
    `ModelDuplicateReadingTest`.
  - V-3 (INFO): „Teile daneben“ in (4) und der Nutzerdoku enger als der Code, kein Verstoß; V-4 (INFO): der Schlüssel
    `code` ohne Fall, wie I-2. Beide ohne Träger, weil keine Zusage fehlt.
- **Benannt statt gebaut, mit Träger:** Fälle der Gegenseite am Prüffall und an den Regeln in slice-433; der Code der
  Abweisung durch `RulePackageCatalog` in slice-361; Aktionen in slice-365; Doppel innerhalb eines Eintrags in
  slice-415.
- **Belege mit Commit:** Ein `git merge main` auf `19718a972`, `1e03f84e7`, ohne Konflikt; der Merge bringt Pläne,
  `harness/sensors/e2e-report.md` und Code außerhalb von `blf-model` und `blf-policy`. Kein Auslöser nach `SPEC-542`
  Anm. 10 Nr. 7: Der Diff gegen `main` berührt nichts unter `referenzanwendung/`, kein E2E-Skript und nicht den Rahmen
  nach
  `SPEC-513` Anm. 6; die E2E-Targets laufen nicht. Läufe nach dem Merge, nacheinander, je mit `systemd-run`-Deckel:
  - `make stempel-check` (8G): schrieb die ungültigen Stempel von `make test` neu und nannte drei Integrationseinheiten
    ohne gültigen Stempel (`blf-archive-postgresql`, `blf-persistence-postgresql`, `open-iam-connector-keycloak`).
  - `make contract-test` (8G): Exit 0, 556 Fälle `PASS`.
  - `make integration-test` (8G): Exit 0, 5 Einheiten `PASS`.
  - `make stempel-check` (8G) danach: Exit 0, „Selbstprobe und Stempel gueltig“, keine Einheit ohne gültigen Stempel.
  - `make gates` (12G) auf dem Stand nach dem Move: Nachweis `gates-passed.head` am Kopf des Zweigs.
- **Lerneintrag (benannte Lücke im Zustandsraum, geschärfte Regel in slice-433):** Die Klasse „Gegenseite einer
  Lese-Regel
  ohne die Eingabe, die sie freistellen soll“ kam in Nachrunden wieder (F-1 bis F-3, dann F-5, V-1 und M4), weil die
  Matrix je Lese-Regel nur „ohne Wert, liest nicht“ führte, nicht jede Nachbarbeziehung. Für jede Regel „ein Feld liest
  ein anderes“ nennt der Zustandsraum künftig einen fünften Stand „mit Wert, liest, und frei“ (die lesende Prüfung läuft
  neben einem Verstoß an einem Nachbarfeld, das sie nicht liest). Die Regel ist benannt, noch nicht verkörpert: Träger
  slice-433, dessen Closure sie in `.claude/agents/planner.md` „In diesem Repo“ aufnimmt, wenn der Stand
  trägt.
- **Beobachtungs-Register:**
  - neu `BEO-ALL/leser-laesst-mehr-entfallen-als-die-lese-regel-nennt`
    ([Eintrag](../observations/BEO-ALL/leser-laesst-mehr-entfallen-als-die-lese-regel-nennt/observation.md)), Belege
    `evidence/slice-363.md` (N-1) und `evidence/slice-411.md` (N-3); zwei Belege, unter der Schwelle. N-1 zählt für
    slice-363 schon in `BEO-ALL/korrektur-erzeugt-neue-luecke`; dort ist es die Korrektur, hier der Leser.
    `BEO-ALL/festlegung-folgt-dem-code-ohne-lesung` passt nicht: Der Plan führte keine Festlegung als „folgt dem Code“.
  - `evidence/slice-411.md` ergänzt in
    [`BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder`](../observations/BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder/observation.md)
    (F-1 bis F-3, F-5, V-1),
    [`BEO-ALL/tragende-stelle-ohne-fall`](../observations/BEO-ALL/tragende-stelle-ohne-fall/observation.md)
    (U1, U4, U8, N4, N6, M4) und
    [`BEO-ALL/plan-tabelle-neben-dem-code`](../observations/BEO-ALL/plan-tabelle-neben-dem-code/observation.md)
    (V-2). `BEO-ALL/praezisierung-laesst-lesart-offen` bekommt keinen Beleg: Die Lesart stand vor den Fällen fest.
  Die drei Einträge sind schon verkörpert und über der Schwelle; kein Lese-Schritt fällt an.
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

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-13 gesichtet. Treffer:
`BEO-ALL/tragende-stelle-ohne-fall` (verkörpert) — jede Lese-Regel einzeln mutieren;
`BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder` — Matrix aller Stände vor dem ersten Fall;
`BEO-ALL/praezisierung-laesst-lesart-offen` — Lesart vor den Fällen festlegen.

Alle berührten Sub-Areas GF.

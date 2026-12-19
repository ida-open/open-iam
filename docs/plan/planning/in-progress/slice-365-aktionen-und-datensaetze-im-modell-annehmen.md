# Slice slice-365: Aktionen, Datensätze und Doppel eines Prüffalls im Modell annehmen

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
[LH-FA-47](../../../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte) c) ·
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md).

**Berührte Spec-Stellen:** `SPEC-383` mit Tabelle (`causes.*`, `organisation.*`), Nr. 2 a) und b) · `SPEC-384` Nr. 1,
Nr. 2 d) und e), Nr. 3, Nr. 4 a), b) und e) (5) · `SPEC-385` Nr. 2 · `SPEC-387` Nr. 9 b) (1) und (4) · `SPEC-460`
Nr. 3 d) · `SPEC-994` Nr. 4 und Nr. 11 (`CNF-08`) · `SPEC-341` Nr. 10 b) · `SPEC-344` (`IDN-E2E-053`).

**Verantwortlich:** Claude (Implementer), Zweig slice-365

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Modell nimmt jede Aktion nach `SPEC-383` an, die zur Ressource passt, auch `calculated.value.*` und
`pseudonym.query` nach `SPEC-384` Nr. 2 e), die Ressource `{ recordKind }` einer Regel und `records` der
Ausgangslage mit `fields` und `links` nach Nr. 4 b); die Auswertung entscheidet über sie. Der Leser der Prüffälle
folgt dem Satz zu Doppeln innerhalb eines Eintrags (`SPEC-384` Nr. 4 e) (5), `SPEC-387` Nr. 9 b) (4)): Die sieben dort
genannten Listen sind Mengen, ein zweites gleiches Element ist ein Verstoß mit dem Feldpfad des späteren, und gleiche
Elemente im Wert eines `LIST`-Attributs bleiben zulässig (Festlegung F41 in
[slice-415](../done/slice-415-doppel-innerhalb-eines-eintrags-eines-prueffalls-festlegen.md) §1).

**Übernimmt:** [slice-415](../done/slice-415-doppel-innerhalb-eines-eintrags-eines-prueffalls-festlegen.md) —
Zusammenlegung vom 2026-12-19 bei der Einsortierung nach
[slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md) (Eingang: der
[Einordnungsbericht](../../../reviews/2026-12-19-slice-558-einordnung-wave-004.md)): Beide ändern `ModelCaseReader` und
`ModelCaseReadTest`; zusammen berühren sie acht Dateien in `blf-policy` (Messung in §3).

Abweichung aus [slice-343](../done/wave-011-testabdeckung/slice-343-lesen-von-modellpaket-und-prueffaellen-belegen.md)
§6 (Verifikation
A-2): Der Code nimmt nur `object.*`, `attribute.*`, `relation.*`, `schema.read`, `rulepackage.*` und
`policy.model.simulate` an, kein `recordKind` und keine `records`. Die Mutationen C05 und C44 in slice-343 §3 blieben
grün. Der Slice gleicht den Code an; die Spezifikation bleibt.

**Übernommen aus [slice-362](../done/slice-362-struktur-der-prueffaelle-festlegen.md)** (Review F-1):
`SPEC-384` Nr. 4 e) (2) und (3) legen für die Ressource `RECORD` eines Prüffalls nichts fest, und (3) lässt offen, ob
eine Aktion, deren Ressource in `SPEC-383` ein Objekt einer bestimmten Art ist (`O` Identität, Rolle, Einheit, Angebot,
Auftrag), allein an einem Typ dieser Art passt. Festgelegt (slice-558 §3, F31 bis F33, 2026-12-18) in
`SPEC-383` (Passung), `SPEC-384` Nr. 4 d) und e) (2), (3), (5) und `SPEC-387` Nr. 9 b) (4): `RECORD` führt
`recordKind` und `recordId`, keines von `typeId`, `objectId`, `proposed`, `proposedRelations` und in der Anfrage
`attributeId`, `relationTypeId`, `targetRef`; zu ihr passt allein `R(art)` mit `art` gleich `recordKind`; `O` passt
bei jedem Typ. `fields` und `links` eines Datensatzes führen allein die Felder seiner Art nach `SPEC-383` Nr. 2,
ein fehlendes hat keinen Wert, und die Kennungen in `links` verweisen nach `SPEC-384` Nr. 4 d) auf geführte
Identitäten, Rollen und Objekte (`SPEC-384` Nr. 4 b)). Der Leser folgt, je Glied ein Fall mit roter
Mutation (Erwartung und Mutation je Frage in der Tabelle „Festlegungen Policy/Modell/IAM“).

**Bündelung:** Aktionen und Datensätze gehören zusammen: Eine Regel über `{ recordKind }` braucht die Aktionen dieser
Datensätze, und ein Prüffall zu ihr braucht `records` in der Ausgangslage. Aus demselben Punkt „Profil des Modells“ in
slice-343 §6 trägt [slice-364](../done/slice-364-ausdruecke-und-werte-des-modells-angleichen.md) den Ausdruck.

**Gleichlauf mit dem Änderungsvergleich:** Der Wächter gegen Änderungen zu eigenen Gunsten wertet Bedingungen in
`MutationConditionReader` aus;
[slice-391](../done/slice-391-auswertung-der-bedingungen-im-aenderungsvergleich-angleichen.md) legt in seiner
Frage 1 fest, ob dieser die Auswertung aus `ModelEvaluation` mitbenutzt. Mitbenutzt: Jede Änderung dieses Slice an der
Auswertung wirkt auch im Wächter, die Fälle von slice-391 laufen mit, und ein roter ist eine Plan-Änderung. Nicht
mitbenutzt: Dieser Slice gleicht `MutationConditionReader` im selben Diff an, mit einem Fall je geänderter Zelle durch
`RightsChangeGuard.check`. Betroffen sind die Felder eines Datensatzes als `resource.<field>`, die der Vergleich für
einen Datensatz `x` liest (`SPEC-386` Nr. 4).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Operatoren und Typen im Ausdruck —
  [slice-364](../done/slice-364-ausdruecke-und-werte-des-modells-angleichen.md).
- Keine Struktur der Prüffälle über Nr. 4 b) und die Ressource `RECORD` (oben) hinaus —
  [slice-362](../done/slice-362-struktur-der-prueffaelle-festlegen.md).
- Kein Weg, auf dem die Anwendungsfälle die Aktionen fragen — der Slice belegt, dass das Modell sie annimmt und
  auswertet; wer sie fragt, legen die Anwendungsfälle fest.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Lesen: `ModelPackageReader` nimmt jede Aktion nach `SPEC-383` an, die zur Ressource passt, und die Ressource
      `{ recordKind }`; `ModelCaseReader` liest `records` mit `fields` und `links`; je Aktion und Ressourcenart ein Fall
      zu [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) mit Gegenfall unpassender Ressource.
      Doppel: je der sieben Listen aus §1 ein Fall mit Verstoß und Feldpfad und ein Fall mit gleichen Elementen im Wert
      eines `LIST`-Attributs ohne Verstoß; je Glied eine rote Mutation in einem eigenen Arbeitsbaum (`AGENTS.md` §6).
- [x] Auswertung: Regeln über Datensätze entscheiden nach `SPEC-385`; Prüffälle mit `records` und `links` mit
      `ALLOW` und `DENY` über `checkCandidate`; die Proben C05 und C44 aus slice-343 §3 werden rot; jedes Glied einzeln
      mutiert in einem eigenen Arbeitsbaum (`AGENTS.md` §6).
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [x] `make gates` grün; ändert sich ein Auslöser, fährt die Closure die bestehenden E2E-Targets nach
      [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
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
| `blf/core/blf-policy/src/main/kotlin/io/github/pt9912/openiam/blf/policy/ModelActions.kt` | create | Aktionen nach `SPEC-383` mit ihrer Ressource und Passung zur Ressource einer Regel |
| `blf/core/blf-policy/src/main/kotlin/io/github/pt9912/openiam/blf/policy/ModelPackageReader.kt` | update | Aktionen über `ModelActions`, Ressource `{ recordKind }`, `attributes` je Aktion |
| `blf/core/blf-policy/src/main/kotlin/io/github/pt9912/openiam/blf/policy/ModelCaseReader.kt` | update | `records` mit `fields` und `links`; jedes Doppel in den sieben Listen abweisen, statt zusammenzulegen |
| `blf/core/blf-policy/src/main/kotlin/io/github/pt9912/openiam/blf/policy/ModelCaseRecords.kt` | create | Eintrag von `records`: Felder je Art, Verweise in `links`, `reviewers` als Menge |
| `blf/core/blf-policy/src/main/kotlin/io/github/pt9912/openiam/blf/policy/ModelEvaluation.kt` | update | Entscheidung über Datensätze nach `SPEC-385`; `resource.<field>` liest `fields` der Anfrage |
| `blf/core/blf-policy/src/main/kotlin/io/github/pt9912/openiam/blf/policy/RecordFields.kt` | create | Felder je Datensatzart mit Typ, Textform und Konstanten (`SPEC-383` Nr. 2 a)) |
| `blf/core/blf-policy/src/test/kotlin/io/github/pt9912/openiam/blf/policy/ModelActionsTest.kt` | create | jede Aktion an jeder Ressource von Regel und Anfrage |
| `blf/core/blf-policy/src/test/kotlin/io/github/pt9912/openiam/blf/policy/ModelCaseReadTest.kt` | update | KDoc des Aktionsfalls verweist auf `ModelActionsTest` |
| `blf/core/blf-policy/src/test/kotlin/io/github/pt9912/openiam/blf/policy/ModelCaseRecordsTest.kt` | create | `records`, Ressource `RECORD`, Prüffälle über Datensätze |
| `blf/core/blf-policy/src/test/kotlin/io/github/pt9912/openiam/blf/policy/ModelCaseSetsTest.kt` | create | die sieben Listen als Mengen, `LIST`-Wert ausgenommen |
| `blf/core/blf-policy/src/test/kotlin/io/github/pt9912/openiam/blf/policy/ModelDecisionTest.kt` | update | Regel `{ recordKind }` gegen Datensätze gleicher und anderer Art, Objekt und Mandant |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |
| `spec/specification.md` | update | Festlegungen G1 bis G5 und Review S-1, S-2, N-1 bis N-3, Verifikation V-3: Stellen im Kopf |
| `docs/user/autorisierung-einrichten.md` | update | Ressource `{ recordKind }`, Felder der Datensätze, `records` und Doppel im Prüffall (Verifikation V-2) |
| `docs/plan/planning/open/slice-308-sammlungs-regelausdruecke-anbinden.md` | update | Träger der Form von `name` und der zwei G1-Zellen (G5, N-1) |
| `docs/plan/planning/open/slice-461-organisationsport-mit-zaehlern-anbinden.md` | update | Träger von `SPEC-341` Nr. 10 b) und `IDN-E2E-053` (S-2, N-2, V-3) |
| `docs/plan/planning/open/slice-562-bestaetigung-von-staenden-mit-unbekannten-urhebern-bauen.md` | update | Träger von `CNF-08` (S-1) |
| `docs/reviews/2026-12-19-slice-365-review.md` | create | Review mit Nachschau |
| `docs/reviews/2026-12-19-slice-365-verifikation.md` | create | Verifikation |

- Beim Start misst der Lauf, welche Teile die Auswertung schon trägt; §3 nennt sie, bevor Code entsteht.
- Umfang der Zusammenlegung (2026-12-19): acht Dateien, 109 Fälle im Bestand; gemessen mit

  ```bash
  git ls-files blf/core/blf-policy | grep -cE '/(ModelCaseReader|ModelEvaluation|ModelPackageReader|MutationCondition)\.kt$|/(ModelCaseReadTest|ModelDecisionTest|ModelPackageReadTest|MutationConditionReaderTest)\.kt$'
  ```

- Vor dem ersten Fall nennt §3 die Matrix der Stände (Aktion × Ressourcenart × passend · unpassend; Liste × einfach ·
  doppelt · im Wert eines `LIST`-Attributs) mit Erwartung und Mutation je Zelle und die Satztabelle der Stellen im Kopf.
### Messung beim Start (Implementer, 2026-12-19)

- Der Befehl oben zählt acht Dateien; die vier Testklassen führen 109 Fälle (`ModelCaseReadTest` 27,
  `ModelDecisionTest` 33, `ModelPackageReadTest` 34, `MutationConditionReaderTest` 15).
- Aktionen: `ModelPackageReader` nimmt allein `object.*`, `attribute.*`, `relation.*`, `schema.read`, `rulepackage.*`
  und `policy.model.simulate` (`OBJECT_ACTIONS`, `TENANT_ACTIONS`); `ModelCaseReader.checkAction` prüft gegen dieselben
  Mengen. Die Ressource einer Regel ist `TENANT` oder `{ typeId }`; `{ recordKind }` ist ein unbekanntes Feld.
- Datensätze: `ModelCaseReader.state` weist jede nicht leere Liste `records` ab, `kindAndType` die Art `RECORD`.
- Auswertung: `ModelRules.matchesResource` kennt `TENANT` und den Typ; `Resource` aus `blf-api` trägt `recordKind`,
  `recordId`, `fields` und `links` schon. Eine Regel ohne `path` und ohne `resource.*` entscheidet über jede Ressource
  mit derselben Auswertung; für Datensätze fehlt allein die Passung.
- Doppel: `permissions` einer Rolle weist ein Doppel ab; `assignedTo`, `systemRoles` und `permissions` von `call`
  legen zusammen (`toSet`), `owners` und `proposedRelations` vergleichen nichts, `reviewers` gibt es nicht.
- Modelle im Repo mit Prüffällen, die ein Doppel tragen (Risiko 2 in §6): Gesucht in allen Dateien mit `testCases`
  außerhalb von `build/`; Treffer allein die Testquellen von `blf-policy`, keine Doppel in den sieben Listen.
- Gleichlauf (§1): [slice-391](../done/slice-391-auswertung-der-bedingungen-im-aenderungsvergleich-angleichen.md)
  hat die Auswertung über `ExpressionValues` geteilt (mitbenutzt). `resource.<field>` eines Datensatzes (G1 unten)
  wertet die geteilte Auswertung; die Fälle von slice-391 laufen mit, ein roter ist eine Plan-Änderung. Der Wächter
  vergleicht keinen Datensatz `x`: `ModelRightsChangeGuard.check` weist jede Änderung mit `records` mit
  `POLICY_UNAVAILABLE` ab. Akzeptiertes Negativ für diesen Slice: Der Weg ist geschlossen, kein Vorteil geht durch;
  den Vergleich über Datensätze baut, wer die Anwendungsfälle mit `records` baut (`wave-005-iam`, §1 „Ausdrücklich
  NICHT“). `MutationCondition.kt` und `MutationConditionReaderTest.kt` bleiben deshalb unverändert.

### Satztabelle der Stellen im Kopf

| Stelle | Satz | gebaut in | Fall |
|---|---|---|---|
| `SPEC-383` | Menge der Aktionen, Passung `O` (jeder Typ), `R(art)`, `T`; `tenant.manage` in keinem Modell eines Mandanten | `ModelActions.kt` | `ModelActionsTest` |
| `SPEC-384` Nr. 1, Nr. 3 | `resource: { recordKind }`; Aktion außerhalb von `SPEC-383` oder unpassend | `ModelPackageReader.ruleResource`, `actions` | `ModelActionsTest` |
| `SPEC-384` Nr. 2 e) | `attributes` bei `attribute.*`, `calculated.value.*`, `pseudonym.query` | `ModelPackageReader.attributes` | `ModelActionsTest` |
| `SPEC-384` Nr. 4 b) | Felder von `fields` und `links` je Art, `requestedRole` neben `requestedTarget`, `offerId`, `relationTypeId`, Verweise | `ModelCaseRecords.kt` | `ModelCaseRecordsTest` |
| `SPEC-384` Nr. 4 d) | `recordKind` außerhalb `SPEC-383` Nr. 2, `recordId` ohne Eintrag, Verweis in `links` ohne Ziel | `ModelCaseRecords.kt`, `ModelCaseReader.resource` | `ModelCaseRecordsTest` |
| `SPEC-384` Nr. 4 e) (2) | Felder bei `RECORD` und bei den übrigen Arten | `ModelCaseReader.resource` | `ModelCaseRecordsTest` |
| `SPEC-384` Nr. 4 e) (3) | Aktion bei `RECORD`, `O` bei jedem Typ | `ModelCaseReader.checkAction` | `ModelActionsTest` |
| `SPEC-384` Nr. 4 e) (5) | Datensatz gleicher Art und Kennung; sieben Listen als Mengen; `LIST`-Wert ausgenommen | `ModelCaseReader`, `ModelCaseRecords.kt` | `ModelCaseSetsTest`, `ModelCaseRecordsTest` |
| `SPEC-387` Nr. 9 b) (4) | Leser von `recordKind`, `recordId`, `action`, `fields`, `links` und der Doppel | wie oben | `ModelCaseRecordsTest`, `ModelCaseSetsTest` |
| `SPEC-385` Nr. 1, Nr. 2 | Regel über Datensätze trifft bei gleicher Art; Entscheidung | `ModelEvaluation.matchesResource` | `ModelDecisionTest`, `ModelCaseRecordsTest` |
| `SPEC-383` Nr. 2 a), `SPEC-384` Nr. 2 d), Nr. 3, Nr. 4 a) | Typen der Felder; `resource.<field>` allein mit Feldern der Art; `fields` in Textform | `ModelPackageReader`, `ModelExpressionTypes`, `ModelCaseRecords.kt` | `ModelCaseRecordsTest`, `ModelDecisionTest` |
| `SPEC-383` Nr. 2 b), `SPEC-385` Nr. 2 | `fields` der Anfrage in die Auswertung; Wert außerhalb der Textform scheitert mit `POLICY_UNAVAILABLE` | `ModelEvaluation`, `ExpressionValues` | `ModelDecisionTest` |
| `SPEC-383` Tabelle (`organisation.read`, `causes.*`) | `organisation.read` bei `O` und `T`; `causes.*` `O` ohne Frage | `ModelActions.kt`, `ModelCaseReader.checkAction` | `ModelActionsTest` |
| `SPEC-387` Nr. 9 b) (1) | doppelter Datensatz nennt den Eintrag selbst | `ModelCaseRecords.kt` | `ModelCaseSetsTest` |

### Matrix der Stände

| Zelle | Erwartung (Stelle) | Mutation, die rot macht |
|---|---|---|
| Aktion × Regel `{ typeId }`, `{ recordKind }` je Art, `TENANT` × passend | kein Verstoß (`SPEC-383`, `SPEC-384` Nr. 3) | Aktion aus der Tabelle in `ModelActions` streichen |
| dieselbe Aktion × jede andere Ressource | Verstoß an `actions[i]` (`SPEC-384` Nr. 3) | Passung `R` ohne Vergleich der Art; `O` passt auch an `TENANT` |
| `tenant.manage` × jede Ressource | Verstoß (`SPEC-383` Nr. 1) | `tenant.manage` als `T` führen |
| Aktion × Anfrage `OBJECT` ohne Frage, mit `attributeId`, mit `relationTypeId`; `TENANT`; `RECORD` je Art; `pseudonym.query` bei `ALL_OF_TYPE` × passend · unpassend | kein Verstoß bzw. Verstoß an `action` (`SPEC-384` Nr. 4 e) (3)) | Klasse einer Aktion tauschen; `pseudonym.query` ohne `ALL_OF_TYPE` |
| `O`-Aktion an einem Objekt eines anderen Typs (`role.read` an `document`) | kein Verstoß (`SPEC-383`, F33) | Typprüfung je Art |
| `attributes` bei `calculated.value.*` und `pseudonym.query` · bei `object.read` | kein Verstoß · Verstoß (`SPEC-384` Nr. 2 e)) | Menge der Attributfragen auf `attribute.*` beschränken |
| `records` je Art mit erlaubten `fields` und `links` · fremdes Feld · `requestedRole` neben `requestedTarget`, `offerId`, `relationTypeId` | kein Verstoß · Verstoß am Feld (`SPEC-384` Nr. 4 b)) | Feldprüfung je Art entfernen; Prüfung des Nebeneinanders entfernen |
| Verweis in `links` (`beneficiary`, `requestedRole`, `requestedTarget`, `reviewers[].identityId`) geführt · nicht geführt | kein Verstoß · Verstoß am Feld (Nr. 4 d)) | Verweisprüfung entfernen; `requestedTarget` nur gegen `objects` |
| `recordKind` außerhalb Nr. 2 · `recordId` ohne Eintrag gleicher Art | Verstoß am Feld (Nr. 4 d)) | Art beim Verweis nicht vergleichen |
| Felder bei `RECORD` (`typeId`, `objectId`, `proposed`, `proposedRelations`, `attributeId`, `relationTypeId`, `targetRef`) und `recordKind`/`recordId` bei anderer Art | Verstoß am Feld (Nr. 4 e) (2)) | Prüfung je Feld entfernen |
| zweiter Datensatz gleicher Art und Kennung · gleiche Kennung anderer Art | Verstoß im späteren Eintrag · kein Verstoß (Nr. 4 e) (5)) | Art nicht vergleichen; Doppel nicht prüfen |
| je Liste der sieben × einfach · doppelt | kein Verstoß · Verstoß am späteren Element (Nr. 4 e) (5)) | Zusammenlegen statt Abweisen (`toSet`); Vergleich nur nach einem der Felder von `owners` bzw. `proposedRelations` |
| `LIST`-Attribut in `attributes` und `proposed` mit gleichen Elementen | kein Verstoß (Nr. 4 e) (5)) | Mengenprüfung auf Listenwerte ausdehnen |
| Regel `{ recordKind }` × Anfrage `RECORD` gleicher Art · anderer Art · Objekt | `ALLOW` · `DENY` · `DENY` (`SPEC-385` Nr. 1) | Vergleich der Art entfernen |
| Prüffälle mit `records` und `links`, `ALLOW` und `DENY` | Fälle bestehen (`SPEC-384` Nr. 4) | C05: `records` abweisen; C44: `RECORD` abweisen |
| G1: Regel `{ recordKind }` mit `resource.<field>` je Feld der Art · fremdes Feld (`resource.state` bei `ASSIGNMENT`) · `ENUM`-Feld gegen eine Konstante außerhalb seiner Werteliste bzw. ein `TEXT`-Literal | kein Verstoß · Verstoß am Knoten (`SPEC-384` Nr. 2 d), Nr. 3) · Verstoß am Knoten (`SPEC-460` Nr. 5) | Feldprüfung je Art entfernen; Feld als `TEXT` statt `ENUM` typisieren |
| G1: `fields` eines Prüffalls in Textform · `offerId` keine `UUID` in Kleinschreibung · `state` außerhalb der Konstanten der Art | kein Verstoß · Verstoß am Feld (`SPEC-384` Nr. 4 a), d)) | Wertprüfung von `fields` entfernen; Konstanten von `ACCESS_REQUEST` bei `CAMPAIGN` zulassen |
| G1: Prüffall mit Regel `{ recordKind: ACCESS_REQUEST }` und Bedingung über `resource.state` × gleicher Wert · anderer Wert · Feld fehlt | `ALLOW` · `DENY` · `DENY` (`SPEC-385` Nr. 4) | `fields` nicht in die Anfrage geben; fehlendes Feld als `true` werten |
| G1: Entscheidung mit Wert außerhalb der Textform in `fields` der Anfrage, den eine Erlaubnis liest, neben einer zutreffenden Erlaubnis | `FAILED` mit `POLICY_UNAVAILABLE` (`SPEC-383` Nr. 2 b), `SPEC-385` Nr. 2) | Wert als fehlend werten |
| G2: `organisation.read` × Regel `TENANT`, `{ typeId }`, Anfrage `TENANT`, `OBJECT` · `organisation.manage` × `TENANT` | kein Verstoß · Verstoß an `actions[i]` bzw. `action` (`SPEC-383`) | `organisation.read` allein `O`; `organisation.manage` auch `T` |
| G3: `causes.*` × `OBJECT` und `ALL_OF_TYPE` ohne Frage · mit `attributeId` · mit `relationTypeId` | kein Verstoß · Verstoß an `action` bzw. `request` (`SPEC-384` Nr. 4 e) (3), `SPEC-387` Nr. 9 b) (1)) | `causes.*` als `O` mit `attributeId` führen |
| G4: zweiter Datensatz gleicher Art und Kennung | Feldpfad genau `$.policyModel.testCases[i].state.records[1]` (`SPEC-387` Nr. 9 b) (1)) | Pfad auf `recordId` des späteren Eintrags |

- Mutationslauf (Implementer, 2026-12-19, Wegwerfkopie von Commit `09685593e`, `:blf-policy:test`): 29 Mutationen,
  jede rot. Je Zelle mindestens eine: Aktion gestrichen; `R` ohne Art (Regel und Anfrage); `O` an `TENANT`;
  `tenant.manage` als `T`; `pseudonym.query` ohne `ALL_OF_TYPE`; Attributfragen allein `attribute.*`; Feldprüfung je
  Art; Nebeneinander von `requestedRole`; Verweisprüfung; `requestedTarget` nur gegen `objects`; `recordId` ohne Art;
  `recordKind` bei anderer Art; `targetRef` bei `RECORD`; Doppel der `records` (ohne Prüfung, ohne Art); `toSet`;
  `owners` allein nach `issuer`; `proposedRelations` allein nach `relationTypeId` und ohne Leser-Regel; `reviewers`
  ohne Doppel; Mengenprüfung auf `LIST`-Werte; Vollständigkeit der `objects` nicht gelesen; Auswertung ohne Art, mit
  Mandantenregel auf Datensatz und `{ recordKind }` auf jede Ressource; C05 und C44; Regel `{ recordKind }` abweisen.
  Die Zelle „`O` an einem Objekt eines anderen Typs“ hat keine eigene Mutation: Keine Stelle prüft den Typ je Aktion,
  eine Typprüfung müsste erst gebaut werden; der Fall `OBJECT eines anderen Typs` in `ModelActionsTest` hält sie.
- Mutationslauf auf dem Endstand (Implementer, 2026-12-19, Wegwerfkopie von Commit `ef0eaa404`, `:blf-policy:test`):
  42 Mutationen, jede rot: die 29 des ersten Laufs mit den Ankern des Endstands (`ModelCaseReader.checkAction` prüft
  `in targets`, `ModelCaseReader.kt` und `ModelActions.kt`) und 13 neue: `organisation.read` allein `O`;
  `organisation.manage` auch `T`; `causes.*` als `O` mit `attributeId`; Feldprüfung je Art in der Bedingung; `state` als
  `TEXT`; Wertprüfung von `fields`; Konstanten von `ACCESS_REQUEST` bei `CAMPAIGN`; `fields` nicht in die Anfrage;
  fehlendes Feld mit Wert; Wert außerhalb der Textform als fehlend; Pfad des Doppels auf `recordId`;
  `only("recordKind")` der Regel-Ressource entfernt (Review F-1); Auswertung liest `fields` nicht.
- Grenze der Zellen G1 (gemeldet, nicht entschieden): Der Leser der Ausdrücke in `blf-model` nimmt als `name` eines
  `attr` allein `[a-z][a-z0-9_]{0,39}` und als Literal kein `ENUM`. `resource.offerId` und `resource.relationTypeId`
  sind damit in keiner Bedingung lesbar, und ein `ENUM`-Feld vergleicht sich allein mit sich selbst oder mit `exists`.
  Die Zellen „gleicher Wert · anderer Wert“ und „`ENUM` gegen eine Konstante außerhalb seiner Werteliste“ haben keinen
  Fall; die Fälle lesen `state` und `kind` mit `exists` bzw. mit sich selbst. Die Textform von `offerId` prüft der
  Prüffall-Leser (`fields`) und die Auswertung, sobald eine Regel das Feld liest.
- **Festlegung des Architect zur Grenze (G5, 2026-12-19):** Kein Widerspruch in der Spezifikation, der Leser ist enger
  als sie. `SPEC-460` Nr. 3 d) nennt die Form von `name` ausdrücklich: `attributeId` nach `SPEC-253` Nr. 2
  (`[a-z][A-Za-z0-9_]*`, höchstens 40 Zeichen), Felder der Datensätze unverändert (`offerId`), bei `principal` und
  `call` Namen mit Stufen (`principalId`, `proof.attestation.keyBound`); eine `ENUM`-Konstante ist ein Literal vom Typ
  `ENUM` (Nr. 4). Träger der Code-Folge ist [slice-308](../open/slice-308-sammlungs-regelausdruecke-anbinden.md) (§1
  und DoD dort). Klasse: Dieselbe Enge trifft Attribute mit Großbuchstaben (etwa `approvalRequired` aus `SPEC-253`
  Nr. 10), `principal.principalId`, `principal.principalType`, `principal.systemRoles`, jeden Pfad unter `call.proof`
  (`SPEC-547` Nr. 2) und `attributeId` einer Wirkung einer Regel; `typeId` und Relationskennungen haben schon die
  Form ihrer Stelle. Ein Umbenennen der Felder (`offer_id`) behöbe allein die Felder und wiche von `SPEC-383` Nr. 2,
  `Resource.fields` und `RecordState.fields` ab; es ist verworfen. Code-Folge in `blf-model` (`RulePackage.kt`): `name`
  eines `attr` nach der Form seiner Quelle, `attributeId` einer Wirkung nach `SPEC-253` Nr. 2, dazu das Literal `ENUM`;
  beides und die zwei wartenden Zellen von G1 als Fälle in `blf-policy` baut slice-308. Dieser Slice ändert
  `blf-model` nicht.

### Benannt statt gebaut

- Die eingebauten Schritte `reviewer`, `beneficiary`, `requestedRole`, `requestedTarget` und `roleOwner`
  (`SPEC-384` Nr. 2 c), `SPEC-385` Nr. 5 und Nr. 9) und damit `owners` und `dormant` eines Prüfers in der
  Auswertung: Träger `wave-005-iam` (Out-of-Scope von [wave-004-kern](../wave-004-kern.md) §6,
  [slice-073](../open/slice-073-ausgelieferte-policy-statt-fester-zuteilung.md) §1). Ein Weg an einer Regel
  `{ recordKind }` bleibt ein Verstoß am ersten Schritt; `links` werden gelesen und geprüft, entscheiden aber nichts.

### Festlegungen des Architect zu G1 bis G4 (2026-12-19)

Die Spezifikation ist nachgezogen; der Code folgt ihr. Klasse geprüft: In der Tabelle von `SPEC-383` nennt allein die
Zeile `organisation.*` in der Spalte „Anwendungsfall“ eine andere Ressource als in „Ressource“, und allein `causes.*`
nannte eine Ressource („Relationsart“), die kein `resource` einer Regel ist; Felder einer Art führt allein `SPEC-383`
Nr. 2, `links` liest allein `path`. Über die Tabelle hinaus (Review S-2): Von den Listen, die eine `O`-Aktion fragen,
legte allein `OrganisationPort.units` die Form nicht fest; sie fragt jetzt je Einheit mit Filter und Zählung allein
erlaubter Einheiten (`SPEC-341` Nr. 10 b), `IDN-E2E-053`), wie die Listen nach `SPEC-314` Nr. 8 e), der Neuberechnung,
der Provisionierungsaufträge und der unbestimmten Werte. Mandantenweit fragt allein die Liste ohne Vorgesetzte, die die
Tabelle mit `T` nennt (G2). Beide Lesungen baut
[slice-461](../open/slice-461-organisationsport-mit-zaehlern-anbinden.md) mit `IDN-E2E-053`. Die Ressource der
Bestätigung von Ständen prüft `CNF-08` (`SPEC-994` Nr. 11).

- **G1** (Code ändern): `SPEC-383` Nr. 2 a) nennt die Typen der Felder (`offerId` `UUID`, `relationTypeId` `TEXT`,
  `kind` und `state` `ENUM` mit den Konstanten des Datensatzes) und ihre Textform nach `SPEC-460` Nr. 4, in Prüffall,
  `Resource.fields` und `RecordState.fields` gleich. `SPEC-384` Nr. 2 d) lässt `resource.<field>` zu, Nr. 3 weist ein
  Feld außerhalb der Art ab, Nr. 4 a) prüft `fields` wie `attributes`. Nr. 2 b) und `SPEC-385` Nr. 2: Ein Wert
  außerhalb der Textform in einer Anfrage lässt die Regel mit `POLICY_UNAVAILABLE` scheitern. Die gebaute Annahme
  (Verstoß am Knoten, `fields` ungeprüft) weicht ab: Der Leser typisiert die Felder je Art, prüft die Werte, gibt
  `fields` in die Anfrage, und die Auswertung liest sie.
- **G2** (Code ändern): `organisation.read` passt zu `O` und zu `T` (Liste ohne Vorgesetzte), `organisation.manage`
  allein zu `O`. Gebaut ist allein `O`; `ModelActions` führt für `organisation.read` beide Ressourcen.
- **G3** (gebaut, festgeschrieben): `causes.*` fragt `O` ohne `attributeId` und `relationTypeId`: ein Objekt als
  `OBJECT`, eine Relationsart als `ALL_OF_TYPE` ihres Quelltyps, ein Mitglied als `ALL_OF_TYPE` seines `typeId`
  (`SPEC-383`, `SPEC-994` Nr. 4). Akzeptiertes Negativ: Ein Modell grenzt `causes.*` nicht je Attribut oder
  Relationsart ein, weil `attributes` und `relationTypes` allein an ihren Aktionen stehen (`SPEC-384` Nr. 2 e)); die
  Bestätigung verlangt ohnehin das Leserecht jeder gezeigten Datenart, zwei Personen und den Security Officer. Filter
  der Liste und Gegenstand von `approve` stehen in `SPEC-994` Nr. 4; der Port ist nicht gebaut und nicht Teil dieses
  Slice.
- **G4** (gebaut, festgeschrieben): Ein zweiter Datensatz mit gleichem `recordKind` und `recordId` nennt den Eintrag
  selbst (`….state.records[1]`, `SPEC-387` Nr. 9 b) (1)), wie `principals`, `objects` und `relations`. Der Fall prüft
  den genauen Feldpfad, nicht allein den späteren Eintrag.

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
[slice-391](../done/slice-391-auswertung-der-bedingungen-im-aenderungsvergleich-angleichen.md) liegt in `done/`,
weil seine Frage 1 festlegt, wo dieser Slice den Vergleich angleicht, und
[slice-362](../done/slice-362-struktur-der-prueffaelle-festlegen.md) liegt in `done/`. Kein Slice, der `blf-policy`
ändert, liegt in `in-progress/` (Ort: die Pläne in `in-progress/`).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Auswertung über Datensätze passt nicht in denselben
  Lauf wie das Lesen; dann trennt der Planner sie.
- `in-progress` → `open` (blockiert): Die Felder eines Datensatzes nach `SPEC-383` Nr. 2 tragen eine Art nicht, die
  eine Regel braucht.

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

- Neue Aktionen erweitern, was ein Modell erlauben kann; ein Fehler gewährt ein Recht. Jede Aktion braucht einen
  `DENY`-Fall.
- Eine Zusage, die ein Doppel abweist, kann Prüffälle ausgelieferter Modelle ungültig machen; der Plan sucht vor dem
  Code nach Modellen im Repo, die solche Fälle tragen (aus
  [slice-415](../done/slice-415-doppel-innerhalb-eines-eintrags-eines-prueffalls-festlegen.md) §6).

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

**Belege:** [Review mit Nachschau](../../../reviews/2026-12-19-slice-365-review.md) (Code `2b8c69b7e`, Spezifikation
`9ce1b09dd`, Nachschau `ea1b2abb1`), [Verifikation](../../../reviews/2026-12-19-slice-365-verifikation.md)
(`4ff8019af`, eigener Kontext, **BESTÄTIGT**). Eine weitere Nachschau gibt es nicht.

**Läufe:**

- `make gates` (Verifikation, Wegwerfkopie `4ff8019af`): Exit 0, 47 von 49 stempelbaren Einheiten übernommen,
  Stichprobe PASS, kein Stempel neu geschrieben. Nach `4ff8019af` ändern sich allein Spezifikation, Pläne, Nutzer-Doku
  und Register, kein Kotlin und kein Stempel.
- `make stempel-check` im selben Lauf nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel;
  `make integration-test` war nicht nötig ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- `make spec-abdeckung` (Verifikation, nach `make gates`): Exit 0, 0 Befunde, Matrix byte-gleich mit der committeten.
- E2E: kein Auslöser nach `SPEC-542` Anm. 10 Nr. 7. Der Diff gegen `main` liegt unter `blf/core/blf-policy/`,
  `docs/`, `spec/` und `stempel/`; er berührt nichts unter `referenzanwendung/`, nicht den Rahmen nach `SPEC-513`
  Anm. 6 Satz 3 und kein Skript eines E2E-Targets. Kein E2E-Target lief.
- `make gates` auf dem Stand, der nach `main` geht: grün auf dem Stand vor dem Merge; Exit und Commit stehen in der
  Zeile, die die Closure vor dem Merge hier nachträgt.
- `make docs-check` nach den Commits der Closure: Exit 0.

**Ausgang je Befund:**

| Befund | Ausgang |
|---|---|
| Review F-1 (HIGH, `{ recordKind }` ohne Feldprüfung) | behoben in `ef0eaa404`, zwei Fälle in `ModelActionsTest`; Mutation M1 der Verifikation rot |
| Review F-2 (LOW, Mutationsbeleg vor dem Umbau) | behoben: zweiter Mutationslauf auf `ef0eaa404` (§3, 42 Mutationen rot) |
| Review F-3, F-4 (INFO, KDoc überholt, Gegenfall mit zwei Größen) | behoben in `ef0eaa404` |
| Review F-5 (INFO, `links` ohne Beobachter) | entfallen: `links` entscheiden nichts („Benannt statt gebaut“), Träger der Schritte `wave-005-iam` |
| Review S-1 (MEDIUM, Zusage ohne Pflichtfall in `SPEC-994` Nr. 4) | behoben: `CNF-08` in `SPEC-994` Nr. 11 (`a41fe5dfa`); gebaut von [slice-562](../open/slice-562-bestaetigung-von-staenden-mit-unbekannten-urhebern-bauen.md) (Kopf und DoD dort) |
| Review S-2 (MEDIUM, `units` je Einheit oder mandantenweit) | behoben: `SPEC-341` Nr. 10 b) (`a41fe5dfa`); gebaut von [slice-461](../open/slice-461-organisationsport-mit-zaehlern-anbinden.md) (DoD dort) |
| Review S-3, Nachschau N-3 (LOW, Umbruch) | behoben in `a41fe5dfa` bzw. `4ff8019af` |
| Nachschau N-1 (MEDIUM, `$id` gegen `SPEC-460` Nr. 3 d)) | behoben in `4ff8019af`; der Fall mit `$id` steht in der DoD von [slice-308](../open/slice-308-sammlungs-regelausdruecke-anbinden.md) |
| Nachschau N-2 (MEDIUM, Liste ohne Vorgesetzte ohne unterscheidenden Fall) | behoben in `4ff8019af` (`IDN-E2E-053`, von der Verifikation nachgerechnet); gebaut von [slice-461](../open/slice-461-organisationsport-mit-zaehlern-anbinden.md) |
| Verifikation V-1 (MEDIUM, Kopf und Datei-Tabelle) | behoben mit der Closure: Kopf mit `SPEC-460`, `SPEC-994`, `SPEC-341`, `SPEC-344` und [LH-FA-47](../../../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte) c); §3 mit Spezifikation, Nutzer-Doku, den drei Plänen und den zwei Berichten |
| Verifikation V-2 (MEDIUM, Nutzer-Doku) | behoben mit der Closure in `docs/user/autorisierung-einrichten.md`: Ressource `{ recordKind }` mit Passung der Aktionen, `organisation.read` an Typ und `TENANT`, Felder der Datensätze mit Typ und Textform, Scheitern mit `POLICY_UNAVAILABLE`, `records` mit Feldern je Art und Verweisen, `RECORD` in der Anfrage, Doppel in den sieben Listen und `LIST`-Wert ausgenommen. Grenzen dort genannt: `offerId` und `relationTypeId` liest eine Bedingung nicht, `ENUM`-Literal fehlt (Träger [slice-308](../open/slice-308-sammlungs-regelausdruecke-anbinden.md)); Weg an `{ recordKind }` abgewiesen (Träger `wave-005-iam`) |
| Verifikation V-3 (MEDIUM, Principal ohne Leserecht in `IDN-E2E-053`) | behoben in `c1d7ef2e0`: `units` leer, `identitiesWithoutManager` und `DormancyPort.list` `ACCESS_DENIED`; DoD von [slice-461](../open/slice-461-organisationsport-mit-zaehlern-anbinden.md) nachgezogen. Der Commit liegt nach der Verifikation; sein Zweitlesen durch eine andere Rolle steht aus |
| Verifikation V-4 (INFO, Mutationsbelege außerhalb von `main`) | Ausgang am Merge: Geht der Zweig per Fast-Forward nach `main`, liegen `09685593e` und `ef0eaa404` dort; sonst nennt die Zeile des Merge-Laufs oben den Vorgänger auf `main` und die geänderten Dateien (`AGENTS.md` §6). Seit `ef0eaa404` ändert sich keine Kotlin-Datei |

**Risiken aus §6:**

- Neue Aktionen gewähren ein Recht: **entfallen.** `ModelActionsTest` prüft jede der 110 Aktionen an jeder Ressource
  von Regel und Anfrage mit Gegenfall; `ModelDecisionTest` hat `DENY` je anderer Art, Objekt und Mandant. Die
  Verifikation hat die Aktionen maschinell gegen `SPEC-383` abgeglichen.
- Abweisung von Doppeln macht Prüffälle ausgelieferter Modelle ungültig: **entfallen.** Die Messung beim Start fand in
  den Modellen im Repo keine Doppel in den sieben Listen; die Nutzer-Doku nennt die Abweisung.

- **Was hat funktioniert:** Die Matrix der Stände mit Mutation je Zelle trug die Fälle; 42 Mutationen auf dem Endstand
  waren rot, die Verifikation bestätigte sechs Stichproben. Die Fragen G1 bis G5 gingen vor dem Code an den Architect,
  der Code folgt der Spezifikation statt umgekehrt.
- **Was ging anders als geplant:** Die Festlegungen im Slice erzeugten drei Runden derselben Klassen: Zusage ohne
  Pflichtfall (S-1, N-2), Umbruch (S-3, N-3), zwei Stellen derselben Festlegung ohne Abgleich (N-1, V-3). Die
  Klassenprüfung zu G2 las allein die Tabelle von `SPEC-383`; `OrganisationPort.units` in `SPEC-341` fand erst das
  Review (S-2). Die Nutzer-Doku war bei der Verifikation noch nicht nachgezogen (V-2).
- **Steering-Loop-Eintrag:** `BEO-ALL/abgleich-ohne-vollstaendigkeit` erreicht mit diesem Slice 3× (slice-076,
  slice-120, slice-365) und geht in die Steering-Loop-Einträge der Closure von
  [wave-004-kern](../wave-004-kern.md). Vorschlag für die Regel: Eine Klassenprüfung über eine Festlegung sucht jede
  Stelle der Spezifikation, die die betroffene Kennung (Aktion, Liste, Feld) nennt, nicht allein die Tabelle, aus der
  die Frage kam, und §3 nennt die Suchform. Gezählt, nicht verkörpert.
- **Beobachtungs-Register (`../observations/`):** je `evidence/slice-365.md` ergänzt in
  `BEO-ALL/abgleich-ohne-vollstaendigkeit` (3×), `BEO-ALL/auslassung-ohne-benennung` (29×),
  `BEO-ALL/kopf-des-plans-hinter-diff-und-dod` (44×), `BEO-ALL/doku-nennt-festlegung-der-spezifikation-nicht` (10×),
  `BEO-ALL/beleg-und-gelaufener-stand-getrennt` (36×), `BEO-ALL/kommentar-beschreibt-nicht-den-code` (51×),
  `BEO-ALL/test-belegt-nicht-was-sein-name-sagt` (6×), `BEO-ALL/zusage-ohne-prueffall` (28×),
  `BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder` (26×), `BEO-ALL/korrektur-erzeugt-neue-luecke` (60×),
  `BEO-ALL/spec-commit-nach-dem-review` (27×); neu angelegt
  `BEO-ALL/zwei-stellen-derselben-festlegung-ohne-abgleich` (1×).
- **Folge-Slices (Träger mit übernommenem Satz):**
  [slice-308](../open/slice-308-sammlungs-regelausdruecke-anbinden.md) (Form von `name`, `$id`, `ENUM`-Literal, zwei
  G1-Zellen), [slice-461](../open/slice-461-organisationsport-mit-zaehlern-anbinden.md) (`units` je Einheit,
  `identitiesWithoutManager` mandantenweit, `IDN-E2E-053` mit drei Principals),
  [slice-562](../open/slice-562-bestaetigung-von-staenden-mit-unbekannten-urhebern-bauen.md) (`CNF-08`); die
  eingebauten Schritte an Datensätzen trägt `wave-005-iam` (§3 „Benannt statt gebaut“).
- **Validator:** n/a. Der Slice gleicht den Leser des Modells an die Spezifikation an; der Wert für Modellautoren
  steht in `docs/user/autorisierung-einrichten.md`.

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
`BEO-ALL/tragende-stelle-ohne-fall` (verkörpert) — jedes Glied einzeln mutieren.

Alle berührten Sub-Areas GF.

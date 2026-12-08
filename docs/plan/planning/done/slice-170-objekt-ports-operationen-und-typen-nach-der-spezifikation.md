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
am Driving Port festlegt**: `delete` entfernt die ausgehenden Relationen in derselben Transaktion (`SPEC-440` Nr. 2
f)), eingehende Referenzen weisen mit `OBJECT_REFERENCED` ab, `createRelation` mit fehlender Quelle weist mit
`OBJECT_NOT_FOUND` ab (Nr. 3). Was `RelationStore` und `ObjectStore` bei ausgehender Relation und fehlender Quelle
melden (`OBJECT_REFERENCED`, `RELATION_INVALID`), legt `SPEC-441` Nr. 4 c) nicht ausdrücklich fest; das bleibt die
Lücke von `slice-149` und die Frage an den Architect, kein Gegenstand hier. Träger:
[`slice-180`](../in-progress/slice-180-luecken-der-objekt-ports-architect-entscheid-danach-faelle.md) (G-8); bis zur
Entscheidung steht kein Fall dazu in `object-store` und `relation-store`.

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

- [x] `ObjectCommandPort`, `ObjectQueryPort` und `ObjectInstance` führen die Operationen, Typen und Felder der Liste
      in §1; jeder Aufrufer in Kern, IAM-Modulen und Referenzanwendung ist nachgezogen, `make durchstich` und die
      beiden anderen Durchstiche grün. Die Durchstiche laufen nicht in `make gates`
      ([ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)); der Beleg nennt den Stand
      (Commit auf dem Hauptzweig-Merge-Stand), auf dem sie liefen.
- [x] Die Fälle der neuen Operationen (je Operation Happy, Boundary — `limit`, `cursor`, `expectedVersion` — und
      Negative nach `SPEC-440` Nr. 3, soweit der Port sie allein beantwortet: ohne die Codes, die Audit, Regeln,
      Eindeutigkeit, Pseudonymisierung, verwaltete Typen oder die Fehlerinjektion von Policy und Datenhaltung
      brauchen, siehe §3 „Benannt statt gebaut“) laufen im Gerüst von `slice-134` grün
      gegen ein vertragskonformes Testdouble und rot gegen eines mit Verletzung (Katalog der Verletzungen je Zusage).
- [x] `make gates` grün.
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist (`docs/user/eigenen-adapter-schreiben.md`).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

**Vermerk zur Reihenfolge:** Dieser Abschnitt wurde **nach** dem Code geschrieben, nicht davor: Der Planner ließ ihn
leer („Der Implementer ergänzt die Zeilen nach seiner Lesung“), und der Lauf trug ihn nach `ObjectCommandPort`,
Aufrufern, Adapter, Szenarien und Testdouble nach. Die Abschnitte „Gemessen vor dem Code“ und „Gebaut“ beschreiben das
Gebaute; sie sind kein Plan im Sinne von Plan → Diff → Code. Der Text darunter bleibt unverändert, die Historie hält
`git`. Lerneintrag für den Planner: siehe §6.

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-api/src/main` (`Objects.kt`, `Errors.kt`) | update | Operationen und Typen der Liste in §1; `ObjectInstance` trägt `id`, `tenantId`, `schemaVersion`; `ErrorCode` um `OBJECT_REFERENCED` und `RELATION_INVALID` |
| `blf/core/blf-engine/src/main` (`ObjectComponent.kt`, `Evaluator.kt`, `RecalculationScheduler.kt`) | update | `ObjectInstance.id`; die Object-Komponente trägt `schemaVersion` und weist eine fremde mit `UNSUPPORTED_CONTRACT_VERSION` ab; die neuen Operationen und Relationen in Commands enden mit `UnsupportedOperationException` (Träger `wave-004-kern`), kein Ersatz des Vertrags |
| `blf/core/blf-engine/src/test` (`ObjectComponentSpecTest.kt` neu; `InMemory.kt`, `RecalculationTest.kt`) | neu, update | Fälle der Felder, die die Komponente trägt; Aufrufer von `ObjectInstance` |
| `blf/adapters/driven/blf-persistence-postgresql` (`PostgresStores.kt`) | update | eine Ursache: `ObjectInstance.schemaVersion` braucht einen Träger in der Zeile (Spalte `schema_version`, SPEC-256 Nr. 2); `insert` und `update` weisen einen Datensatz eines anderen Mandanten mit `ScopeViolation` ab |
| `referenzanwendung` (`durchstich.sql`, Durchstich-Tests, `Steuerung.kt`) | update | Spalte `schema_version` in den Objekttabellen und in den Zeilen, die Tests und Messung von Hand schreiben |
| `iam/application` (`open-iam-provisioning`, `open-iam-identity`, `open-iam-access`) | update | mechanisch, eine Ursache: `ObjectInstance.id`, `tenantId`, `schemaVersion`; `Accounts` trägt `NO_CATALOG_VERSION` (siehe unten) |
| `blf/testing/blf-testing/src/main` (`ObjectPortFixture.kt`, `ObjectPortSupport.kt`, `ObjectWriteScenarios.kt`, `ObjectRelationWriteScenarios.kt`, `ObjectCommandRuleScenarios.kt`, `ObjectCommandScenarios.kt`, `ObjectQueryScenarios.kt`, `RelationQueryScenarios.kt`) | neu | Fixture und Szenarien der beiden Driving Ports; `ObjectStoreRecordTenantContract.kt` (neu, Teil von `PERS-CT-18`); `ContractData.kt`, `StoreContractData.kt`, `PolicyEntryCases.kt`, `PolicyDataSourceContract.kt`, `ObjectStoreContract.kt`, `ObjectStoreIsolation.kt`, `ObjectStoreSupport.kt`, `RelationStoreContract.kt` ziehen `ObjectInstance` nach (Datensatz mit dem Mandanten des Arguments) |
| `blf/testing/blf-testing/src/test` (`memory/ObjectWorld.kt`, `memory/MemoryObjectCommands.kt`, `memory/MemoryObjectQueries.kt`, `memory/MemoryObjectPorts.kt`, `memory/ObjectPortDefect.kt`, `ObjectPortMemoryContracts.kt`, `ObjectPortViolationTest.kt`) | neu | Testdouble, eigener Katalog der Verletzungen, Einstieg und Prüfung je Verletzung; `ContractGateTest.kt` nimmt die Ports in Bericht und Liste der Kennungen auf (zwei Stellen); `memory/MemoryObjectAndRelationStores.kt` prüft den Mandanten des Datensatzes, `memory/MemoryPolicyData.kt`, `MemoryDoublesTest.kt` ziehen `ObjectInstance` nach |
| `harness/README.md`, `docs/developer/bauen-und-testen.md`, `docs/user/eigenen-adapter-schreiben.md` | update | Zeile von `make contract-test` (Bindung [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), Ports ohne Zahl), Operationen der Objekt-Ports für Adapter-Schreiber |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

**Gemessen vor dem Code (Bestand und Spezifikation):** `ObjectCommandPort` führt `create` und `update`,
`ObjectQueryPort` allein `get`; `ObjectPage` und `ObjectPageItem` (Kennung, `version`) liegen in `Runtime.kt` und
entsprechen `SPEC-025`; `RelationInstance` liegt in `Persistence.kt` (`SPEC-125`); `RelationAddition` und
`DecisionRef` liegen in `Runtime.kt` und werden wiederverwendet, `RelationRemoval` (`SPEC-456`) nennt keine erwartete
Version und bleibt: `ObjectUpdate` trägt dafür `RelationToRemove`. Die Form der Seite von `list` entscheidet die
Spezifikation (`SPEC-440` Nr. 4 b)): Kennung und `version`, also `ObjectPage`; sie ist keine Lücke, der Rest von
`ObjectPage` entfällt. Aufrufer von `ObjectInstance` in Kern, IAM-Modulen und Referenzanwendung zog der Compiler
nach; ein übersehener Aufrufer bricht den Bau.

**Gebaut — Szenarien (Fixture-Kennung, `portId`):** laufen gegen ein Testdouble in `blf-testing/src/test` (Vorbild
`slice-140`), eigener Katalog `ObjectPortDefect`, je Fall mindestens eine Verletzung, die ihn und nur die Fälle rot
färbt, die dieselbe Zusage voraussetzen (`ObjectPortViolationTest` hält die Menge gleich, nicht Teilmenge).

| `portId` | Szenarien | Quelle |
|---|---|---|
| `object-command` | `OCP-SC-01` Anlegen (`version` 1, `schemaVersion`), `-02` Anlegen mit Relationen, `-03` Ändern (Werte, `null`, ohne Wirkung), `-04` erwartete Version (Rand 1 darunter und darüber), `-05` Relationen im `update`, `-06` Löschen (Version plus 1), `-07` Löschen mit Relationen (ausgehend, Selbstbezug, eingehend, lesbare Referenzierer), `-08` `createRelation`, `-09` `deleteRelation`, `-10` Kardinalität (`min`, `max`), `-11` Berechtigung vor Version und Existenz, `-12` Schema, `-13` Form der `commandId`, `-14` Wiederholung und Konflikt, `-15` vor `READY` und im nicht aktiven Mandanten, `-16` Mandantentrennung | `SPEC-440` Nr. 1 bis 3, `SPEC-125`, `SPEC-443`, `SPEC-383` Nr. 3, `SPEC-126` |
| `object-query` | `OQP-SC-01` `get` mit Existenzaussagen, `-02` `list` (Ordnung, Seiten, Cursor), `-03` `limit` (1, 1000, 0, 1001, -1, ohne Angabe) und Form des `cursor`, `-04` `list` für lesbare Objekte, `-05` `getRelation`, `-06` `listRelations`, `-07` vor `READY` und im nicht aktiven Mandanten | `SPEC-440` Nr. 4, `SPEC-126`, `SPEC-288`, `SPEC-238` Nr. 3 c) |

**Rollen der Fabrikmittel (`SPEC-299` Nr. 2 d)):** die Fixture (`ObjectPortFixture`) stellt her, was die Ports nicht
herstellen: Typen mit Attributen und berechneten Attributen, Relationsarten mit Kardinalität und Lesbarkeit, die
Kennungen der nächsten Anlagen (Ordnung nach der vorzeichenlosen Bytefolge), Initialisierung, Mandantenzustand und
Principals mit Rechten. Objekte und Relationen entstehen allein über die Ports.

**Benannt statt gebaut (die DoD sagt es nicht zu):**

- Audit-Ereignisse, Ereignisse der Outbox, Regeln und `decisions` (stets leer), verwaltete Typen
  (`MANAGED_TYPE_WRITE_REJECTED`), Eindeutigkeit, Pseudonymisierung, `MutationGuard`, Prüfung auf eigene Vorteile,
  `POLICY_UNAVAILABLE`, `POLICY_LIMIT_EXCEEDED`, `PERSISTENCE_UNAVAILABLE`, `IDENTITY_CONTEXT_MISMATCH`,
  `PRINCIPAL_KEY_UNAVAILABLE` und die Berechtigung bei der Wiederholung einer `commandId` (`SPEC-443` Nr. 4):
  Teil-Vermerk der Szenarien; Träger `wave-004-kern` (Umsetzung, Ereignisse, Regeln) und die Fehlerinjektion der
  Policy und der Datenhaltung.
- Attributschutz (`attribute.read`, `HIDE`) und pseudonymisierte Attribute beim Lesen: Teil-Vermerk; `wave-004-kern`.
- Die Umsetzung der neuen Operationen in der Object-Komponente: Bis dahin enden sie mit
  `UnsupportedOperationException` (siehe `ObjectComponent`, Grenze). Die Zeile `wave-004-kern` der Roadmap nennt sie
  nicht, und kein Slice führt sie.
  Träger: [`slice-181`](../open/slice-181-objectcomponent-delete-list-und-relationen-umsetzen-szenarien-ocp-und-oqp.md).
- `ObjectStore` und `RelationStore` bei ausgehender Relation (`OBJECT_REFERENCED`) und fehlender Quelle
  (`RELATION_INVALID`): `SPEC-441` Nr. 4 c) legt es nicht fest (§1); Frage an den Architect, kein Gegenstand hier;
  Träger: [`slice-180`](../in-progress/slice-180-luecken-der-objekt-ports-architect-entscheid-danach-faelle.md) (G-8).
- **Benannte Abweichung von `SPEC-001` und `SPEC-256` Nr. 2:** `schemaVersion` ist dort Pflicht mit der Version des
  Snapshots; ein `account`, das `open-iam-provisioning` ohne Katalog schreibt, trägt `NO_CATALOG_VERSION` (leer), und
  die von Hand geschriebenen Zeilen der Durchstiche (`ProzessTest`, `ProvisionierungsspeicherTest`, `GanzerWegTest`,
  `KeycloakDurchstichTest`, `Steuerung`) tragen `schema_version` als `''`. Zur Sache: Das Modul schreibt `account`
  über den `ObjectStore` und liest keinen Snapshot; der Weg über `ObjectWriter` (`SPEC-440` Nr. 6 b)) trägt die
  Version. Träger:
[`slice-190`](../open/slice-190-anwendungsfaelle-des-fuehrenden-moduls-ueber-objectwriter-mit-version-des-snapshots.md).

**Spec-Lücken (nicht erfunden; gewählte Form im Double; Träger siehe unten):**

Träger der Lücken G-1 bis G-7 und der Frage G-8 zu `OBJECT_REFERENCED`:
[`slice-180`](../in-progress/slice-180-luecken-der-objekt-ports-architect-entscheid-danach-faelle.md).

- G-1 Code und Form, wenn die Quelle einer Relation nicht den Typ der Deklaration hat oder das Ziel nicht den
  Zieltyp (`SPEC-440` Nr. 2 b), `SPEC-125` a) nennen es nicht): Double `RELATION_INVALID`, kein Fall.
- G-2 Reihenfolge von `ACCESS_DENIED` und `SCHEMA_VALIDATION_FAILED` bei `limit`, `cursor` und Form der Anfrage von
  `list` und `listRelations` (`SPEC-440` Nr. 5 legt sie für ändernde Aufrufe fest): kein Fall.
- G-3 Zählen nicht lesbare Einträge von `listRelations` gegen `limit` (für `list` sagt es `SPEC-238` Nr. 3 c) (5),
  `SPEC-440` Nr. 4 c) schweigt): Double zählt sie nicht; die Fälle setzen keinen nicht lesbaren Eintrag zwischen zwei
  lesbare einer Seite.
- G-4 `removeRelations` mit einer `relationId`, die nicht zur Quelle gehört oder fehlt (`SPEC-440` Nr. 3 nennt für
  `update` `OBJECT_NOT_FOUND` ohne Gegenstand): Double `OBJECT_NOT_FOUND`, kein Fall.
- G-5 Gilt „Existenz und Lesbarkeit des Ziels (sonst `RELATION_INVALID`)“ (`SPEC-383` Nr. 3) auch beim Entfernen: kein
  Fall; die Fälle des Entfernens lassen den Principal alles lesen.
- G-6 Inhalt von `ObjectWriteResult.relations` und `decisions` bei `delete` (die entfernten Relationen?): Double
  leer, kein Fall.
- G-7 Kennungen der Szenarien (`portId`, `OCP-SC-nn`, `OQP-SC-nn`): `SPEC-102` und `SPEC-299` nennen keine (wie G-7
  von `slice-140`); Vorschlag: Zeilen in `SPEC-299` Nr. 6.

**Mandant im Datensatz (`SPEC-441` Nr. 2 g) (3)):** `PostgresObjectStore` und das Double weisen `insert` und `update`
mit einem `ObjectInstance` eines anderen Mandanten als dem Argument mit `ScopeViolation` ab; der Fall ist Teil von
`PERS-CT-18` der `portId` `object-store` (Hilfe in `ObjectStoreRecordTenantContract`), Verletzung
`Defect.ARGUMENT_TENANT_IGNORED` des Speichers (`ContractViolationTest`), dazu ein Fall im Durchstich
`ObjektUndRelationsspeicherTest`. Die Fälle der Objektspeicher legen Datensätze mit dem Mandanten ihres Arguments an.

**Grenzen mit Fall:** `expectedVersion` (eine darunter, eine darüber, 0, größte Zahl; je für `update`, `delete`,
`deleteRelation`), `limit` (1, 1000, 0, 1001, -1, ohne Angabe; Seiten zu 100 und 1 bei 101 Objekten), `cursor` (nicht
vorhandene Kennung, Kennung vor dem ersten, hinter dem letzten, ohne Form), Kardinalität (`min` 1: ohne Relation,
einzige entfernen, ersetzen; `max` 2 und 1: an der Grenze, eine darüber, bestehende an der Grenze), `commandId` (1,
128, 0 und 129 Zeichen, Zeichenmenge), Ordnung (Kennung mit gesetztem höchsten Bit), `schemaVersion` (Version der
Installation, fremde, ohne Angabe).

**Gelesen wurden (nicht geändert):** `SPEC-001`, `SPEC-025`, `SPEC-125`, `SPEC-126`, `SPEC-238` Nr. 3, `SPEC-253` Nr. 2,
`SPEC-256` Nr. 2 und 3, `SPEC-279` Nr. 1, `SPEC-288`, `SPEC-299`, `SPEC-300`, `SPEC-301` Nr. 6, `SPEC-383`, `SPEC-428`
Nr. 2, `SPEC-440` Nr. 1 bis 6, `SPEC-441` Nr. 4, `SPEC-443`, `SPEC-456`, `SPEC-467`. Der Diff ändert keine Stelle der
Spezifikation.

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
  **Ausgang:** entfallen: Kern, IAM-Module und Referenzanwendung übersetzen, `make gates` und die drei Durchstiche
  sind grün (Beleg in §7).
- Die Spezifikation legt die Form von `ObjectPage` für `list` nicht fest — **Ausgang:** entfallen; `SPEC-440` Nr. 4 b)
  und `SPEC-441` Nr. 4 e) (2) legen Kennung und `version` fest, `ObjectPage` trägt sie (§3).
- Der Plan entsteht nach dem Code, weil der Planner §3 leer ließ — **Ausgang:** eingetreten: §3 trägt den Vermerk zur
  Reihenfolge (Review F-3); Beleg `BEO-ALL/plan-nach-code`, `evidence/slice-170.md`. Der Lerneintrag steht in §7.
- Eine neue Pflicht (Mandant im Datensatz, `SPEC-441` Nr. 2 g) (3)) hält im Code ohne Fall im Einstieg ihres Ports —
  **Ausgang:** eingetreten: Review F-2 und Verifikation V-1; behoben mit dem Fall in `PERS-CT-18` von `object-store`
  und dem Einbau `ARGUMENT_TENANT_IGNORED`. Beleg `BEO-ALL/tragende-stelle-ohne-fall` und
  `BEO-ALL/pflichtfall-ausserhalb-des-einstiegs-seines-ports`.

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

- **Was hat funktioniert:** Bau, Review und Verifikation je in frischem Kontext (gleiche Maschine, anderer Kontext).
  Die Szenarien `OCP-SC-01` bis `-16` und `OQP-SC-01` bis `-07` laufen gegen ein Double mit eigenem Katalog
  `ObjectPortDefect`; `ObjectPortViolationTest` hält die Menge der gefärbten Fälle gleich dem Katalog, die sechs
  Mutationen der Verifikation färbten je Fälle rot. Review: 0 HIGH, 4 MEDIUM, 4 INFO; Verifikation: 0 HIGH, 1 MEDIUM
  (V-1), 1 LOW (V-2), 4 INFO. Beleg auf dem Stand mit `origin/main` (`06bfaa7d`, Merge `7644474b`):
  `make docs-check-host` 0 Befunde; `make gates` Exit 0 (`contract-test`: 246 Fälle `PASS`, 0 `FAIL`; die Stempel
  schreibt der Lauf und stehen im Commit danach); `make durchstich`, `make durchstich-keycloak` und
  `make durchstich-ganzer-weg` Exit 0 auf `7644474b`, dem Stand mit allem Code; die Commits danach ändern allein
  Markdown unter `docs/` und `stempel/`. Der Beleg gilt für den Zweig; liegt `main` beim Merge weiter, läuft er neu.
- **Was ging anders als geplant:** §3 stand bei Start leer und entstand nach dem Code (F-3); die Object-Komponente
  trägt die neuen Operationen nicht (`UnsupportedOperationException`, F-1), `account` trägt `schemaVersion` `''`
  (F-4, F-8), die Mandantenprüfung des Datensatzes fehlte in Adapter und Double (F-2), und der Pflichtfall dazu lag
  unter eigener `portId` neben dem Einstieg von `object-store` (V-1). Behoben in der Closure: V-1 (der Fall ist Teil
  von `PERS-CT-18` der `portId` `object-store`; V-6, die Kennung `OSR-CT-01` und die `portId` ohne Zeile in der
  Spezifikation, entfällt damit) und V-2 (Zeile gekürzt); V-3 gelesen, die Nacharbeit zu F-2 hat keinen zweiten
  Review-Lauf, nur die Verifikation. F-1, F-4 und die Frage zu `OBJECT_REFERENCED` hatten keinen Träger (V-4), V-5
  keinen Eintrag unter den Lücken: alle vier tragen jetzt Slices, siehe Folge-Slices. Berichte:
  [Review](../../../reviews/2026-12-04-slice-170-review.md),
  [Verifikation](../../../reviews/2026-12-04-slice-170-verifikation.md).
- **Steering-Loop-Eintrag:** Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert): Der Planner füllt §3
  mit Datei-Tabelle und Abgrenzung vor `in-progress/`, oder der Implementer schreibt den Plan vor dem ersten
  Code-Commit — ein Plan, der „der Implementer ergänzt“ sagt, wird nach dem Code geschrieben. Ein Pflichtfall steht in
  der Liste des Ports, den ein Adapter fährt (`portId` des Einstiegs), nicht unter eigener `portId`: Sonst besteht ein
  Adapter ohne die Zusage. Und ein Träger „Vorschlag an den Planner“ ist ein Slice in `open/` mit Kennung im Plan,
  bevor der Slice schließt; eine Operation, die mit `UnsupportedOperationException` endet, nennt in der KDoc einen
  Träger, der sie wirklich führt. Spec-Lücken dieses Slice: G-1 bis G-7 (Plan §3), dazu die Frage zu
  `OBJECT_REFERENCED` bei ausgehender Relation und `RELATION_INVALID` bei fehlender Quelle (G-8) und die Lesart zum
  `cursor` ohne Eintrag (G-9, V-5); Träger
  [`slice-180`](../in-progress/slice-180-luecken-der-objekt-ports-architect-entscheid-danach-faelle.md). Es wurde nichts
  verkörpert, deshalb steht kein Feld `liegt in`.
- **Beobachtungs-Register (`../observations/`):** Je eine Datei `evidence/slice-170.md` in
  `BEO-ALL/tragende-stelle-ohne-fall` (F-2), `BEO-ALL/dod-sagt-ungebautes-zu` (F-6),
  `BEO-ALL/uebergebener-befund-ohne-traeger` (F-1, F-4, V-4), `BEO-ALL/kotlin-zeile-ueber-120-zeichen` (V-2),
  `BEO-ALL/nacharbeit-zu-medium-ohne-zweiten-lauf` (V-3) und `BEO-ALL/spec-luecke-ohne-traeger` (V-5, V-6); neu
  angelegt `BEO-ALL/plan-nach-code` (F-3) und `BEO-ALL/pflichtfall-ausserhalb-des-einstiegs-seines-ports` (V-1), je
  Stand offen. Die übrigen Klassen stehen schon auf `verkörpert` bzw. `offen`.
- **Folge-Slices:**
  [`slice-181`](../open/slice-181-objectcomponent-delete-list-und-relationen-umsetzen-szenarien-ocp-und-oqp.md)
  (Umsetzung von `delete`, `list` und Relationen in `ObjectComponent`, Szenarien `OCP` und `OQP` gegen sie) in
  `wave-004-kern`;
[`slice-190`](../open/slice-190-anwendungsfaelle-des-fuehrenden-moduls-ueber-objectwriter-mit-version-des-snapshots.md)
  (`account` über `ObjectWriter` mit der Version des Snapshots, ersetzt `NO_CATALOG_VERSION`) in `wave-005-iam`;
  [`slice-180`](../in-progress/slice-180-luecken-der-objekt-ports-architect-entscheid-danach-faelle.md) (Lücken der
  Objekt-Ports G-1 bis G-9: Architect-Entscheid, danach Fälle) in `wave-002-ports` vor `slice-147`; alle in `open/`.
  Die Frage zu `OBJECT_REFERENCED` und `RELATION_INVALID` trägt `slice-180` (G-8), ihr Trigger in der Zeile
  `wave-004-kern` der Roadmap nennt `slice-181`. Offen bleibt: `ObjectWriter` (`SPEC-440` Nr. 6 b)) hat in
  `wave-004-kern` keinen eigenen Slice; `slice-190` startet erst mit ihm; der Schnitt der Welle benennt ihn bei der
  Eröffnung (Drift-Log der Roadmap).
- **Risiken aus §6:** je ein Ausgang, siehe dort (entfallen · entfallen · eingetreten · eingetreten).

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

# Slice slice-143: IAM-Use-Case-Ports von Zugriff, Governance und Provisionierung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog);
[LH-FA-39](../../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung);
[LH-FA-43](../../../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte);
[LH-FA-52](../../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte);
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung);
[LH-FA-46](../../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) (Scope);
[ADR-0040](../../adr/0040-governance-rollen-anfragen-funktionstrennung.md),
[ADR-0067](../../adr/0067-port-module-und-domain-modelle.md).

**Berührte Spec-Stellen:** `SPEC-314` · `SPEC-308` · `SPEC-309` · `SPEC-310` · `SPEC-311` · `SPEC-312` · `SPEC-313` ·
`SPEC-412` · `SPEC-483` · `SPEC-366` · `SPEC-279` · `SPEC-341`

**Verantwortlich:** Claude Code (Maschine w3, Zweig `slice-143`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Driving Ports von `open-iam-access`, `open-iam-governance` und `open-iam-provisioning` stehen in
`open-iam-api`: `RoleCatalogPort`, `RoleAssignmentPort`, `AccessOfferPort`, `AccessGrantPort`, `AccessRequestPort`,
`SodExceptionPort`, `RecertificationPort`, `DeputyPort`, `AccessReportPort` (`SPEC-314` Nr. 1), `ProvisioningOrderPort`
(`SPEC-483`), `InventoryPort`, `TargetAdoptionPort`, `TargetMappingPort` und `MatchAttributeDirectory` (`SPEC-366`);
dazu die Verträge `DormancyRecorder` und `AssignmentRevision` (`SPEC-341` Nr. 1 d) und e)), die `open-iam-identity`
implementiert und `open-iam-access` und `open-iam-governance` in der Transaktion des Aufrufers rufen, und
`MultiUserTargetPermissions` und `UnapprovedAssignments` (`SPEC-309` Nr. 8 f)), die `open-iam-provisioning` bzw.
`open-iam-access` implementieren; ihre Signatur legt die Spezifikation fest.
`AssignmentGate` und `AccessGate` bleiben in `open-iam-access` (`SPEC-314` Nr. 1, `HEX-05`).

**Spec-Lücke, vor dem Bau benannt:** `RoleCatalogPort`, `RoleAssignmentPort` und `SodExceptionPort` nennt die
Spezifikation allein in `SPEC-314` Nr. 1, ohne Signaturblock; die Operationen stehen, soweit überhaupt, in der Prosa von
`SPEC-308`, `SPEC-309` und `SPEC-311`, ohne Zuordnung zum Port. Bei `AccessReportPort` stehen sie in `SPEC-313` Nr. 1
(`byIdentity`, `byRole`, `byOffer`, `export`). Der Slice ordnet zu, was die Prosa trägt, und trägt den Rest als
Spec-Lücke zum Architect — er erfindet keine Operation.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Umsetzung in den drei Modulen — `wave-005-iam`.
- Ports von Identität, Mandant und Quellen (`IdentitySource`) — `slice-142`; Verweisfunktionen der Ziele
  (`TargetReferencePort`, `TargetReferences`) und `FieldKey` — `slice-141` (gebaut); die Angleichung von
  `ProvisioningTarget` und `TargetMapping` an `SPEC-450`, `SPEC-452` — `wave-005-iam` und `wave-006-adapter` (Zeilen der
  Roadmap).
- Die Wertemengen und Fehlercodes der Berechtigungen (`SPEC-314` Nr. 2) — bleiben Spezifikation; hier allein Port und
  Typ.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Die dreizehn Ports, `MatchAttributeDirectory`, `DormancyRecorder`, `AssignmentRevision`,
      `MultiUserTargetPermissions` und `UnapprovedAssignments` stehen mit den Typen ihrer Signaturen in `open-iam-api`;
      `ProvisioningOrderPort` nutzt keinen Typ von `slice-141` und keinen aus `Provisioning.kt`, denn `SPEC-483` nennt
      keinen; `TargetMappingPort` trägt den vorhandenen `TargetMapping`, und der Abstand dieses Typs zu `SPEC-452`
      steht im Bericht.
- [ ] Je Port nennt der Bericht die `SPEC-*`-Stelle jeder Operation; Ports oder Operationen ohne Block der
      Spezifikation sind als Spec-Lücke mit Träger benannt (Architect) und im KDoc als Grenze markiert.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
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
| `open-iam-api` (`RoleCatalog.kt`, `RoleAssignments.kt`, `AccessOffers.kt`, `AccessGrants.kt`, `AccessRequests.kt`, `AccessCatalog.kt`, `AccessBundles.kt`, `SodExceptions.kt`, `Recertification.kt`, `Deputyships.kt`, `AccessReports.kt`, `GovernanceCommon.kt`) | neu | die neun Driving Ports von `open-iam-access` und `open-iam-governance` (`SPEC-314` Nr. 1) mit den Typen ihrer Signaturen nach `SPEC-308` bis `SPEC-313`, `SPEC-412`, `SPEC-413`, `SPEC-423` bis `SPEC-425`, `SPEC-436` |
| `open-iam-api` (`ProvisioningOrders.kt`, `Inventory.kt`, `TargetConfiguration.kt`, `MatchAttributes.kt`) | neu | `ProvisioningOrderPort` (`SPEC-483`), `InventoryPort`, `TargetAdoptionPort`, `TargetMappingPort` und `MatchAttributeDirectory` (`SPEC-366` Nr. 1) mit den Typen nach `SPEC-363`, `SPEC-364`, `SPEC-408` |
| `open-iam-api` (`AccessContracts.kt`) | neu | die Verträge `DormancyRecorder` und `AssignmentRevision` (`SPEC-341` Nr. 1 d) und e)) |
| `open-iam-api` (`RightsContracts.kt`) | neu | die Verträge `MultiUserTargetPermissions` und `UnapprovedAssignments` nach der Signatur von `SPEC-309` Nr. 8 f) |
| `open-iam-api` (`Provisioning.kt`) | keine Änderung | `TargetMappingPort` und `TargetChangeView` tragen `TargetMapping` unverändert, `InventoryEntryView` trägt `TargetGrant`; `ProvisioningOrderPort` nutzt keinen Typ der Datei und kein `FieldKey`, denn `SPEC-483` nennt keinen; die Angleichung von `ProvisioningTarget` und `TargetMapping` an `SPEC-450` und `SPEC-452` ist nach §1 `wave-005-iam` und `wave-006-adapter` |
| `open-iam-api` (`src/test/java`: `JavaCallersTest.java`) | update | die neuen Ports und Verträge im aufzeichnenden Proxy (Name und Parametertypen jeder Operation gegen die Reflection), `keineOperationTraegtEineVoreinstellung` über die neuen Ports, Obergrenze von elf Operationen je Port (`SPEC-181`); die Stempel der Prüfeinheit `test-open-iam-api` entstehen allein im Lauf (`AGENTS.md` §3.8) |
| `.a-check.yml` (Zeile `constructs`) | update | die Namen der Driving Ports aus `SPEC-314` Nr. 1 und `SPEC-366` Nr. 1 und `ProvisioningOrderPort` (`SPEC-279` Nr. 4, `HEX-05`); `ProvisioningOrderPort` steht schon in der Liste; Beispiel `B32` zeigt je eine Schnittstelle mit einem der zwölf neuen Namen in `open-iam-access` (zwölf `construct-leak`); Mutationsprobe: Namen aus `constructs` entfernen färbt `make architecture-fixtures` rot |
| `tools/repo/architecture/beispiele/` (`B32PortNamen.kt`, `erwartet.txt`), `tools/repo/architecture-fixtures.sh` (`beispiele_soll`), `harness/sensors/architecture-check.md` (Tabelle der Beispiele) | neu, update | das Beispiel zu `.a-check.yml` nach [ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 1; `spec/` bleibt unverändert, die Frage steht als L-11 |
| `open-iam-provisioning`, `open-iam-access`, `referenzanwendung` | keine Änderung | keine Signatur eines vorhandenen Typs ändert sich; die Zeile „Aufrufer, Signaturänderung“ der Planung entfällt, ebenso der Nachzug |
| `blf-api` (`ErrorCode`) | keine Änderung | die Fehlercodes der Governance (`SPEC-318`), der Zielkonfiguration (`SPEC-408`) und der Bestandsaufnahme (`SPEC-363`, `SPEC-364`) stehen nicht in `ErrorCode`; die KDocs nennen allein vorhandene Codes und sonst die Stelle der Spezifikation |
| `blf-testing`, `open-iam-testing` | keine Änderung | die Fälle der Ports gehören nach `open-iam-testing` (`slice-148`, [ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md)) und `slice-152`, nicht hierher |

**Gemessen vor dem Code:**

| Gegenstand | Befund | Folge |
|---|---|---|
| `Provisioning.kt` | `TargetMapping` führt die Teilmenge des Wegs (`objects` ohne `attributes`, `container`, `namePatterns`, `releasedFields` u. a.), nicht `SPEC-452` Nr. 1 | `TargetMappingPort.read` und `proposeMapping` tragen den vorhandenen Typ; der Bericht nennt den Abstand |
| Größe der Ports (`SPEC-181`: 11 Funktionen je Interface) | größter Port: `AccessRequestPort` mit 10 Operationen | keine Teile nötig (`SPEC-441` Nr. 10 gilt ab 12); der Test hält die Obergrenze |
| `ErrorCode` gegen die Codes der Spezifikation | die Codes der Governance, der Zielkonfiguration, der Bestandsaufnahme und der Aufträge (`ROLE_DEFINITION_INVALID`, `ACCESS_REQUEST_STATE_INVALID`, `CAMPAIGN_INVALID`, `TARGET_CHANGE_STATE_INVALID`, `EXEMPTION_INVALID`, `PROVISIONING_ORDER_STATE_INVALID` u. a.) stehen nicht in `ErrorCode` | Gegenstand der Umsetzung, siehe „Benannt statt gebaut“ |
| Vorbedingung der Fälle | `slice-148` liegt in `in-progress/`; `open-iam-testing` führt in `make contract-test` keinen Fall | keine Fälle in diesem Slice |

**Gebaut:**

- `RoleCatalogPort`, `RoleAssignmentPort`, `AccessOfferPort`, `AccessGrantPort`, `AccessRequestPort`,
  `SodExceptionPort`, `RecertificationPort`, `DeputyPort`, `AccessReportPort`, `ProvisioningOrderPort`,
  `InventoryPort`, `TargetAdoptionPort` und `TargetMappingPort` als Interfaces in `open-iam-api`, jede Operation mit
  `SecurityContext` als erstem Parameter und ohne Voreinstellung eines Parameters; dazu die Verträge
  `MatchAttributeDirectory`, `DormancyRecorder` und `AssignmentRevision` (in der Transaktion des Aufrufers).
- Je Port die Stelle der Spezifikation in dessen KDoc; ein Port ohne Block der Spezifikation trägt dort die Markierung
  „Grenze“.
- `JavaCallersTest` ruft jede Operation der dreizehn Ports und der drei Verträge über einen aufzeichnenden Proxy aus
  Java und hält, dass keine Operation eine Voreinstellung trägt und kein Port mehr als elf Operationen.
- Die Namen der Ports, die `constructs` noch nicht führte, stehen in `.a-check.yml`.

**Benannt statt gebaut** (je Punkt Träger und Trigger; Ausgang „weiter offen“, §6):

- Die Fälle der Ports und ihre Doubles (u. a. `ISO-08`, `ISO-09`, `PORT-CT` der Governance-Ports) — Träger: `slice-152`
  und die Folge-Slices der Welle; Trigger: `slice-148` liegt in `done/`.
- Fehlercodes der Governance, der Zielkonfiguration und der Bestandsaufnahme in `ErrorCode` (`SPEC-318`, `SPEC-408`
  Nr. 4 und Nr. 5, `SPEC-363`, `SPEC-364`, `SPEC-483` Nr. 7) — Träger: `wave-005-iam`; Trigger: Start des ersten Slice,
  der einen dieser Codes wirft. Die KDocs der Ports nennen bis dahin nur Codes, die `ErrorCode` führt.
- Die Angleichung von `TargetMapping` an `SPEC-452` und von `ProvisioningTarget` an `SPEC-450` — Träger: `wave-005-iam`
  und `wave-006-adapter` (§1); Trigger: Start des ersten Slice, der ein Feld der Abbildung braucht, das der Typ nicht
  führt.
- Die Prüfung der Portliste gegen die Fälle (Exit `2`) — Träger: `slice-147`; Trigger: Start von `slice-147`.
- Die Umsetzung der Ports in den vier Modulen — Träger: `wave-005-iam`.

**Spec-Lücken** (Fundstelle je Punkt; im KDoc der Stelle als „Grenze“ markiert, Träger: Architect):

- L-1 `RoleCatalogPort`, `RoleAssignmentPort`, `SodExceptionPort`: `SPEC-314` Nr. 1 nennt die Namen, kein Block führt
  Operationen. Zugeordnet ist, was `SPEC-308` Nr. 2, Nr. 3 und Nr. 7, `SPEC-309` Nr. 4 und Nr. 5, `SPEC-311` Nr. 4 und
  Nr. 6 d) tragen und die REST-Zeilen `SPEC-327`, `SPEC-328`, `SPEC-330` benennen; Namen, Parameter und Ergebnistypen
  folgen dem Block von `AccessOfferPort` (`SPEC-423` Nr. 2), den die Spezifikation als gleichartig bezeichnet. Offen
  bleibt, wie die Antwort von `SodExceptionPort.conflicts` „den Stand der Ausnahmen“ trägt (`SPEC-311` Nr. 6 d)), und ob
  `RoleCatalogPort` fehlende Angaben der Definition mit den Voreinstellungen von `SPEC-308` Nr. 1 füllt.
- L-2 `AccessGrantPort`: allein `revoke` (`SPEC-424` Nr. 4 a)), ohne Ergebnis; eine lesende Operation nennt keine Stelle
  (`SPEC-427`).
- L-3 `AccessRequestPort`: `catalog`, `catalogTargets` (`SPEC-413` Nr. 1), `previewBundle`, `submitBundle`,
  `withdrawBundle` (`SPEC-436` Nr. 1) und `decide` (`SPEC-310` Nr. 4) stehen mit Signatur; Antrag, Rücknahme, Lesen und
  Liste stehen als Prosa (`SPEC-310` Nr. 3, Nr. 5, Nr. 7, `SPEC-436` Nr. 6) und als REST-Zeile `SPEC-329`, ohne
  Parameter und Ergebnis; das Ergebnis von `decide` nennt keine Stelle; der Filter der Liste nennt allein `bundleId`.
- L-4 `AccessReportPort`: der Filter von `export(filter)` (`SPEC-313` Nr. 1) ist nicht ausgeführt; die REST-Zeile
  `SPEC-332` nennt genau einen von `identityId`, `roleId`, `offerId`.
- L-5 `RecertificationPort`: `start`, `previewStart`, `decideStart`, `withdrawStart` (`SPEC-312` Nr. 7), `decide`
  (`SPEC-312` Nr. 3) stehen mit Signatur; Anlegen, Lesen der Kampagne und Bericht stehen als Prosa (`SPEC-312` Nr. 2 und
  Nr. 6) und als REST-Zeile `SPEC-331`; die Ergebnisse von `start`, `decideStart`, `withdrawStart` und `decide` nennt
  keine Stelle.
- L-6 `InventoryPort`: `request` steht in Prosa (`SPEC-363` Nr. 2), `report(targetId, cursor, limit)` ohne Ergebnistyp
  (`SPEC-363` Nr. 8), `exemptions(targetId)` ohne Ergebnistyp und ohne Seite, `previewAssignment` ohne `cursor`
  (`SPEC-364` Nr. 1); ein Zustand der Ausnehmung („beendet“, `SPEC-364` Nr. 6) steht nicht im Datensatz; der Kontext
  siehe L-10.
- L-7 `MatchAttributeDirectory`, `DormancyRecorder`, `AssignmentRevision`: `SPEC-366` Nr. 1 b) bzw. `SPEC-341` Nr. 1 d)
  und e) beschreiben die Wirkung, nicht Operation, Parameter und Ergebnis.
- L-8 Typen der Felder von `origin`, `causes`, `capacities`, `endedBy` und der Berichte sind aus den Blöcken der
  Datensätze übernommen; wo ein Feld nur einen Namen trägt (`definitionId`, `decisionId`, `rulePackageVersion`), ist es
  Text. Fehlercodes in Ergebnissen (`errors` der Sammelanfrage, `code` von `resumeTarget`, `lastErrorCode`,
  `lastReasonCode`) sind Text, weil `ErrorCode` nicht jeden führt.
- L-9 `JAV-01` (`SPEC-104`) nennt die Ports der Identität; `SPEC-366` Nr. 1 sagt auch `InventoryPort`,
  `TargetAdoptionPort` und `TargetMappingPort` die Nutzung durch Java zu. Der Test deckt alle dreizehn Ports und die
  Verträge ab; die Liste in `SPEC-104` zieht der Architect nach.
- L-11 Architect-Frage: `SPEC-082` führt die Fälle `ARCH-NEG-*`, `SPEC-279` Nr. 4 ordnet `HEX-05` nur `ARCH-NEG-17` und
  `ARCH-NEG-09` zu. Das Beispiel `B32` zu den zwölf Namen von `.a-check.yml` hat keine Kennung `ARCH-NEG-*`; ob die
  Spezifikation sie führt, entscheidet der Architect.
- L-10 Die Blöcke von `DeputyPort`, `AccessOfferPort`, `RecertificationPort` und `InventoryPort` führen keinen
  Sicherheitskontext; `SPEC-314` Nr. 6 und `SPEC-366` Nr. 6 verlangen den Mandantenkontext je Port, und `SPEC-341`
  Nr. 10 setzt ihn bei den Ports der Identität an die erste Stelle. Der Bau folgt dem; der Block stellt den
  Kontext nicht voran.

- Lesung vor dem Code: je Port Operationen und Datentypen der genannten `SPEC-*` gegen die Deklaration; was die
  Spezifikation nicht führt, steht im Bericht als benannte Spec-Lücke und wird nicht erfunden.

**Entscheidungen dieses Laufs:**

- Typen wie die Spezifikation: `ActorRecord` für `requestedBy`, `decidedBy`, `appointedBy`, `grantedBy`, `createdBy`;
  `UUID` für vom Framework vergebene Kennungen (`changeId`, `requestId`, `campaignId`, `assignmentId`, `grantId`,
  `exceptionId`, `deputyshipId`, `bundleId`, `derivationId`, `exemptionId`, `orderId`, `runId`), für Objektkennungen
  (`identityId`, `roleId`, `offerId`, Zielobjekte); `String` für `targetId` einer Provisionierungsbindung,
  `relationTypeId` und die Kennungen der Regeln (`packageId`, `sodRuleId`); Cursor sind Text (`SPEC-288`).
- Ein Wert, den die Spezifikation als ungültig abweist, bleibt im Typ ausdrückbar; die Typen prüfen keinen Wert.
- Zeitpunkte `Instant`; die Typen tragen keine Voreinstellung, ein Java-Aufrufer bildet sie mit `new`.

**Gelesen wurden (nicht geändert):** `SPEC-104`, `SPEC-181`, `SPEC-288`, `SPEC-301`, `SPEC-315`, `SPEC-327` bis
`SPEC-332`, `SPEC-340`, `SPEC-363`, `SPEC-364`, `SPEC-365`, `SPEC-407`, `SPEC-408`, `SPEC-413`, `SPEC-414`,
`SPEC-415`, `SPEC-423` bis `SPEC-427`, `SPEC-436`, `SPEC-441` Nr. 10, `SPEC-450`, `SPEC-451`, `SPEC-452`. Der Diff
ändert keine Stelle der Spezifikation.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-134` liegt in `done/` (Gerüst von `make contract-test`), `slice-141` ebenso
(`TargetReferencePort`, `TargetReferences`, `FieldKey`; die Typen von `ProvisioningTarget` nach `SPEC-450` liefert er
nicht) und `slice-072` (`open-iam-api`), und kein Slice, der dieselbe Datei in `blf-api` bzw. `open-iam-api`
ändert, liegt in `in-progress/`.

**Vorbedingung der Fälle:** [`slice-148`](../in-progress/slice-148-testkit-modul-der-iam-ports.md) liegt in `done/`:
Die Fälle der IAM-Ports und ihre Doubles liegen in `open-iam-testing`, nicht in `blf-testing`
([ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md)).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Mehr als zwei Schichten (Deklaration, Double, Fälle) wachsen
  über die Ports hinaus; die Ports teilen sich dann in zwei Slices nach Familie.
- `in-progress` → `open` (blockiert — Carveout?): Eine `SPEC-*` der genannten Ports wird in Name, Operation oder Typ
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

- Der Slice wächst an der Aufwandsgrenze; erreicht `BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze` mit ihm 3×, ist sie
  eine Lücke und braucht einen eigenen Slice — **Ausgang:** bei Closure.
- Eine Operation oder ein Typ steht in der Spezifikation nicht oder nur in Prosa; sie wird als Spec-Lücke benannt, nicht
  erfunden — **Ausgang:** bei Closure.
- Die Spec-Lücke zu den drei Ports hat keinen Träger, bevor der Architect sie annimmt; ohne ihn bleibt der Signaturstand
  dieser Ports unvollständig — **Ausgang:** bei Closure.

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

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/slice-ueber-der-grenze-der-liefer-punkte` (1×, offen):
höchstens drei Liefer-Punkte, gezählt in §2; `BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze` (2×, offen): ein dritter
Fall in dieser Welle machte den Eintrag zur Lücke, deshalb Risiko in §6; `BEO-ALL/abschliessende-liste-unvollstaendig`
(1×, offen): Die Portliste ist die geschlossene Liste aus `SPEC-279` Nr. 1, nicht der Bestand im Code.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

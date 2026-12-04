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
`SPEC-412` · `SPEC-483` · `SPEC-366` · `SPEC-279` · `SPEC-341` · `SPEC-413` · `SPEC-423` · `SPEC-424` · `SPEC-425` ·
`SPEC-436` · `SPEC-363` · `SPEC-364` · `SPEC-408` · `SPEC-104` · `SPEC-181`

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
Spec-Lücke zum Architect — er erfindet keine Operation. Der Architect hat sie in `SPEC-314` Nr. 8 geschlossen (§3).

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

- [x] Die dreizehn Ports, `MatchAttributeDirectory`, `DormancyRecorder`, `AssignmentRevision`,
      `MultiUserTargetPermissions` und `UnapprovedAssignments` stehen mit den Typen ihrer Signaturen in `open-iam-api`;
      `ProvisioningOrderPort` nutzt keinen Typ von `slice-141` und keinen aus `Provisioning.kt`, denn `SPEC-483` nennt
      keinen; `TargetMappingPort` trägt den vorhandenen `TargetMapping`, und der Abstand dieses Typs zu `SPEC-452`
      steht in §3 (Träger `wave-005-iam`).
- [x] Je Port nennt der KDoc die `SPEC-*`-Stelle seiner Operationen, soweit die Spezifikation eine eigene führt;
      Stellen, die die Spezifikation nicht festlegte, hat der Architect geschlossen (§3).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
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
| `tools/repo/architecture/beispiele/` (`B32PortNamen.kt`, `erwartet.txt`), `tools/repo/architecture-fixtures.sh` (`beispiele_soll`), `harness/sensors/architecture-check.md` (Tabelle der Beispiele) | neu, update | das Beispiel zu `.a-check.yml` nach [ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 1; `spec/` bleibt unverändert; das Beispiel gehört zu `ARCH-NEG-17` |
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
- Je Port die Stelle der Spezifikation in dessen KDoc; eine Stelle, die die Spezifikation nicht festlegt, trägt dort die
  Markierung „Grenze“.
- `JavaCallersTest` ruft jede Operation der dreizehn Ports und der drei Verträge über einen aufzeichnenden Proxy aus
  Java und hält, dass keine Operation eine Voreinstellung trägt und kein Port mehr als elf Operationen.
- Die Namen der Ports, die `constructs` noch nicht führte, stehen in `.a-check.yml`.

**Benannt statt gebaut** (je Punkt Träger und Trigger; Ausgang „weiter offen“, §6):

- Die Fälle der Ports und ihre Doubles (u. a. `ISO-08`, `ISO-09`, `PORT-CT` der Governance-Ports) — Träger: `slice-152`
  und
  [`slice-178`](../in-progress/slice-178-szenarien-der-use-case-ports-von-zugriff-governance-und-provisionierung.md);
  Trigger: `slice-148` liegt in `done/` (erfüllt).
- Die Ergebnistypen der Ports (Felder, Ordnung, Auslassung nicht gesetzter Felder) hält allein `JAV-01` über Name und
  Signatur; Mutationen am Inhalt eines Ergebnistyps färbt kein Test rot — Träger: `slice-178`
  bzw. `slice-147`; Trigger: Start dieses Slice bzw. von `slice-147`.
- `ProvisioningOrderState` (`open-iam-api`) und `OrderState` (`open-iam-provisioning`) führen dieselben Werte; keine
  Prüfung hält sie gleich — Träger: `wave-005-iam` mit der Umsetzung des Ports; Trigger: Start des ersten Slice, der
  `ProvisioningOrderPort` umsetzt.
- Fehlercodes der Governance, der Zielkonfiguration und der Bestandsaufnahme in `ErrorCode` (`SPEC-318`, `SPEC-408`
  Nr. 4 und Nr. 5, `SPEC-363`, `SPEC-364`, `SPEC-483` Nr. 7) — Träger: `wave-005-iam`; Trigger: Start des ersten Slice,
  der einen dieser Codes wirft. Die KDocs der Ports nennen bis dahin nur Codes, die `ErrorCode` führt.
- Die Angleichung von `TargetMapping` an `SPEC-452` und von `ProvisioningTarget` an `SPEC-450` — Träger: `wave-005-iam`
  und `wave-006-adapter` (§1); Trigger: Start des ersten Slice, der ein Feld der Abbildung braucht, das der Typ nicht
  führt.
- Die Prüfung der Portliste gegen die Fälle (Exit `2`) — Träger: `slice-147`; Trigger: Start von `slice-147`.
- Die Umsetzung der Ports in den vier Modulen — Träger: `wave-005-iam`.

**Spec-Lücken:** Der Architect hat L-1 bis L-10 in `SPEC-314` Nr. 8, `SPEC-311` Nr. 6 d), `SPEC-312` Nr. 3 c) und
Nr. 9, `SPEC-313` Nr. 1 und Nr. 2, `SPEC-364` Nr. 1 und Nr. 6, `SPEC-366` Nr. 11 und Nr. 12, `SPEC-341` Nr. 11 und
`SPEC-104` geschlossen; der Bau folgt dem Wortlaut (Operationen, Ergebnisse, `RoleDefinitionInput`, `ErrorCode` in
Ergebnissen, `version` der Berichte, `ExemptionState`). Es bleiben keine: Der Architect hat L-11 (Beispiel `B32`
gehört zu `ARCH-NEG-17`), L-12 (`old` und `new` als `List<TypedValue>?`) und L-13 (Typen der Rechte-Verträge)
entschieden.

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

**Vorbedingung der Fälle:** [`slice-148`](../done/slice-148-testkit-modul-der-iam-ports.md) liegt in `done/`:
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
  eine Lücke und braucht einen eigenen Slice — **Ausgang:** eingetreten; die Fälle der 13 Ports sind abgetrennt und
  liegen bei `slice-178`.
- Eine Operation oder ein Typ steht in der Spezifikation nicht oder nur in Prosa; sie wird als Spec-Lücke benannt, nicht
  erfunden — **Ausgang:** eingetreten und geschlossen; der Architect hat die Lücken L-1 bis L-13 festgelegt
  (Signaturen in `SPEC-311`, `-312`, `-313`, `-314`, `-341`, `-364`, `-366`, `-309`).
- [ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) ist `Proposed`: Das Beispiel `B32`
  zu den Namen in `constructs` folgt ihr, die Pflicht gilt erst mit ihrer Annahme — **Ausgang:** weiter offen; Träger:
  die Annahme der ADR; Trigger: ihre Annahme.
- Die Ergebnistypen der Ports hält allein `JAV-01`, und `ProvisioningOrderState` gleicht `OrderState` ungeprüft (§3,
  „Benannt statt gebaut“) — **Ausgang:** weiter offen; Träger: `slice-178` bzw. `slice-147`; Trigger: Start von
  `slice-178`.
- Die Spec-Lücke zu den drei Ports hatte keinen Träger, bevor der Architect sie annahm — **Ausgang:** eingetreten und
  geschlossen; `SPEC-366` Nr. 11 und Nr. 12, `SPEC-341` Nr. 11 legen sie fest.
- Fehlercodes der Governance, der Zielkonfiguration, der Bestandsaufnahme und der Aufträge stehen nicht in
  `ErrorCode`; `TargetMapping` gleicht `SPEC-452` nicht; `IdentityLifecycle`-nahe Verträge nach §3 —
  **Ausgang:** weiter offen; Träger: `wave-005-iam` (Halbsatz der Roadmap beim Planner); Trigger: Start des ersten
  Slice, der den Port umsetzt.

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

Gegenstand: Die Fälle der 13 Ports gehen an `slice-178`, die Umsetzung der Ports an `wave-005-iam`, die Fehlercodes und
der Abstand von `TargetMapping` zu `SPEC-452` an `wave-005-iam` und `wave-006-adapter`.

- **Was hat funktioniert:** Bau (Implementer-Subagent), Review und Verifikation je in frischem Kontext, die
  Verifikation auf einer anderen Maschine als der Bauer. Das Muster von `slice-142` (Ports in `open-iam-api`,
  `JAV-01` mit Proxy und Reflection-Prüfung auf Voreinstellungen) trug; der Architect schloss die Lücken L-1 bis L-13
  nach dem Bau, die Signaturen folgen jetzt der Spezifikation. Die Verifikation fuhr 17 Mutationen, alle am Bau
  gefangen bis auf zwei Ergebnistypen, die als Grenze benannt sind. `make contract-test` führt 223 Fälle PASS. Beleg:
  Die drei Durchstich-Targets enden auf `main` (559849a0) mit Exit 0; `make gates` auf dem Closure-Stand mit Exit 0.
- **Was ging anders als geplant:** Die Spezifikation nannte für vier Ports keine Operationen; sie entstanden als
  Bau-Setzung und kamen nach dem Bau vom Architect. Der Review fand zwei Verträge (`MultiUserTargetPermissions`,
  `UnapprovedAssignments`), die `SPEC-309` festlegt und die fehlten, und ein Beispiel für die Portnamen in
  `constructs` ohne Fall; die Verifikation fand die Vertretung in der Ausgabe in anderer Form als die Spezifikation
  (`represented { identityId }`). Alles Code-Mögliche ist behoben.
- **Berichte:** [Review](../../../reviews/2026-12-04-slice-143-review.md),
  [Verifikation](../../../reviews/2026-12-04-slice-143-verifikation.md).
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert):** Ein Slice, der
  Ports aus Familien deklariert, deren Operationen die Spezifikation nur als Namen führt, legt die Lücke als Frage an
  den Architect vor dem Bau vor und baut die Signatur erst nach seiner Antwort; und eine Ausgabeform, die die
  Spezifikation als Objekt nennt (`represented { identityId }`), wird als eigener Typ gebaut, nicht als Feld einer
  Eingabeform. Es wurde nichts verkörpert, deshalb steht kein Feld `liegt in`.
- **Beobachtungs-Register (`../observations/`):** `BEO-ALL/dod-sagt-ungebautes-zu` (Verifikation V-3) und
  `BEO-ALL/tragende-stelle-ohne-fall` (Review F-1, Verifikation V-2) traten wieder auf; die Funde stehen als Datei unter
  `evidence/`.
- **Folge-Slices:** `slice-178` (Fälle der 13 Ports), `slice-147`; die übrigen Punkte stehen mit Träger und Trigger in
  §6.
- **Risiken aus §6:** siehe die Ausgänge dort.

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

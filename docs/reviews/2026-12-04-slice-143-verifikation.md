# Review-Report: slice-143 (Verifikation) — 2026-12-04

**Review-Art:** Verifikation (Modul 11) gegen DoD, Plan §1 bis §3 und §6 und die Spec-Stellen des Plans.

**Gegenstand:** slice-143 auf `origin/main`.

**Verifikation:** Maschine w1, andere Maschine als der Bauer (Bauer und Review waren Subagenten von w3). Rolle:
Verifier-Subagent.

**Stand:** Spitze `origin/main` = `dc991684`, geprüft in einem Wegwerf-Worktree (detached, jetzt sauber). Zuerst prüfte
ich `ddcd99f3`. Danach zog ich auf die Spitze nach: `0615a937` und `89fd015f` kamen dazu, mit dem Architect-Entscheid zu
L-11 bis L-13 und der Änderung an `Inventory.kt`.

**Belegstand:** `b652bb4c` ist Vorfahr von `origin/main`. Bau `b16cadfd`/`b652bb4c`, Review-Report
`2026-12-04-slice-143-review`.

**Eingang:** Plan slice-143 §1 bis §8 und die Spec-Stellen aus dem Auftrag. Dazu das Review (F-1 bis F-11) und die
Architect-Entscheide `86f63948`, `0615a937`, `89fd015f`.

**Nicht gefahren:** die drei Durchstiche und `make gates`. Das gemeinsame Gate-Nachweis-Verzeichnis blieb unberührt. Im
Hauptbaum habe ich nichts geändert. Kein Commit, kein Push.

**Skill:** keiner (Verifier-Rolle), Agenten-Typ `verifier`
**Modell:** Sonnet 5.5 (`claude-sonnet-5-5`) · **Datum:** 2026-12-04

> **Zitier-Form.** Dieser Report friert ein. Er zitiert Kennungen (`slice-143`, `SPEC-314`,
> [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog)), `make <target>` und Baseline-Stellen
> als Tag + Pfad in Inline-Code. Das Feld `Pfad` nennt den Stand des Laufs.

**Eingangs-Kontext:**

- Plan slice-143 §1 bis §8 und die Spec-Stellen aus dem Auftrag.
- Review-Report `2026-12-04-slice-143-review` (F-1 bis F-11) und die Architect-Entscheide `86f63948`, `0615a937`,
  `89fd015f`.
- [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) (Accepted),
  [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) (Proposed)
- `AGENTS.md` (Hard Rules)

---

## Sensoren (selbst gefahren, auf `dc991684`)

| Sensor | Ergebnis |
|---|---|
| `make docs-check-host` | Exit 0, 1488 Dateien, 0 Befunde |
| `make architecture-check` | Exit 0, 0 Befunde |
| `make architecture-fixtures` | Exit 0 (auch auf `ddcd99f3`: 32 Beispiele, 45 Befunde wie erwartet) |
| `make solid-check` | Exit 0, 0 Befunde |
| `make solid-fixtures` | Exit 0 (nur auf `ddcd99f3`) |
| `make stempel-check` | Exit 0 |
| `make test` | Exit 0, 42 von 44 Einheiten übernommen, zwei per Stichprobe gefahren (`PASS`) |
| `make contract-test` | Exit 0 auf `ddcd99f3`: 223 Fälle `blf-testing`, 0 Fälle `open-iam-testing` (Bericht unter `build/reports/contract-test/contract-test.json`). `blf-api` und `blf-testing` sind bis `dc991684` unverändert, ich fuhr es nicht neu. |

Zeilen über 120 Zeichen: keine in den Kotlin- und Java-Dateien des Slice. Kein Gate prüft das (Mutation Z1/Z2 blieb
grün), das Review hält es. Suppression: keine im Diff (`@Suppress`, `@SuppressWarnings`, `noqa`, `nolint`).

## Bestätigte DoD-Zeilen

- **DoD 1 (bestätigt).**
  - Die 13 Ports stehen in `open-iam-api`: `RoleCatalogPort`, `RoleAssignmentPort`, `AccessOfferPort`,
    `AccessGrantPort`, `AccessRequestPort`, `SodExceptionPort`, `RecertificationPort`, `DeputyPort`, `AccessReportPort`,
    `ProvisioningOrderPort`, `InventoryPort`, `TargetAdoptionPort`, `TargetMappingPort`.
  - Dazu die Verträge `MatchAttributeDirectory`, `DormancyRecorder`, `AssignmentRevision`, `MultiUserTargetPermissions`,
    `UnapprovedAssignments`.
  - `ProvisioningOrders.kt` importiert nichts aus `Provisioning.kt` und kein `FieldKey`. `Provisioning.kt` ist
    unverändert.
  - `TargetMappingPort` trägt den vorhandenen `TargetMapping`. Der Abstand zu `SPEC-452` steht in Plan §3 „Gemessen vor
    dem Code“.
- **DoD 2 (bestätigt).**
  - Jeder Port nennt seine `SPEC-*`-Stelle im KDoc, jede Operation hat `SecurityContext` als ersten Parameter.
  - Keine Operation hat eine Voreinstellung (Probe `keineOperationTraegtEineVoreinstellung`, Mutation M03).
  - L-11 bis L-13 sind auf `dc991684` entschieden:
    - L-11: B32 gehört zu `ARCH-NEG-17`. Die Matrixzeilen 29 und 32 in `harness/sensors/architecture-check.md` und
      `SPEC-082` sagen das gleich.
    - L-12: `AssignmentChange.old` und `.new` sind `List<TypedValue>?`. Das passt zu `Inventory.kt` und `SPEC-364` Nr.
      3.
    - L-13: `Set<String>` und `Set<UUID>`. Das passt zu `RightsContracts.kt` und `SPEC-309` Nr. 8 f).
- **DoD 3 (gate-seitig bestätigt).** Alle von mir gefahrenen Sensoren sind grün, `make test` übernahm 42 Stempel. Den
  `make gates`-Lauf des Bauers nahm ich nicht in Anspruch. `stempel-check` und die Stempelübernahme decken den
  committeten Stand.
- **DoD 4, 5, 6, 7, 8, 9 und 10.** Offen, weil die Closure noch nicht geschrieben ist. §7 steht auf „offen bis zur
  Closure“. Die Risiken aus §6 haben noch keinen Ausgang. Bei Closure nachzuziehen ist das dritte Risiko („Spec-Lücke zu
  den drei Ports hat keinen Träger“): Es ist durch den Architect-Entscheid überholt.
- **Review F-1 bis F-11.**
  - F-1: behoben. Beispiel B32 liegt vor, Mutationen A1 und A2 färben rot.
  - F-2: behoben. `RightsContracts.kt` ist gebaut.
  - F-3: behoben. `AccessOfferPort` und `ResumeItem` sind bereinigt, die Spec hat die Lücken geschlossen.
  - F-4: behoben. Alle Codes in Backticks außer `RETRIES_EXHAUSTED` stehen in `ErrorCode`. `RETRIES_EXHAUSTED` ist als
    „kein `ErrorCode`“ ausgewiesen.
  - F-5: behoben. Das Test-KDoc sagt „allein für diese dreizehn Ports“.
  - F-8, F-10, F-11: behoben.
  - Ohne Ausgang geblieben: F-6, F-7, F-9 (siehe V-3 und V-4).

## Soll-Ist-Vergleich der Signaturen (Zeile für Zeile gegen den Wortlaut der Spec)

Die Spec-Stellen: `SPEC-314` Nr. 8 a) bis e), `SPEC-311` Nr. 6 d), `SPEC-312` Nr. 3 c) und Nr. 9, `SPEC-313`, `SPEC-364`
Nr. 1/6, `SPEC-366` Nr. 11/12, `SPEC-341` Nr. 11, `SPEC-436`, `SPEC-408`, `SPEC-483`, `SPEC-412`, `SPEC-423`,
`SPEC-424`, `SPEC-104`.

- **Namen `get`/`list`:** stimmen bei `RoleCatalogPort`, `AccessOfferPort`, `AccessRequestPort`, `DeputyPort`,
  `RecertificationPort.get`.
- **Definition-Inputs:** stimmen. `RoleDefinitionInput` und `AccessOfferDefinitionInput` haben `approvalRequired`,
  `approvalStages` und `identityKinds` nullbar. `proposed` im Ergebnis ist vollständig.
- **`conflicts.exceptions`:** stimmt. `exceptions[] { exceptionId, state, validUntil }`.
- **`version`:** bei `AccessReportEntry` (`Long?`, `PREEXISTING` ohne) und `CampaignReportItem` vorhanden.
- **`expectedVersion` bei `RecertificationPort.decide`:** gilt der Position, so auch im KDoc.
- **`BundleWithdrawal`:** `withdrawn: List<UUID>` und `unchanged: List<{requestId, state}>`.
- **`AccessReportFilter`:** ein Typ mit drei nullbaren Feldern. „Genau ein Feld“ steht im KDoc, der Typ prüft es nicht.
  Das ist so gewollt.
- **`InventoryReport { runId, entries }`:** stimmt.
- **`AccountExemptionView`:** Feldmenge laut `SPEC-364` Nr. 1 ohne `tenantId`, `keyId`, `accountMac`, `matchMac`.
  `state` ist `ACTIVE | ENDED`.
- **Feldtypen:**
  - UUID: alle Kennungen, auch `targetId` eines Zugriffs.
  - Text: `packageId`, `sodRuleId`, `relationTypeId`, `definitionId`, `rulePackageVersion`, `decisionId`, `cursor`.
  - `Actor`: `origin.principal`.
  - `ActorRecord`: `requestedBy`, `decidedBy`, `requester`, `grantedBy`, `createdBy`, `startedBy`, `approvedBy`,
    `appointedBy`, `endedBy`.
  - `CauseSet` und `ErrorCode`: `lastErrorCode`, `ResumeItem.code`, `BundleItemErrors.errors`. `lastReasonCode` ist
    Text.
- **Teile:** größter Port ist `AccessRequestPort` mit 10 Operationen. Der Test hält ≤ 11 über `NEW_PORTS`.
- **`.a-check.yml` `constructs`:** alle 12 neuen Namen stehen drin. `ProvisioningOrderPort` stand schon dort.

## Mutationen (nachgefahren: 24)

Im Wegwerf-Worktree auf dem committeten Stand, mit einem eigenen Lauf nur für `:open-iam-api:test`. Nach jeder Mutation
`git checkout` der Datei.

| ID | Mutation | Ergebnis |
|---|---|---|
| M01 | `@JvmInline` an `TenantId` (mit Wertgleichheit) | rot, Übersetzung (`blf-api`); als Wegfall der Gleichheit `M01b` rot, `compileTestJava` |
| M02 | `suspend` an `RoleCatalogPort.get` | rot, `compileTestJava` |
| M03 | Voreinstellung bei `AccessReportPort.byRole` | rot, `keineOperationTraegtEineVoreinstellung` |
| M04 | zwei Operationen mehr an `AccessRequestPort` (12 und 11) | rot, `keinPortTraegtMehrAlsElfOperationen`, `accessRequestPort` |
| M05 | Überladung `RoleCatalogPort.get` ohne Aufruf (Name+Signatur, slice-142 V-8) | rot, `roleCatalogPort` |
| M06 | `Long` zu `Int` bei `RoleCatalogPort.withdraw` | rot, `compileTestJava` |
| M07 | viertes Feld an `AccessReportFilter` | rot, `compileTestJava` |
| M08 | `TenantId.equals` immer falsch (slice-142 V-7) | rot, `tenantIdIsAClassWithValueEquality` |
| M09 | `Set<String>` zu `List<String>` in `UnapprovedAssignments` | rot, `compileTestJava` |
| M10 | Operation ohne Aufruf an `AccessGrantPort` | rot, `accessGrantPort` |
| M11 | `commandId` bei `DeputyPort.end` entfernt | rot, `compileTestJava` |
| M12 | `context` bei `AccessOfferPort.get` entfernt | rot, `compileTestJava` |
| A1 | `DeputyPort` aus `constructs` | rot, `make architecture-fixtures` Exit 2 (B32 Zeile 7) |
| A2 | `TargetMappingPort` aus `constructs` | rot, Exit 2 (B32 Zeile 14) |
| B1 | B32: Schnittstelle `InventoryPort` gelöscht | rot, Exit 2 (Befund fehlt) |
| L1 | `@Suppress("MagicNumber")` an `AccessGrantPort` | rot, `make solid-check` (1 FAIL) |
| L2 | `AccessGrantPort` mit 12 Operationen | rot, `make solid-check` (1 FAIL) |
| S1 | Parameter `assignmentId` umbenannt (`assignmentId2`) | überlebt |
| S2 | `AccessReportEntry.version` entfernt | überlebt |
| S3 | `SodConflictView.exceptions` entfernt | überlebt |
| A3 | `ProvisioningOrderPort` aus `constructs` | überlebt (kein Beispiel nennt den Namen) |
| Z1 | Zeile von 125 Zeichen in `src/main`, `make docs-check-host` | überlebt, kein Gate |
| Z2 | dieselbe Zeile, `make solid-check` | überlebt, kein Gate |

Gewertet als Bestätigung: 17 Mutationen rot (mit M01b ist die `TenantId`-Probe doppelt belegt). S1 bis S3, A3, Z1 und Z2
sind überlebende Mutationen und gehören in die Findings (V-1, V-2, V-4, V-5).

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Träger der Fälle der 13 Ports unaufgelöst. Plan §3 „Benannt statt gebaut“ nennt als Träger „`slice-152` und die Folge-Slices der Welle“ und als Trigger „`slice-148` liegt in `done/`“. `slice-152` trägt laut Ziel nur `TGT-CT`, `REF-CT`, `SRC-CT` und `ISO-08`/`ISO-09` der Driving Adapter von IAM. Die Wellentabelle `wave-002-ports.md` Zeile 120 nennt es ebenso. Die Use-Case-Ports von Zugriff, Governance und Provisionierung kommen darin nicht vor. `slice-148` §3 nennt umgekehrt `slice-143` als Träger der Fälle, `slice-143` liefert aber keinen. Kein Slice in `open/` oder `next/` trägt sie. Die Kennung `PORT-CT` aus Plan §3 steht nirgends sonst im Repo (`git grep`). Ein Beleg dieser Ports ist deshalb auf Typen und Aufrufbarkeit beschränkt (`JAV-01`). Kein Test hält die Ergebnistypen: S2 und S3 überleben. | Modul 5 (Benannt statt gebaut: Träger und Trigger), `slice-148` §3, `wave-002-ports.md` Z. 120 | Plan slice-143 §3 · „Die Fälle der Ports und ihre Doubles (u. a. `ISO-08`, `ISO-09`, `PORT-CT` …)“; `slice-148` §3; `slice-152` §1 | ja (`git grep PORT-CT`, Abgleich) | Träger ohne Zusage (gleiche Klasse wie slice-142 V-3, V-6) |
| V-2 | LOW | Die Ergebnistypen sind durch keine Maschine gehalten. S2 (`AccessReportEntry.version` entfernt) und S3 (`SodConflictView.exceptions` entfernt) überleben `make test` auf `open-iam-api`. Der einzige Test, `JavaCallersTest`, hält Operationen und Parametertypen, keine Felder der Ergebnisse. S1 zeigt, dass Parameternamen und Reihenfolge gleicher Typen auch ungehalten bleiben. Das ist die Grenze von `JAV-01` und kein Fehler des Slice. Die Signaturstand-Ablage (`slice-147`) nennt das Plan §3 als „benannt“. | AGENTS.md §3.7 (Grenze benennen), Plan §3 „Benannt statt gebaut“ (Signaturstand: `slice-147`) | `JavaCallersTest.java` (Test-KDoc „Grenze“), Mutation S2/S3 | ja (Mutation) | Tragende Stelle ohne Fall |
| V-3 | LOW | Plan-Wortlaut hängt an einem Artefakt, das es nicht gibt. DoD 1 sagt „der Abstand dieses Typs zu `SPEC-452` steht im Bericht“, DoD 2 „Je Port nennt der Bericht die `SPEC-*`-Stelle jeder Operation“. Plan §3 führt keine Berichtstabelle. Der Abstand steht in „Gemessen vor dem Code“, die Stelle je Port im KDoc. Mehrere Operationen tragen keine eigene Stelle: `RoleCatalogPort.change`, `AccessOfferPort.list`, die meisten Operationen von `TargetMappingPort` und `TargetAdoptionPort`, `ProvisioningOrderPort.releasableTargets`. Review F-6 blieb ohne Ausgang. Was der Verifier hier bestätigt, ist nicht das, was der Wortlaut zusagt. Eine DoD-Zeile, die zusagt, was die Slice nicht liefert, ist ein Befund an der DoD, nicht am Code. | Verifier-Skill (DoD gegen „Benannt statt gebaut“), Review F-6 | Plan §2 Zeilen 1 und 2 | ja (Abgleich) | DoD-Zusage ohne Träger |
| V-4 | LOW | Review-INFO F-7 und F-9 ohne Ausgang. F-9: Der Kopf „Berührte Spec-Stellen“ nennt zwölf Stellen, Plan §3 und der Code stützen sich zusätzlich auf `SPEC-413`, `-423` bis `-425`, `-436`, `-363`, `-364`, `-408`, `-104`, `-181`. F-7: `ProvisioningOrderState` führt dieselben sieben Werte wie `OrderState` in `open-iam-provisioning`, keine Prüfung hält beide gleich. Beides war an den Planner adressiert und steht unverändert. Dazu fügt A3 ein Detail hinzu: Streicht jemand `ProvisioningOrderPort` aus `constructs`, bleibt `make architecture-fixtures` grün, kein Beispiel nennt den Namen. Der Name stand vor dem Slice in der Liste und ist nach Plan §3 nicht „neu“, [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) ist `Proposed`. | Review F-7, F-9; [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 1 | Plan Kopf „Berührte Spec-Stellen“; `ProvisioningOrders.kt`; `.a-check.yml` Z. 325 | ja (A3) | Offene INFO ohne Ausgang |
| V-5 | LOW | Ein Fall der Spec nennt eine Form, die der Code anders führt. `SPEC-312` Nr. 6: Der Bericht führt „bei Vertretung `represented { identityId }`“. `CampaignReportItem` führt `representedIdentityId: UUID?`. `SPEC-313` Nr. 2 dagegen nennt für `lastRecertification` und `approvers` `representedIdentityId`, und `CampaignItem` führt `represented: Representation?`. Die Spec ist an dieser Stelle uneinheitlich. Der Bau folgt keinem der beiden Wortlaute beim Bericht der Kampagne; weder das KDoc noch der Plan führen die Wahl als Lücke. | AGENTS.md §3.7 (Grenze), `SPEC-312` Nr. 6, `SPEC-313` Nr. 2 | `Recertification.kt` · „`val representedIdentityId: UUID?`“ in `CampaignReportItem`; `spec/specification.md` SPEC-312 Nr. 6 | nein (Lesart; Entscheid des Architects) | Geratene Stelle ohne Grenze im KDoc |
| V-6 | INFO | Durchstich-Beleg nicht im Repo. Der Plan enthält keinen Hinweis auf `make durchstich`, `-keycloak`, `-ganzer-weg`. Der Beleg „Exit 0 auf `b652bb4c`“ liegt nur im Handoff des Bauers. `b652bb4c` ist Vorfahr von `origin/main` (`git merge-base --is-ancestor`). Ob die drei Läufe dort Exit 0 hatten, habe ich nicht geprüft (Auftrag: nicht fahren). Der Beleg gehört in die Closure-Notiz §7. | AGENTS.md §6 (Beleg mit Commit), [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) | Plan §7 (offen) | nein | Beleg ohne Artefakt |
| V-7 | INFO | Nicht-Markdown seit `b652bb4c` bis `dc991684` (ohne `stempel/`), so wie es der Auftrag verlangt: **Slice-143 (`2cb87021`, `aff5cdd6`, `47ae9d46`, `89fd015f`):** 16 Dateien `open-iam-api/src/main/kotlin/.../iam/api/` (`AccessBundles.kt`, `AccessContracts.kt`, `AccessGrants.kt`, `AccessOffers.kt`, `AccessReports.kt`, `AccessRequests.kt`, `Deputyships.kt`, `Inventory.kt`, `MatchAttributes.kt`, `ProvisioningOrders.kt`, `Recertification.kt`, `RightsContracts.kt`, `RoleAssignments.kt`, `RoleCatalog.kt`, `SodExceptions.kt`, `TargetConfiguration.kt`), `JavaCallersTest.java`, `tools/repo/architecture-fixtures.sh`, `B32PortNamen.kt`, `tools/repo/architecture/beispiele/erwartet.txt`. **Fremde Slices:** `gradle.sh` (nur Kommentar) und `contract-test-probe.sh` (`slice-148`); `PolicyQuery.kt` in `blf-api` samt zehn Dateien in `blf-testing` (`slice-162`). Kein Code außerhalb von `open-iam-api` und `tools/repo/architecture*` nennt die neuen Typen (`git grep`); `PolicyQuery` hat keinen Nutzer in `referenzanwendung`, `iam` oder `blf` außer `blf-api` und `blf-testing`. Die Durchstiche laufen über `referenzanwendung`. Die Dateien nach `b652bb4c` sind damit nicht auf dem Laufzeitpfad der Durchstiche. Der Beleg deckt den heutigen Stand dem Argument nach, nicht durch einen Lauf. Wer es durch einen Lauf decken will, fährt die drei Targets auf `dc991684`. | [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) | Dateiliste oben | ja (`git grep`, `git diff`) | Belegstand ≠ Stand |
| V-8 | INFO | `[ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md)` ist `Proposed`, B32 und `architecture-fixtures.sh` berufen sich darauf (wie B20 bis B31). Kein neuer Befund, nur genannt. | AGENTS.md §3.5 | `tools/repo/architecture-fixtures.sh` Kommentar „nach [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 1“ | ja | ADR-Stand |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Sicherheitskontext als erster Parameter, jede Operation der 13 Ports | ohne Befund |
| Keine Voreinstellung (`$default`, `DefaultImpls`) | ohne Befund (M03 rot) |
| `suspend`, `@JvmInline`, Operation ohne Aufruf, Überladung (Name+Signatur) | ohne Befund (M01b, M02, M04, M05 rot) |
| `TenantId` finale Klasse mit Wertgleichheit (`ea55b3cd`) | ohne Befund (M01b, M08 rot; `Context.kt` `class TenantId` ohne `open`) |
| Größe ≤ 11 Operationen je Port | ohne Befund (größter `AccessRequestPort` mit 10; L2 rot) |
| `JAV-01` über alle 13 Ports und fünf Verträge | ohne Befund |
| `InventoryPort`, `TargetMappingPort`, `TargetAdoptionPort`, `ProvisioningOrderPort` gegen `SPEC-366`/`-408`/`-483` | ohne Befund |
| `DormancyRecorder`, `AssignmentRevision` gegen `SPEC-341` Nr. 11 | ohne Befund |
| `MatchAttributeDirectory` gegen `SPEC-366` Nr. 12 | ohne Befund (`fun interface`) |
| `MultiUserTargetPermissions`, `UnapprovedAssignments` gegen `SPEC-309` Nr. 8 f) und die neue Typzeile | ohne Befund |
| `AccessGrantPort`, `DeputyPort`, `AccessOfferPort` gegen `SPEC-424` Nr. 4 a), `SPEC-412` Nr. 2, `SPEC-423` Nr. 2 | ohne Befund |
| `ErrorCode`-Token in den KDocs | ohne Befund (außer `RETRIES_EXHAUSTED`, richtig als „kein `ErrorCode`“ ausgewiesen) |
| Konjunktiv, abwesender Text, Chronik in KDoc und Test-KDoc (§3.7) | ohne Befund |
| Suppression (§3.2) | ohne Befund (L1 rot) |
| Zeilen ≤ 120 in `src/main` | ohne Befund |
| Gate-Lockerung (§3.6) | ohne Befund (`.a-check.yml` nur Verbote ergänzt) |
| Spec-Straten, ADR immutabel (§3.4, §3.5) | ohne Befund (Plan und Slice ändern `spec/` und ADRs nicht; die Architect-Commits tun es) |
| Träger Fehlercodes → `wave-005-iam`; `TargetMapping`-Angleichung → `wave-005-iam`/`wave-006-adapter`; `DormancyRecorder`/`AssignmentRevision` → `wave-005-iam` | ohne Befund (Roadmap Z. 38, 204, 205 mit Trigger) |
| Träger `IdentityLifecyclePort` | ohne Befund (gehört zu `slice-142`, Zeile in der Roadmap) |
| `ISO-08`/`ISO-09` → `slice-152` | **nein**, siehe V-1 (Treffer nur für Driving Adapter von IAM, nicht für die 13 Ports) |
| AGENTS.md §4 (Sensors-Zeile, Zahl aus Bestand) | ohne Befund (`harness/README.md` nennt „die Beispiele“ ohne Zahl; `harness/sensors/architecture-check.md` trägt Zeile 32) |
| Stempel (§3.8) | ohne Befund (`stempel-check` grün, committete Stempel übernommen) |
| Doku-Update | ohne Befund (`harness/sensors/architecture-check.md` Zeilen 29, 32) |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 (V-1) |
| LOW | 4 (V-2, V-3, V-4, V-5) |
| INFO | 3 (V-6, V-7, V-8) |

**Finding-Klassen dieses Laufs:** Träger ohne Zusage · Tragende Stelle ohne Fall · DoD-Zusage ohne Träger · Offene INFO
ohne Ausgang · Geratene Stelle ohne Grenze im KDoc · Beleg ohne Artefakt · Belegstand ≠ Stand.

## Verdikt

**Bestätigt:** Die 13 Ports und fünf Verträge stehen nach den Spec-Entscheiden (`86f63948`, `0615a937`, `89fd015f`,
`ea55b3cd`) in `open-iam-api`. Die Signaturen gleichen dem Wortlaut. Alle Sensoren, die ich fuhr, sind auf `dc991684`
grün. Zwölf der geforderten Mutationen sind übertroffen (17 rot).

**Vor der Closure zu klären:**
- **V-1 (MEDIUM, Planner):** Träger für die Fälle der 13 Ports benennen. Entweder einen Slice in `open/` oder `next/`
  anlegen oder `slice-152` §1 um die Ports erweitern. `PORT-CT` streichen oder in der Spec festlegen. `slice-148` §3
  gegen den Plan abgleichen.
- **V-3 (LOW, Planner):** DoD 1 und 2 auf das Gebaute ziehen („Bericht“ = Closure §7 oder KDoc).
- **V-4 (LOW, Planner):** F-7 und F-9 einen Ausgang geben, Kopf „Berührte Spec-Stellen“ vervollständigen.
- **V-5 (LOW, Architect):** Form von `represented` im Bericht der Kampagne entscheiden.
- **V-2, V-6, V-7 (INFO/LOW, Closure §7):** Grenze der Ergebnistypen als „benannt“ führen, Durchstich-Beleg samt
  Belegstand eintragen. Wer die drei Durchstiche auf `dc991684` gedeckt haben will, lässt sie dort fahren.

Merge-blockierend: V-1. Die übrigen Befunde blockieren nicht.

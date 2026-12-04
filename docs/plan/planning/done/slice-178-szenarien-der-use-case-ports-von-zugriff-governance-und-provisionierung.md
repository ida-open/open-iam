# Slice slice-178: Szenarien der Use-Case-Ports von Zugriff und Rollen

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
[LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog);
[LH-FA-39](../../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung);
[LH-FA-40](../../../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod);
[LH-FA-41](../../../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen);
[LH-FA-42](../../../../spec/lastenheft.md#lh-fa-42--rezertifizierung);
[LH-FA-43](../../../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte);
[LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen);
[LH-FA-47](../../../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte);
[LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten);
[LH-FA-52](../../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte);
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung);
[LH-FA-46](../../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten);
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) (Proposed),
[ADR-0067](../../adr/0067-port-module-und-domain-modelle.md).

**Berührte Spec-Stellen:** `SPEC-299` · `SPEC-304` · `SPEC-314` · `SPEC-308` · `SPEC-309` · `SPEC-310` · `SPEC-311` ·
`SPEC-312` · `SPEC-313` · `SPEC-341` · `SPEC-363` · `SPEC-364` · `SPEC-366` · `SPEC-408` · `SPEC-412` · `SPEC-423` ·
`SPEC-424` · `SPEC-436` · `SPEC-483`

**Verantwortlich:** Claude Code (Maschine w3, Zweig `slice-178`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Vier der dreizehn Use-Case-Ports von `open-iam-api` aus `slice-143` führen Contract-Szenarien in
`open-iam-testing`, die gegen ein vertragskonformes Testdouble laufen und unter eingespielter Verletzung rot werden:
`RoleCatalogPort`, `RoleAssignmentPort`, `AccessOfferPort` und `AccessGrantPort`. Die übrigen neun tragen `slice-194`
(`AccessRequestPort`, `SodExceptionPort`, `RecertificationPort`, `DeputyPort`, `AccessReportPort`) und `slice-195`
(`ProvisioningOrderPort`, `InventoryPort`, `TargetAdoptionPort`, `TargetMappingPort`).

`SPEC-299` Nr. 2 b) verlangt die Szenarien je Driving Port. `slice-143` baut allein Signaturen und Typen und nennt die
Fälle „benannt statt gebaut“ unter der Kennung `PORT-CT`, die keine Spezifikation führt; `slice-152` trägt `TGT-CT`,
`REF-CT`, `SRC-CT` und `ISO-08`, `ISO-09` der Driving Adapter von IAM, nicht diese Ports; `slice-148` legt das Modul an
und liefert keinen Fall. Der Slice trägt die Szenarien der vier Ports von Zugriff und Rollen. Er leitet sie aus
Wirkung und Fehlern des jeweiligen Abschnitts ab, nach dem Muster von `slice-162` (Fixture-Kennung `<KÜRZEL>-SC-nn`,
`portId` je
Port, Katalog der Verletzungen je Zusage); Kennungen und Formen, die die Spezifikation nicht festlegt, wählt der Plan
nicht, er nennt sie als Lücke an den Architect.

**Geliefert wurde Liefer-Punkt 1** (Zugriff und Rollen); die Liefer-Punkte 2 und 3 stehen unter „Benannt statt
gebaut“ in §3.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Signaturen und Typen der Ports — `slice-143`; der Slice startet erst, wenn sie in `done/` liegen.
- Das Modul `open-iam-testing`, `make contract-test` über beide Testkit-Module — `slice-148`.
- `TGT-CT`, `REF-CT`, `SRC-CT`, `ISO-08`, `ISO-09` und ihre Doubles — `slice-152`.
- Umsetzung der Ports in `open-iam-access`, `open-iam-governance`, `open-iam-provisioning` — `wave-005-iam`; die
  Szenarien laufen gegen Doubles des Testkits, nicht gegen eine Umsetzung.
- Die Angleichung von `TargetMapping` an `SPEC-452` und von `ProvisioningTarget` an `SPEC-450` — `wave-005-iam` und
  `wave-006-adapter`; Szenarien, die eine fehlende Operation verlangen, laufen erst mit ihr, ohne Stub, der ohne
  Verhalten antwortet (erfundener Vertrag).
- Fehlercodes der Governance, der Zielkonfiguration und der Bestandsaufnahme, die `ErrorCode` noch nicht führt —
  `wave-005-iam`; ein Szenario nennt nur Codes, die `ErrorCode` führt.
- Signaturstand und Vollständigkeit von `make contract-test` gegen die Portliste — `slice-147`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Zugriff und Rollen: je Port von `RoleCatalogPort`, `RoleAssignmentPort`, `AccessOfferPort` und `AccessGrantPort`
      ein Satz Szenarien mit Fixture-Kennung und `portId` (Tabelle in §3), grün gegen ein vertragskonformes Testdouble
      und rot gegen eines mit Verletzung (je Szenario mindestens eine, die es und die Szenarien färbt, die dieselbe
      Zusage oder denselben Aufbau prüfen, Katalog in `AccessCatalog`); was ein Szenario nicht prüft, steht als
      Teil-Vermerk im Bericht.
- Nicht Gegenstand dieses Slice, deshalb ohne Kästchen: Governance (`AccessRequestPort`, `RecertificationPort`,
  `DeputyPort`, `SodExceptionPort`, `AccessReportPort`) liegt bei `slice-194`, Provisionierung und Bestandsaufnahme
  (`ProvisioningOrderPort`, `InventoryPort`, `TargetAdoptionPort`, `TargetMappingPort`) bei `slice-195`.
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
| `iam/testing/open-iam-testing/src/main` | neu | Szenarien und die Fixture-Schnittstelle `AccessFixture` der vier Ports von Liefer-Punkt 1 |
| `iam/testing/open-iam-testing/src/test` | neu | Testdoubles im Speicher, Katalog der Verletzungen, Einstieg, Prüfung der Verletzungen; `ContractGateTest` nimmt die Ports auf |
| `harness/README.md`, `docs/developer/bauen-und-testen.md` | update | Zeile von `make contract-test` nennt die Szenarien ohne Zahl (`AGENTS.md` §4) |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

**Szenarien von Liefer-Punkt 1.** `portId` und Kürzel je Port: `role-catalog` (`ROL-SC`), `role-assignment`
(`ASG-SC`), `access-offer` (`OFR-SC`), `access-grant` (`GRT-SC`). Die Szenarien 01 bis 09 von `role-catalog` und
`access-offer` sind dieselben Abläufe des Änderungsvorschlags (`ChangeScenarios`); 10 und folgende tragen je Port die
Definition und die Besonderheit.

| Kennung | Zusage (Quelle) | Teil-Vermerk |
|---|---|---|
| `ROL-SC-01`, `OFR-SC-01` | Vorschlag `PENDING`, `CREATE` ohne lesbares Objekt, `UPDATE` und `DELETE` ohne Wirkung vor der Freigabe (`SPEC-308` Nr. 2, `SPEC-423` Nr. 2, Nr. 4) | — |
| `ROL-SC-02`, `OFR-SC-02` | `APPROVE` wirkt je Art, `REJECT` wirkt nicht, `decidedBy` und `decidedAt`, `requestedBy` bleibt (`SPEC-308` Nr. 2, Nr. 5) | — |
| `ROL-SC-03`, `OFR-SC-03` | zweite Person, Identität des Freigebenden, `REJECT` ohne Vier-Augen-Regel (`SPEC-308` Nr. 3 b), `SPEC-314` Nr. 3) | ohne Identität des Vorschlagenden, ohne eigene Rolle (`SPEC-308` Nr. 3 d)), ohne `OWN_ADVANTAGE_REJECTED` |
| `ROL-SC-04`, `OFR-SC-04` | Berechtigung je Operation vor der Aussage über Existenz (`SPEC-314` Nr. 2, `SPEC-126`) | — |
| `ROL-SC-05`, `OFR-SC-05` | Zustände, Rücknahme allein durch den Vorschlagenden (`SPEC-308` Nr. 2) | Code der Abweisung |
| `ROL-SC-06`, `OFR-SC-06` | höchstens ein offener Vorschlag je Objekt, je neues Objekt einer; ein zurückgenommener, abgelehnter oder angewendeter sperrt nicht (`SPEC-308` Nr. 2 a)) | Code der Abweisung |
| `ROL-SC-07`, `OFR-SC-07` | Reihenfolge Berechtigung, Existenz, Version, Zustand, Vier-Augen-Regel (`SPEC-308` Nr. 3) | Code von `propose` und `withdraw` bei falscher Version |
| `ROL-SC-08`, `OFR-SC-08` | `list` aufsteigend, seitenweise, Mandant (`SPEC-314` Nr. 8 e), `SPEC-300` Nr. 6) | — |
| `ROL-SC-09`, `OFR-SC-09` | `commandId`: Form, Wiederholung, anderer Inhalt, Geltung je Principal und je Operation (`SPEC-443` Nr. 1 bis 4) | — |
| `ROL-SC-10` | Definition einer Rolle, Voreinstellungen (`SPEC-308` Nr. 1) | Erweiterungen `x_`, Code der Abweisung |
| `ROL-SC-11` | `owners` nennt eine dritte Person, zum Vorschlag und zur Freigabe (`SPEC-308` Nr. 1 b), Nr. 3 c)) | Code der Abweisung |
| `ROL-SC-12` | `change` liefert den Vorschlag in `PENDING`, `APPLIED`, `REJECTED` und `WITHDRAWN` (`SPEC-314` Nr. 8) | — |
| `OFR-SC-10` | Definition eines Angebots, Voreinstellungen, Eindeutigkeit der Beziehungsart (`SPEC-423` Nr. 1) | Erweiterungen, `displayAttributeId`, Zielart, Code der Abweisung |
| `OFR-SC-11` | kein `APPROVE` bei eigenem Zugriff der Person des Freigebenden (`SPEC-423` Nr. 3 a)) | offene Anfrage, `SELF_APPOINTMENT_REJECTED`, `OWN_ADVANTAGE_REJECTED` |
| `ASG-SC-01` | `assign` direkt: Zustand, Beginn, Herkunft `DIRECT` (`SPEC-309` Nr. 1, 2, 4) | `causes`, Relation, erste Aktivierung |
| `ASG-SC-02` | Abweisungen der Schranke und Grenzen von Gültigkeit und Höchstdauer (`SPEC-309` Nr. 3, `SPEC-315` Nr. 1, 2) | Funktionstrennung, Vorteil, Mehrnutzerrechte, Code der Abweisung |
| `ASG-SC-03` | `revoke` beendet genau diese Zuweisung mit `REVOKED` (`SPEC-309` Nr. 5) | — |
| `ASG-SC-04` | Berechtigung je Operation (`SPEC-314` Nr. 2) | — |
| `ASG-SC-05` | `revoke`: Version, unbekannte und fremde Zuweisung (`SPEC-309` Nr. 5) | Code der Abweisung |
| `ASG-SC-06` | `commandId`: Wiederholung, anderer Inhalt, Geltung je Principal und je Operation (`SPEC-443` Nr. 2 bis 4) | Form der `commandId` |
| `ASG-SC-07` | `assignments` aufsteigend, seitenweise, je Identität und Mandant (`SPEC-314` Nr. 8 e)) | beendete Zuweisungen |
| `GRT-SC-01` | `revoke` beendet genau diesen Zugriff mit `REVOKED`, `SCHEDULED` wie `ACTIVE` (`SPEC-424` Nr. 4 a)) | Prüfung auf eigene Vorteile, Audit, Beziehung |
| `GRT-SC-02` | ohne nicht beendeten Datensatz keine Wirkung (`SPEC-424` Nr. 4 a)) | Code der Abweisung |
| `GRT-SC-03` | ohne `relation.delete` `ACCESS_DENIED` (`SPEC-424` Nr. 4 a), `SPEC-314` Nr. 2) | Bindung an Quellobjekt, Art und Ziel |
| `GRT-SC-04` | Berechtigung vor Version, falsche Version ohne Wirkung (`SPEC-126`) | Code der Abweisung |
| `GRT-SC-05` | `commandId`: Wiederholung, anderer Inhalt, Geltung je Principal und je Operation (`SPEC-443` Nr. 2 bis 4) | Form der `commandId` |

**Kopplungen im Katalog** (`AccessCatalog`): Eine Verletzung färbt mehr als ihr Szenario, wo andere Szenarien die
Wirkung zum Aufbau brauchen: `REVOKE_KEEPS_STATE` (fünf Szenarien von `role-assignment` und drei von `access-grant`,
sie beenden Zuweisungen als Aufbau), `LIST_ALL_IDENTITIES` (die Szenarien, die `assignments` lesen),
`PENDING_BLOCKS_CREATE` (die Szenarien mit mehreren offenen `CREATE`), `CREATE_APPLIED_AT_PROPOSAL` und
`UPDATE_APPLIED_AT_PROPOSAL` (die Szenarien, die nach `REJECT`, `WITHDRAWN` und `PENDING` „nicht lesbar“ bzw.
„bisheriger
Stand“ prüfen) und `VERSION_BEFORE_PERMISSION` von `access-grant` (`GRT-SC-05` fragt die Wiederholung mit anderer
Version,
deren Inhalt `COMMAND_ID_CONFLICT` vor der Version ist).

**Gegenbeispiele je Feld:** `ChangeScenarios` und die Szenarien 10 stellen je Attribut der Definition
(Berechtigungsname,
Stufe, Zahl der Zustimmungen, `owners`, `identityKinds`, Höchstdauer, Name, Beschreibung, Verantwortliche) einen Fall
auf
der Grenze und einen, der nur dieses Feld ändert; je Fall steht eine Verletzung im Katalog (`RoleRuleDefect`,
`OfferRuleDefect`). Der Vergleich der Person (`sameAsProposer`, `sameAsApprover`: zweiter Principal derselben Person)
trennt die Vier-Augen-Regel und die `owners`-Regel nach Principal von der nach Person. Nicht eingespielt: eine
Vier-Augen-Regel nach Person ohne den Vergleich des Principals, weil ein Principal ohne Identität schon vor ihr an
`IDENTITY_CONTEXT_MISSING` scheitert (gleichwertig).

**Mutationsprobe** (Wegwerf-Kopie des Stands, Szenario geändert, Gate `make test` des Moduls): (1) der Versuch von
`APPROVE` durch einen zweiten Principal derselben Person aus `ChangeScenarios.needsASecondPerson` entfernt: rot ist
`SAME_PERSON_MAY_APPROVE` bei `role-catalog` und `access-offer` (der Katalog verlangt rot, das Szenario färbt nicht
mehr); (2) `validTo` gleich `now` bei `validFrom` vor `now` in `ASG-SC-02` durch `now` minus eine Sekunde ersetzt: rot
ist
`TO_NOT_AFTER_NOW_ACCEPTED`; (3) die Prüfung der Zuweisung derselben Rolle bei einer anderen Identität in `ASG-SC-03`
entfernt: rot sind `REVOKE_ALL_OF_ROLE` und `LIST_ALL_IDENTITIES`. Vor der Probe (1) färbte die Entfernung nichts: Die
Verletzung `SAME_PERSON_MAY_APPROVE` schaltete auch den Vergleich des Principals ab; seitdem vergleicht sie allein den
Principal.

**Mutationsprobe der Nachträge** (Wegwerf-Kopie): Ohne den Aufruf einer anderen Operation mit derselben `commandId` in
`ROL-SC-09` bleibt `COMMAND_SHARED_BETWEEN_OPERATIONS` ungefärbt, ohne die vorgemerkte Zuweisung in `ASG-SC-02` bleibt
`ALLOWS_EXISTING_SCHEDULED` ungefärbt, ohne den Entscheid nach `REJECT` in `ROL-SC-06` bleibt
`PENDING_STAYS_AFTER_REJECT` ungefärbt; der Katalog-Test wird je rot.

**Benannt statt gebaut** (Träger: Punkt 2 `slice-194`, Punkt 3 `slice-195`, beide in `open/`; Trigger: die Closure
dieses Slice):

- Liefer-Punkt 2: `AccessRequestPort`, `RecertificationPort`, `DeputyPort`, `SodExceptionPort`, `AccessReportPort`
  (`SPEC-310`, `SPEC-311`, `SPEC-312`, `SPEC-313`, `SPEC-412`, `SPEC-436`). Grund: Der Umfang von Punkt 1 trägt den
  Lauf; die Doubles brauchen Anfrage-, Ausnahme-, Kampagnen- und Vertretungszustand und Zeitsteuerung.
- Liefer-Punkt 3: `ProvisioningOrderPort`, `InventoryPort`, `TargetAdoptionPort`, `TargetMappingPort` (`SPEC-363`,
  `SPEC-364`, `SPEC-366`, `SPEC-408`, `SPEC-483`, `SPEC-452`). Grund wie Punkt 2; `TargetMapping` nach `SPEC-452` läuft
  erst mit `wave-005-iam`, nicht davor (§1).
- In Punkt 1 (Träger `slice-197`, Trigger: Start von `slice-197`): die eigene Rolle des Freigebenden (`SPEC-308` Nr. 3
d)), Selbstbenennung und Vorteil (Nr. 3 e)),
  Mehrnutzer-
  und Service-Account-Rechte (Nr. 3 f), `SPEC-309` Nr. 8), `ROLE_IN_USE` (Nr. 4), Ruheeintrag, Neuberechnungsauftrag,
  Audit und Ereignisse (Nr. 5, `SPEC-314` Nr. 4, 5), der Weg über Objekt- und Relationsports (Nr. 6), `AssignmentGate`,
  Funktionstrennung der Zuweisung (`SPEC-309` Nr. 3 g) bis j)), Zeitsteuerung (`SPEC-315` Nr. 4 bis 7),
  `ACCESS_OFFER_IN_USE`,
  die Zugriffsschranke (`SPEC-424` Nr. 2 bis 3) und das Mandanten-Szenario von `access-grant`: sie brauchen Zustand,
  den `AccessFixture` nicht herstellt, oder Fehlercodes, die `ErrorCode` nicht führt (`wave-005-iam`).
- Die Fehlercodes, die `ErrorCode` nicht führt (`ROLE_DEFINITION_INVALID`, `ROLE_CHANGE_PENDING`,
  `ROLE_CHANGE_STATE_INVALID`, `UNIQUENESS_VIOLATED`, `ACCESS_OFFER_INVALID`, `IDENTITY_NOT_ASSIGNABLE`,
  `IDENTITY_KIND_NOT_ALLOWED`, `ROLE_APPROVAL_REQUIRED`, `ASSIGNMENT_ALREADY_EXISTS`, `ASSIGNMENT_VALIDITY_INVALID`,
  `ASSIGNMENT_DURATION_EXCEEDED`, `ROLE_NOT_ASSIGNED`, `ACCESS_NOT_GRANTED`): Träger `wave-005-iam`; die Szenarien
  prüfen
  die Abweisung ohne Zustandsänderung, die Doubles tragen den Code der Spezifikation in der Meldung von
  `SCHEMA_VALIDATION_FAILED`.

**Architect-Fragen** (Lücken der Spezifikation, die der Lauf nicht gewählt hat; Trigger: die Antwort des
Architect; die Form der Fixture (Nr. 1) passt zu Lücke 5 von `slice-183`, die sie nicht nennt): Träger offen
(Architect-Slice folgt nach der Verifikation).

1. Form der Mittel des Aufrufers für die Use-Case-Ports (`SPEC-299` Nr. 2 d)): `AccessFixture` ist Bau-Setzung dieses
   Slice (Identitäten, Zuordnung der Principals, Rollen, Angebote, Zugriffe, Beziehungsarten); die Berechtigung teilt
   `SecurityContext.permissions` zu (`SPEC-308` Nr. 8 nennt `call.permissions` der ausgelieferten Policy); für
   `relation.delete` mit Quellobjekt, Art und Ziel (`SPEC-424` Nr. 4 a)) fehlt ein Mittel.
2. Code von `withdraw` durch einen Principal, der nicht `requestedBy` ist (`SPEC-308` Nr. 2, `SPEC-423` Nr. 2), und ob
   `requestedBy` den Principal oder die Person meint; die Szenarien nehmen den Principal einer anderen Person.
3. Code von `propose` (`UPDATE`, `DELETE`) und `withdraw` bei falscher `expectedVersion` (`SPEC-308` Nr. 3 nennt
   `OBJECT_VERSION_CONFLICT` allein für `decide`).
4. Wert von `baseVersion` bei `UPDATE` und `DELETE` (`SPEC-308` Nr. 2); die Szenarien prüfen allein, dass es bei
   `CREATE`
   fehlt und sonst steht.
5. Geklärt, keine Lücke: `REJECT` durch den Vorschlagenden ist zulässig (`SPEC-308` Nr. 2 Tabelle: `REJECT` verlangt
   `role.change.approve`, die Vier-Augen-Regel gilt bei `APPROVE`); `ROL-SC-03` und `OFR-SC-03` halten es fest.
6. Berechtigung von `RoleCatalogPort.change` (`SPEC-314` Nr. 2 nennt keine); `ROL-SC-12` ruft mit allen drei.
7. Beginn und Schritt von `version` einer Zuweisung und eines Zugriffs (`SPEC-309` Nr. 1, `SPEC-424` Nr. 1); die
   Szenarien prüfen allein, dass der Entzug sie erhöht.
8. `origin.causes` einer direkten Zuweisung (`SPEC-309` Nr. 4, `SPEC-402`): Ursprünge und Handelnde sind nicht
   festgelegt; `ASG-SC-01` prüft sie nicht.
9. Code von `assign` bei unbekannter Rolle oder Identität (`SPEC-309` Nr. 3 b), c) verweist auf `SPEC-126`, das den Code
   von der Leseberechtigung des Typs abhängig macht); `ASG-SC-02` prüft die Abweisung ohne Code.
10. `assignments`: ob beendete Zuweisungen in der Liste stehen (`SPEC-314` Nr. 2 nennt „dieselben Zuweisungen wie der
    Bericht“, `SPEC-313` Nr. 2), und Voreinstellung und Obergrenze von `limit` (`SPEC-288`); `ASG-SC-07` nennt weder.
11. Reihenfolge von `IDENTITY_CONTEXT_MISSING` und Berechtigung bei einer entscheidenden Handlung (`SPEC-314` Nr. 3,
    `SPEC-443` Nr. 4 nennt Identität vor Berechtigung, `SPEC-126` Berechtigung vor Existenz); die Szenarien prüfen die
    Identität mit gegebener Berechtigung.
12. `proposed` bei `DELETE` und `roleId` bei `CREATE` (`SPEC-314` Nr. 8): ob ein Wert, der nicht stehen soll, abgewiesen
    wird; die Szenarien geben ihn nie an.
13. Geklärt, keine Lücke: Die Ordnung der Kennungen in Listen legt `SPEC-441` Nr. 4 e) fest (vorzeichenlose Folge der 16
    Bytes), `SPEC-314` Nr. 8 e) verweist darauf; die Szenarien lesen sie dort (`UNSIGNED_ID_ORDER`).
14. `UPDATE` mit abweichender `relationTypeId` (`SPEC-423` Nr. 1 b)): Lesart `OFR-SC-10`: Abweisung statt Ignorieren.
15. `assignments` einer unbekannten Identität im eigenen Mandanten (`SPEC-314` Nr. 8 e)): Abweisung oder leere Seite;
    `ASG-SC-07` liest die Abweisung. Die Identität eines anderen Mandanten folgt `SPEC-300` Nr. 6 (wie nicht vorhanden).

**Hinweis zum Träger:**
`docs/plan/planning/in-progress/slice-183-luecken-der-iam-vertragsfaelle-architect-entscheid-danach-faelle.md`
trägt im Kopf die Kennung `slice-182`, der Dateiname `slice-183`.

**Gelesen wurden** (nicht geändert): `SPEC-126`, `SPEC-299`, `SPEC-300` Nr. 6, `SPEC-308`, `SPEC-309`, `SPEC-314`
(Nr. 1 bis 4, 8), `SPEC-315` Nr. 1 bis 3, `SPEC-423`, `SPEC-424` Nr. 1 bis 4, `SPEC-443` Nr. 1 bis 4.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-148` und `slice-143` liegen in `done/` (Modul `open-iam-testing`, Typen der
Ports), und kein Slice, der dieselben Dateien in `open-iam-testing` ändert, liegt in `in-progress/`. Der Slice geht
`slice-147` voraus: `make contract-test` führt dann jeden Port der Liste mit Szenarien.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Ein Liefer-Punkt wächst über seine Ports hinaus, etwa weil die
  Doubles der Governance einen eigenen Aufbau brauchen; er trennt sich dann als eigener Slice.
- `in-progress` → `open` (blockiert — Carveout?): Eine `SPEC-*` der genannten Ports wird in Name, Operation oder Typ
  geändert, oder `slice-143` ändert eine Signatur nach.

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

- Der Slice wächst an der Grenze von drei Liefer-Punkten, weil dreizehn Ports zusammenkommen — **Ausgang:**
  eingetreten; der Slice trägt vier Ports, die übrigen neun liegen bei `slice-194` und `slice-195`.
- Ein Abschnitt nennt zu wenig Wirkung, um ein Szenario abzuleiten; das Szenario wäre eine Erfindung — **Ausgang:**
  eingetreten; die Lücken stehen in §3 als Fragen 1 bis 15, kein Szenario setzt sie als Wahrheit.
- Szenarien zu einer Operation, die eine Umsetzung braucht (`TargetMapping` nach `SPEC-452`), laufen erst mit ihr —
  **Ausgang:** weiter offen; Träger: `slice-195`; Trigger: Start von `slice-195`.
- Die Architect-Fragen aus §3 (Form der Mittel des Aufrufers, Codes bei `withdraw` und `propose`, `baseVersion`,
  Berechtigung von `change`, `version` bei Zuweisung und Zugriff, `origin.causes`, `assignments` und beendete
  Zuweisungen, Reihenfolge der Prüfungen, UPDATE mit abweichender `relationTypeId`, unbekannte Identität im eigenen
  Mandanten) — **Ausgang:** weiter offen; Träger: `slice-197` (Lücken der Rollen-, Zuweisungs-, Angebots- und
  Grant-Ports, Architect-Entscheid, danach Fälle); Trigger: Start von `slice-197`.
- Die Teile von Punkt 1, die Fixture-Zustand oder Fehlercodes brauchen, die `ErrorCode` nicht führt (`ROLE_IN_USE`,
  Selbstbenennung und Vorteil, Mehrnutzerrechte, Ruheeintrag, Audit, Ereignisse, `AssignmentGate`, Funktionstrennung
  der Zuweisung, Zeitsteuerung, `ACCESS_OFFER_IN_USE`, Schranke von `SPEC-424`, Mandanten-Szenario) — **Ausgang:**
  weiter offen; Träger: `slice-197`; Trigger: Start von `slice-197`.
- Die Doubles tragen für Codes, die `ErrorCode` nicht führt, `SCHEMA_VALIDATION_FAILED` mit dem Code der Spezifikation
  in der Meldung; die Szenarien prüfen die Abweisung ohne Zustandsänderung, keinen Code — **Ausgang:** weiter offen;
  Träger: Architect-Frage, Träger offen; Trigger: seine Antwort (Einträge in `ErrorCode`).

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

Gegenstand: Die Szenarien von Governance sowie Provisionierung und Bestandsaufnahme gehen an `slice-194` und
`slice-195`, die Lücken von Rollen, Zuweisung, Angebot und Grant an `slice-197`.

- **Was hat funktioniert:** Bau (Implementer-Subagent), Review und Verifikation je in frischem Kontext, die
  Verifikation auf einer anderen Maschine als der Bauer. `make contract-test` führt 384 Fälle PASS (`blf-testing` 330,
  `open-iam-testing` 54); `ViolationTests` prüft je Verletzung die Menge der roten Szenarien als Gleichheit und jedes
  Szenario ist durch mindestens eine Verletzung gedeckt. Die Verifikation fuhr vier Mutationen, die alle überlebten;
  sie haben jetzt Fälle und Verletzungen und sind rot gesehen. Beleg: Die drei Durchstich-Targets enden auf `main`
  (627a663f, Vorfahre des Closure-Stands; seither änderten sich allein Testkits, Doku und Stempel) mit Exit 0;
  `make gates` auf dem Closure-Stand mit Exit 0.
- **Was ging anders als geplant:** Der Plan nannte dreizehn Ports; gebaut sind vier, der Lauf war mit ihnen
  ausgelastet, die übrigen neun liegen bei `slice-194` und `slice-195`. Der Review fand eine Ordnung der Orakel mit
  Vorzeichen statt der vorzeichenlosen Bytefolge der Spezifikation, `change` nur in zwei von vier Zuständen geprüft und
  die Reihenfolge „Berechtigung vor Existenz“ nur für vier Operationen gehalten; die Verifikation fand die Geltung der
  `commandId` je Principal und je Operation, `SCHEDULED` und den abgelehnten Vorschlag ohne Fall. Alles Code-Mögliche
  ist behoben.
- **Berichte:** [Review](../../../reviews/2026-12-04-slice-178-review.md),
  [Verifikation](../../../reviews/2026-12-04-slice-178-verifikation.md).
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert):** Ein Orakel, das
  Kennungen ordnet, ordnet nach der Regel der Spezifikation (vorzeichenlose Bytefolge) und die Doubles vergeben
  Kennungen, an denen sich die Ordnungen unterscheiden; und eine Zusage „gilt je Principal und je Operation“ hat je
  Achse einen Fall, der nur diese Achse ändert. Es wurde nichts verkörpert, deshalb steht kein Feld `liegt in`.
- **Beobachtungs-Register (`../observations/`):** `BEO-ALL/tragende-stelle-ohne-fall` (Review F-2, F-3, F-4,
  Verifikation V-1 bis V-3) trat wieder auf; der Fund steht als Datei unter `evidence/`.
- **Folge-Slices:** `slice-194`, `slice-195`, `slice-197`; die übrigen Punkte stehen mit Träger und Trigger in §6.
- **Risiken aus §6:** siehe die Ausgänge dort.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen: `BEO-ALL/benannt-statt-gebaut-ohne-traeger`:
dieser Slice ist der Träger, den `slice-143` §3 ohne Zusage nannte; `BEO-ALL/dod-sagt-ungebautes-zu` (verkörpert): die
DoD sagt nur zu, was die Abschnitte tragen; `BEO-ALL/tragende-stelle-ohne-fall` (verkörpert): je Zusage ein Fall mit
Einbau im Katalog; `BEO-ALL/szenario-der-nachweisliste-ohne-fall`: die Szenarien je Port werden gegen die Fälle gelesen;
`BEO-ALL/abschliessende-liste-unvollstaendig`: die Portliste ist die geschlossene Liste aus `SPEC-279` Nr. 1.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

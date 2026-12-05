# Slice slice-195: Szenarien von ProvisioningOrderPort (read, list, decide), TargetMappingPort und TargetAdoptionPort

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
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung);
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) (`Proposed`),
[ADR-0067](../../adr/0067-port-module-und-domain-modelle.md).

**Berührte Spec-Stellen:** `SPEC-483` · `SPEC-363` · `SPEC-364` · `SPEC-366` · `SPEC-408` · `SPEC-452` · `SPEC-299` ·
`SPEC-304`

**Verantwortlich:** Claude Code (Maschine w3, Zweig `slice-195`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `ProvisioningOrderPort` (`read`, `list`, `decide`), `TargetMappingPort` und `TargetAdoptionPort` von
`open-iam-api` aus `slice-143` führen Contract-Szenarien in `open-iam-testing`, die gegen ein vertragskonformes
Testdouble laufen und unter eingespielter Verletzung rot werden. `InventoryPort` und die übrigen Operationen von
`ProvisioningOrderPort` (`resumeTarget`, `releasableTargets`, `confirmAccountRelease`) trägt `slice-204`.

`SPEC-299` Nr. 2 b) verlangt die Szenarien je Driving Port. `slice-178` hat allein Liefer-Punkt 1 (Zugriff und Rollen)
gebaut und Liefer-Punkt 3 unter „Benannt statt gebaut“ einem Folge-Slice zugewiesen; dieser Slice ist sein Träger,
`slice-194` der der Governance-Hälfte (Liefer-Punkt 2). Die Szenarien folgen dem Muster von `slice-178` (Fixture-Kennung
`<KÜRZEL>-SC-nn`, `portId` je Port, Katalog der Verletzungen je Zusage) und leiten sich aus Wirkung und Fehlern des
jeweiligen Abschnitts ab; Kennungen und Formen, die die Spezifikation nicht festlegt, wählt der Plan nicht, er nennt
sie als Lücke an den Architect. `TargetMappingPort` nach `SPEC-452` läuft erst mit `wave-005-iam`: Szenarien, die eine
fehlende Operation verlangen, laufen erst mit ihr, ohne Stub, der ohne Verhalten antwortet.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Signaturen und Typen der Ports — `slice-143`; der Slice startet erst, wenn sie in `done/` liegen.
- Das Modul `open-iam-testing`, `make contract-test` über beide Testkit-Module — `slice-148`.
- Die Szenarien von `RoleCatalogPort`, `RoleAssignmentPort`, `AccessOfferPort` und `AccessGrantPort` (Liefer-Punkt 1) —
  `slice-178`; er legt Form des Aufbaus (`AccessFixture`), Kürzel- und Katalogform fest, der Slice folgt ihr und
  erfindet keine zweite.
- Die Szenarien von `AccessRequestPort`, `DeputyPort`, `SodExceptionPort`, `RecertificationPort` und
  `AccessReportPort` — `slice-194`; die Ports sind getrennt lieferbar und teilen keinen Zustand der Doubles.
- Umsetzung der Ports in `open-iam-governance` und `open-iam-provisioning` — `wave-005-iam`; die Szenarien laufen
  gegen Doubles des Testkits, nicht gegen eine Umsetzung.
- Die zwölf Architect-Fragen aus `slice-178` §3 und was beim Ableiten dieser Szenarien an Lücken der Spezifikation
  hinzukommt — sie gehen nach der Verifikation von `slice-178` als Architect-Slice an den Planner; dieser Slice nennt
  sie in §6 als offen und wählt keine Antwort (erfundener Vertrag). Frage 1 (Form der Mittel des Aufrufers) ist mit
  Lücke 5 von `slice-183` verwandt (Form des Aufbaus für Driving Adapter).
- Fehlercodes, die `ErrorCode` noch nicht führt — `wave-005-iam`; ein Szenario nennt nur Codes, die `ErrorCode` führt.
- Signaturstand und Vollständigkeit von `make contract-test` gegen die Portliste — `slice-147`.
- Die Angleichung von `TargetMapping` an `SPEC-452` und von `ProvisioningTarget` an `SPEC-450` — `wave-005-iam` und
  `wave-006-adapter`; ein Szenario, das eine fehlende Operation verlangt, läuft erst mit ihr.
- `TGT-CT`, `REF-CT`, `SRC-CT`, `ISO-08`, `ISO-09` und ihre Doubles — `slice-152`; `slice-183` trägt deren Lücken.
- Die Szenarien von `InventoryPort`, `resumeTarget`, `releasableTargets` und `confirmAccountRelease` — `slice-204`; der
  Lauf trägt sie nicht, sie brauchen einen eigenen Aufbau für Konten, Läufe, Löschzustand und Freigaben.

**Keine Mindestzahl.** Ein Slice mit *einem* echten Ausschluss ist besser als
einer mit vier erfundenen; die vier Klassen sind ein Suchraster, keine
Ausfüll-Liste. Suchreihenfolge: Was übernimmt ein **Folge-Slice** (mit
Kennung — und die Kennung muss den Punkt auch annehmen)? Was bleibt als
**Bestand** bewusst stehen (mit Begründung)? Was wäre ein **anderer Vorgang**?
Welche **Schicht** rührt der Slice nicht an?

Was hier steht, ist die Grenze, an der ein wachsender Slice sich messen lässt:
Wer später etwas mitnimmt, das hier ausgeschlossen war, hat den Plan
**geändert**, nicht nur ergänzt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Auftrag: `read`, `list` und `decide` von `ProvisioningOrderPort` mit Fixture-Kennung `POR-SC-nn` und `portId`
      (Tabelle in §3), grün gegen ein vertragskonformes Testdouble und rot gegen eines mit Verletzung (je Szenario
      mindestens eine, die es und die Szenarien färbt, die denselben Aufbau prüfen); was ein Szenario nicht prüft,
      steht als Teil-Vermerk im Bericht.
- [x] Erstübernahme: ebenso `TargetAdoptionPort` (`ADP-SC-nn`).
- [x] Abbildung: ebenso `TargetMappingPort` (`MAP-SC-nn`), soweit die Szenarien ohne die Angleichung an `SPEC-452`
      laufen.
- Nicht Gegenstand dieses Slice, deshalb ohne Kästchen: `InventoryPort` und die Operationen `resumeTarget`,
  `releasableTargets` und `confirmAccountRelease` liegen bei `slice-204`.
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
| `iam/testing/open-iam-testing/src/main` | neu | Fixtures (`TargetConfigFixture`, `ProvisioningOrderFixture`) und Szenarien von `ProvisioningOrderPort`, `TargetMappingPort`, `TargetAdoptionPort` |
| `iam/testing/open-iam-testing/src/test` | neu und update | Testdoubles im Speicher, Kataloge der Verletzungen; `ContractGateTest`, `MemoryContracts`, `ViolationTests` nehmen die Ports auf; `GovernanceCatalog.numbers` wird `internal` |
| `harness/README.md`, `docs/developer/bauen-und-testen.md` | update | Zeile von `make contract-test` nennt die Ports ohne Zahl (`AGENTS.md` §4) |
| `docs/plan/planning/open/slice-204-*.md` | neu | Träger der Operationen, die dieser Slice nicht fährt |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

### Gebaut

**Aufbau.** `TargetConfigFixture` (Mandant A: Ziele mit und ohne automatische Erstübernahme, eine gültige Abbildung je
Nummer) und `TargetConfigSubject` tragen beide Ports, weil `SPEC-408` Nr. 2 d) die offene Änderung über beide Arten
zählt und Nr. 3 die Art je Kennung trennt; der Aufbau führt keinen Worker, eine Neuableitung bleibt `RUNNING`.
`ProvisioningOrderFixture` legt Aufträge im Mandanten A an (Zustand, Ursachencode, Zähler, Alter, ob die Policy das
Quellobjekt lesbar macht). Die Szenarien von `TargetMappingPort` (`portId` `target-mapping`, `MAP-SC`) und
`TargetAdoptionPort` (`target-adoption`, `ADP-SC`) teilen eine Menge (`TargetChangeScenarios`, je Art mit den
Berechtigungen aus `SPEC-408` Nr. 4); `ProvisioningOrderPort` führt `provisioning-order` (`POR-SC`).

| Szenario | Zusage (Quelle) | Gegenbeispiel im Fall |
|---|---|---|
| `MAP-SC`/`ADP-SC` 01 Vorlegen | Änderung `PENDING`, `baseVersion`, `requestedBy`, `requestedAt`; wirksamer Stand bleibt (`SPEC-408` Nr. 1, 2) | Stand und `readDerivation` vor Freigabe, andere Art, anderes Ziel |
| 02 Freigeben, Ablehnen | `APPLIED` mit Version `baseVersion` + 1, Neuableitung `RUNNING`; `REJECTED` ohne Wirkung (Nr. 5 c), 7) | Ablehnung ändert Stand nicht, zweite Freigabe auf Version 2 |
| 03 Zweite Person | Bedingung `SPEC-348` Nr. 2, `FOUR_EYES_VIOLATION`, `IDENTITY_CONTEXT_MISSING` (Nr. 6 a)) | derselbe Principal, zweiter Principal derselben Identität, ohne Identität, Art, Zustand, `REJECT` |
| 04 Berechtigung | je Operation Berechtigung der Art vor Ziel und Änderung (Nr. 4, 5) | Berechtigung der anderen Art, unbekannte Kennung, Mandant B, je Operation |
| 05 Zustände | Übergänge nur nach Nr. 4; `WITHDRAW` allein durch `requestedBy`, Zustand vor Urheber (Nr. 5 d)) | jeder Folgeübergang aus jedem Endzustand |
| 06 Eine offene Änderung | je Ziel eine `PENDING` über beide Arten (Nr. 2 d)) | andere Art, anderes Ziel, nach jedem Ausgang |
| 07 Prüfreihenfolge | Berechtigung, Ziel, Version, offene Änderung; Änderung, Version, Zustand, Bedingung, Person (Nr. 5) | je Paar zweier Fehler |
| 08 `commandId` | Form, Wiederholung, Inhalt, je Principal und Operation (`SPEC-443` Nr. 1 bis 4) | je Operation |
| 09 Neuableitung lesen | jüngste je Art, `limit` (Nr. 7 d)), `resumeDerivation` ohne Fehleinträge | Art, Grenzwerte, ohne Identität |
| `ADP-SC` 10 Ausschalten | sofort, Version, offene Änderung `EXPIRED`, Abbildung bleibt (Nr. 4 a)) | schon aus, offene Abbildung, Form der `commandId` |
| `ADP-SC` 11 Ziel ohne Erstübernahme | `CONNECTOR_CONFIGURATION_INVALID` vor Version und offener Änderung (Nr. 5 a), f)) | Ziel mit Erstübernahme |
| `POR-SC` 01 `read` | Sicht; unbekannt, fremder Mandant, nicht erlaubt nicht unterscheidbar (`SPEC-483` Nr. 1 bis 3) | je Feld, je Fall der Abweisung |
| 02 `list` | Filter zugleich, aufsteigend nach `orderId` (vorzeichenlos), nicht erlaubte fehlen, `restrictedToReadable` (Nr. 4) | je Angabe des Filters, Mandant B |
| 03 Seiten | `limit` zählt erlaubte, `nextCursor` nur bei weiterem erlaubtem; Grenzen (`SPEC-288`) | genau `limit`, folgender nicht erlaubter, 105 Aufträge |
| 04 `decide` | `RESUME`, `DISCARD`, `RENEW` mit Wirkung; Zustand; Ursachencode; überholt (`SPEC-119` Nr. 3, `SPEC-483` Nr. 5) | je Zustand, je Ursachencode, jüngster des Paars |
| 05 Prüfreihenfolge | Version, Zustand, Bedingung, eigene Person, Ursachencode (`SPEC-483` Nr. 5, `SPEC-119` Nr. 3 b), e)) | je Paar zweier Fehler, Art, Zustand der Identität |
| 06 `commandId` | wie `MAP-SC` 08 | je Principal, Inhalt, Form |

Quellen sind `SPEC-408`, `SPEC-483`, `SPEC-119` Nr. 3, `SPEC-348`, `SPEC-443`, `SPEC-288`, `SPEC-366` Nr. 2,
`SPEC-299` Nr. 2 und `SPEC-304`. `SPEC-452` bestimmt allein den Inhalt, den `TargetMappingPort` führt; die Fixture
liefert die Abbildung, ihre Prüfung ist nicht Gegenstand.

**Gelesen wurden (nicht geändert):** `SPEC-119`, `SPEC-288`, `SPEC-314` Nr. 8 e), `SPEC-348`, `SPEC-443`; das
Lastenheft [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) und
[LH-FA-46](../../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) über die
Verweise der Abschnitte.

**Gegenbeispiel je Zusage.** Der Katalog der Verletzungen (`TargetConfigCatalog`, `ProvisioningOrderCatalog`) färbt je
Verletzung genau die Szenarien rot, die ihre Zusage prüfen (Mengengleichheit, `ViolationTests`); er führt je Operation
Verletzungen von Berechtigung, Berechtigung vor Existenz, Version, Zustand und Reihenfolge, je Feld der Sichten die
Verletzung des Feldes, je Liste Ordnung, `limit` und Cursor. Nicht lesbar und deshalb ohne Verletzung: die Ablösung
einer Neuableitung durch eine spätere Freigabe (nur die jüngste ist lesbar), `RENEW` ohne weitere Voraussetzungen.

**Mutationsprobe** (Wegwerf-Kopie des committeten Stands, `tools/repo/gradle.sh test`, danach entfernt):

| Nr. | Änderung | Ergebnis |
|---|---|---|
| M1 | Double von `TargetChange`: Versionskonflikt nur bei `expected < base` | rot: `ContractGateTest` „jeder Fall besteht“ |
| M2 | Double der Aufträge: Ursachencode `SCOPE_VIOLATION` verfehlt | rot: `ContractGateTest` „jeder Fall besteht“ |
| M3 | Szenario geschwächt: `POR-SC-05` prüft die eigene Person nicht mehr | rot: `ViolationTests` bei `OWN_PERSON_ALLOWED`, `OWN_PERSON_ONLY_RESUME`, `OWN_PERSON_AFTER_REASON` |

Nacharbeit nach dem Review (je Verletzung des Katalogs färbt zusätzlich die neuen Fälle rot, siehe `ViolationTests`):

| Nr. | Änderung | Ergebnis |
|---|---|---|
| N1 | Double der Aufträge: „jüngster seines Paars“ zählt den Auftrag selbst | rot: `ContractGateTest` „jeder Fall besteht“ |
| N2 | Szenario geschwächt: `POR-SC-05` ruft `conditionBeforePerson` nicht mehr | rot: `ViolationTests` bei `FOUR_EYES_BEFORE_CONDITION` |
| N3 | Szenario geschwächt: `needsNoIdentityToProposeAndWithdraw` entfällt | rot: `ViolationTests` bei `PROPOSE_NEEDS_IDENTITY`, `WITHDRAW_NEEDS_IDENTITY` |
| N4 | Double von `TargetChange`: Version einer beendeten Änderung ungeprüft | rot: `ContractGateTest` „jeder Fall besteht“ |
| N5 | Szenario geschwächt: `POR-SC-04` ohne den Fall „unbekannte Kennung ohne Berechtigung“ | rot: `ViolationTests` bei `DECIDE_EXISTENCE_BEFORE_PERMISSION` |
| N6 | Szenario geändert: `resumeDerivation` einer unbekannten Neuableitung mit Berechtigung statt ohne | rot: `ContractGateTest` „jeder Fall besteht“ |

### Benannt statt gebaut

| Was | Träger | Trigger |
|---|---|---|
| `InventoryPort`, `resumeTarget`, `releasableTargets`, `confirmAccountRelease` | `slice-204` | `slice-195` liegt in `done/` |
| Fehleinträge der Neuableitung (`failures`, `QUARANTINED`, `resumeDerivation` mit Wirkung), Audit, Ereignisse, Systemkontext, Wiederholung nach Abweisung, Berechtigung je Auftrag am Quellobjekt bei `decide`, Codes ohne `ErrorCode` | Architect-Frage, Träger offen | seine Antwort |
| Inhalt der Abbildung (`SPEC-452`) | `wave-005-iam` | Angleichung von `TargetMapping` an `SPEC-452` |

Zwei Identitäten der Art `PERSON` eines Menschen bestehen für Abbildung und Erstübernahme wie zwei Personen
(`SPEC-348` Nr. 13); `MAP-SC-03` und `ADP-SC-03` fahren den Fall (Freigabe durch die zweite Identität gelingt). Der
zweite Principal derselben Identität ist dieselbe Person (`SPEC-348` Nr. 5) und wird abgewiesen. Für
`ProvisioningOrderPort` nennt `SPEC-348` Nr. 13 den Fall nicht; dort prüft der Fall allein die Identität des Aufrufers.

### Architect-Fragen (Träger offen, Trigger: seine Antwort)

Die Fälle halten die Lesarten 1, 3 bis 6 und 9 nicht als Wahrheit fest (die Orakel nehmen jede Abweisung hin); die
Fälle zu 7 und 8 nehmen die Lesart an (`POR-SC-04`, `ADP-SC-10`). Die Teil-Vermerke nennen sie.

1. Reihenfolge von Berechtigung, `limit` und Existenz bei `list` und `readDerivation`: `SPEC-288` führt diese Listen
   nicht, `SPEC-314` Nr. 8 e) gilt für die Ports der Governance.
2. Entschieden, keine Frage mehr: Berechtigung vor Existenz bei `decide` und `resumeDerivation` (`SPEC-126`,
   `SPEC-483` Nr. 5); die Fälle fordern `ACCESS_DENIED` für eine unbekannte Kennung ohne Berechtigung. Offen bleibt der
   Code einer unbekannten Kennung mit Berechtigung.
3. `openChange` liefert allein die `PENDING`-Änderung der Art; die Spezifikation nennt „offen“ nur in `open_target_id`.
4. `REJECT` durch den Vorlegenden: `SPEC-408` Nr. 5 c) nennt keinen Personenvergleich, `SPEC-348` Nr. 8 nennt
   „Freigebender“.
5. `version` einer beendeten Änderung nach einem Übergang: nicht lesbar, die Zustandsabweisung nutzt die Version und die
   nächsthöhere.
6. `TARGET_CHANGE_PENDING`, `TARGET_CHANGE_STATE_INVALID`, `PROVISIONING_ORDER_STATE_INVALID`,
   `PROVISIONING_RESUME_REJECTED`: `ErrorCode` führt sie nicht; die Fälle prüfen die Abweisung.
7. `decide` erhöht die `version` des Auftrags: `SPEC-483` Nr. 5 nennt es nicht, es folgt aus dem Compare-and-Set.
8. Eine offene Änderung der Erstübernahme verfällt auch bei schon ausgeschalteter Einstellung: `SPEC-408` Nr. 4 a)
   nennt für diesen Fall allein, dass die Version bleibt.
9. Zwei Identitäten der Art `PERSON` derselben Person bei `decide`: `SPEC-348` Nr. 13 nennt Aufträge nicht; ob die Regel
   `SPEC-119` Nr. 3 e) einschließt, ist Lesart. Träger: `slice-205` (Architect-Entscheid, danach Fälle; die Fragen 1
   bis 9 haben dort ihren Träger; der Slice wird vom Planner angelegt).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-178` liegt in `done/` (Form des Aufbaus, des Katalogs und der Kennungen ist
gebaut und verifiziert), `slice-148` und `slice-143` liegen in `done/`, und kein Slice, der dieselben Dateien in
`open-iam-testing` ändert, liegt in `in-progress/`. Der Slice geht `slice-147` voraus: `make contract-test` führt dann
die Szenarien, die dieser Slice baut. `InventoryPort` und die übrigen Operationen von `ProvisioningOrderPort` führt erst
`slice-204`; ob `slice-147` ihm vorausgeht, legt der Planner fest.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Ein Liefer-Punkt wächst über seine Ports hinaus, etwa weil
  die Doubles der Bestandsaufnahme einen eigenen Aufbau brauchen; er trennt sich dann als eigener Slice.
- `in-progress` → `open` (blockiert — Carveout?): Eine `SPEC-*` der genannten Ports wird in Name, Operation oder Typ
  geändert, `slice-143` ändert eine Signatur nach, oder die Antwort des Architect auf die Fragen aus `slice-178` ändert
  die Form des Aufbaus.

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

- Die Architect-Fragen 1 und 3 bis 9 in §3 (Reihenfolge von Berechtigung, `limit` und Existenz bei `list` und
  `readDerivation`, `openChange`, `REJECT` durch den Vorlegenden, `version` einer beendeten Änderung, Codes ohne
  `ErrorCode`, `version` bei `decide`, Erstübernahme bei ausgeschalteter Einstellung, zwei `PERSON`-Identitäten bei
  `decide`) und die zwölf aus `slice-178` §3 — **Ausgang:** weiter offen; Träger: `slice-205` (Architect-Entscheid,
  danach Fälle) bzw. `slice-197` und `slice-202` für Rollen, Zuweisung, Angebot und Grant; Trigger: Start von
  `slice-205`.
- Der Fixture-Vertrag „kein Worker, die Neuableitung bleibt `RUNNING`“ gilt für jeden Adapter: Ein Adapter mit eigenem
  Worker schaltet ihn im Aufbau ab, sonst werden die Fälle zeitabhängig — **Ausgang:** weiter offen; Träger:
  `wave-006-adapter`; Trigger: Start des ersten Adapters, der die Szenarien fährt.
- Ein Abschnitt nennt zu wenig Wirkung, um ein Szenario abzuleiten; das Szenario wäre eine Erfindung — **Ausgang:**
  eingetreten; die Lücken stehen in §3 als Fragen, kein Szenario setzt sie als Wahrheit (außer 7 und 8, im Vermerk
  genannt).
- Szenarien zu einer Operation, die eine Umsetzung braucht (`TargetMapping` nach `SPEC-452`), laufen erst mit ihr —
  **Ausgang:** weiter offen; Träger: `wave-005-iam`; Trigger: Start des Slice der Angleichung von `TargetMapping`.
- `InventoryPort`, `resumeTarget`, `releasableTargets` und `confirmAccountRelease` haben keine Szenarien —
  **Ausgang:** weiter offen; Träger: `slice-204`; Trigger: Start von `slice-204`.
- Audit, ein Ereignis, Fehleinträge der Neuableitung, Systemkontext und Berechtigung je Auftrag am Quellobjekt sind
  ungeprüft — **Ausgang:** weiter offen; Träger: Architect-Frage; Trigger: seine Antwort.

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

Gegenstand: `InventoryPort` und drei Operationen von `ProvisioningOrderPort` gehen an `slice-204`, die Architect-Fragen
an `slice-205`, die Szenarien zu `TargetMapping` nach `SPEC-452` an `wave-005-iam`.

- **Was hat funktioniert:** Bau (Implementer-Subagent), Review und Verifikation je in frischem Kontext, die
  Verifikation auf einer anderen Maschine als der Bauer. `make contract-test` führt 458 Fälle PASS (`open-iam-testing`
  105); `ViolationTests` prüft je Verletzung die Menge der roten Szenarien als Gleichheit. Das Muster von `slice-194`
  trug: Berechtigung vor Existenz, Bedingung vor Person, `commandId`, Ordnung, Mandant B je Operation und `RENEW` je
  Zustand haben Fälle. Die Verifikation fuhr fünf Mutationen, drei rot, zwei überlebten wie benannt (Frage 1) oder
  sind jetzt gedeckt (Berechtigung vor Existenz bei `decide`). Beleg: Die drei Durchstich-Targets enden auf `main`
  (58fdab18, Vorfahr des Closure-Stands; seither änderten sich allein Testkits, Doku und Stempel) mit Exit 0;
  `make gates` auf dem Closure-Stand mit Exit 0.
- **Was ging anders als geplant:** Gebaut sind drei der vier Ports; `InventoryPort` und drei Operationen von
  `ProvisioningOrderPort` brauchen einen eigenen Slice. Der Review fand sechs MEDIUM, darunter fünf Operationen ohne
  Fall im fremden Mandanten und `RENEW` ohne Gegenbeispiel je Zustand und Paar; die Verifikation fand Berechtigung vor
  Existenz bei `decide` und `resumeDerivation`, die `SPEC-126` entscheidet, als offene Frage geführt. Alles
  Code-Mögliche ist behoben.
- **Berichte:** [Review](../../../reviews/2026-12-04-slice-195-review.md),
  [Verifikation](../../../reviews/2026-12-04-slice-195-verifikation.md).
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert):** Bevor eine
  Reihenfolge von Prüfungen als Architect-Frage geführt wird, liest der Lauf die allgemeine Regel der Spezifikation
  (`SPEC-126`: Berechtigung vor Existenz) nach; und eine Operation, die eine Kennung nimmt, hat je Operation einen Fall
  im fremden Mandanten, bevor der Slice schließt. Es wurde nichts verkörpert, deshalb steht kein Feld `liegt in`.
- **Beobachtungs-Register (`../observations/`):** `BEO-ALL/tragende-stelle-ohne-fall` (Review F-1 bis F-4,
  Verifikation V-3) trat wieder auf; der Fund steht als Datei unter `evidence/`.
- **Folge-Slices:** `slice-204`, `slice-205`; die übrigen Punkte stehen mit Träger und Trigger in §6.
- **Risiken aus §6:** siehe die Ausgänge dort.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen: `BEO-ALL/benannt-statt-gebaut-ohne-traeger`:
dieser Slice ist der Träger, den `slice-178` §3 unter
„Benannt statt gebaut“ nannte; `BEO-ALL/dod-sagt-ungebautes-zu` (verkörpert): die DoD sagt nur zu, was die Abschnitte
tragen; `BEO-ALL/tragende-stelle-ohne-fall` (verkörpert): je Zusage ein Fall mit Einbau im Katalog;
`BEO-ALL/szenario-der-nachweisliste-ohne-fall`: die Szenarien je Port werden gegen die Fälle gelesen;
`BEO-ALL/abschliessende-liste-unvollstaendig`: die Portliste ist die geschlossene Liste aus `SPEC-279` Nr. 1.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

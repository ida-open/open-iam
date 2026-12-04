# Slice slice-178: Szenarien der Use-Case-Ports von Zugriff, Governance und Provisionierung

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

**Ziel:** Die dreizehn Use-Case-Ports von `open-iam-api` aus `slice-143` führen Contract-Szenarien in
`open-iam-testing`, die gegen ein vertragskonformes Testdouble laufen und unter eingespielter Verletzung rot werden:
`RoleCatalogPort`, `RoleAssignmentPort`, `AccessOfferPort`, `AccessGrantPort`, `AccessRequestPort`, `SodExceptionPort`,
`RecertificationPort`, `DeputyPort`, `AccessReportPort`, `ProvisioningOrderPort`, `InventoryPort`, `TargetAdoptionPort`
und `TargetMappingPort`.

`SPEC-299` Nr. 2 b) verlangt die Szenarien je Driving Port. `slice-143` baut allein Signaturen und Typen und nennt die
Fälle „benannt statt gebaut“ unter der Kennung `PORT-CT`, die keine Spezifikation führt; `slice-152` trägt `TGT-CT`,
`REF-CT`, `SRC-CT` und `ISO-08`, `ISO-09` der Driving Adapter von IAM, nicht diese Ports; `slice-148` legt das Modul an
und liefert keinen Fall. Der Slice ist der Träger der Szenarien dieser dreizehn Ports. Er leitet sie aus Wirkung und
Fehlern des jeweiligen Abschnitts ab, nach dem Muster von `slice-162` (Fixture-Kennung `<KÜRZEL>-SC-nn`, `portId` je
Port, Katalog der Verletzungen je Zusage); Kennungen und Formen, die die Spezifikation nicht festlegt, wählt der Plan
nicht, er nennt sie als Lücke an den Architect.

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

- [ ] Zugriff und Rollen: je Port von `RoleCatalogPort`, `RoleAssignmentPort`, `AccessOfferPort` und `AccessGrantPort`
      ein Satz Szenarien mit Fixture-Kennung und `portId`, grün gegen ein vertragskonformes Testdouble und rot gegen
      eines mit Verletzung (je Szenario mindestens eine, die es und nur die Szenarien färbt, die dieselbe Zusage
      prüfen); ein Teil, den die Szenarien nicht prüfen, steht als Teil-Vermerk.
- [ ] Governance: ebenso für `AccessRequestPort`, `RecertificationPort`, `DeputyPort`, `SodExceptionPort` und
      `AccessReportPort`.
- [ ] Provisionierung und Bestandsaufnahme: ebenso für `ProvisioningOrderPort`, `InventoryPort`, `TargetAdoptionPort`
      und `TargetMappingPort`.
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
| `iam/testing/open-iam-testing/src/main` | neu | Szenarien und die Fixture-Schnittstelle `AccessFixture` der vier Ports von Liefer-Punkt 1 |
| `iam/testing/open-iam-testing/src/test` | neu | Testdoubles im Speicher, Katalog der Verletzungen, Einstieg, Prüfung der Verletzungen; `ContractGateTest` nimmt die Ports auf |
| `harness/README.md`, `docs/developer/bauen-und-testen.md` | update | Zeile von `make contract-test` nennt die Szenarien ohne Zahl (`AGENTS.md` §4) |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

**Szenarien von Liefer-Punkt 1 (Plan vor Code).** `portId` und Kürzel je Port: `role-catalog` (`ROL-SC`),
`role-assignment` (`ASG-SC`), `access-offer` (`OFR-SC`), `access-grant` (`GRT-SC`). Die Szenarien von
`RoleCatalogPort` und `AccessOfferPort` teilen den Ablauf des Änderungsvorschlags und tragen je Port die Fälle der
Definition und der Besonderheit (Rolle: dritte Person unter `owners`; Angebot: eigener Zugriff des Freigebenden).
Die Orakel sprechen allein Codes aus, die `ErrorCode` führt; wo die Spezifikation einen anderen Code nennt, prüft der
Fall die Abweisung ohne Zustandsänderung und trägt den Teil-Vermerk (§1, `wave-005-iam`).

**Gelesen wurden:** `SPEC-308`, `SPEC-309`, `SPEC-423`, `SPEC-424` (Nr. 1 bis 4), `SPEC-314` (Nr. 2, 3, 8),
`SPEC-315` (Nr. 1 bis 3), `SPEC-443` (Nr. 1 bis 4), `SPEC-300` Nr. 6, `SPEC-126` (Existenzaussagen), `SPEC-299`.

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

- Der Slice wächst an der Grenze von drei Liefer-Punkten, weil dreizehn Ports zusammenkommen — **Ausgang:** bei
  Closure.
- Ein Abschnitt nennt zu wenig Wirkung, um ein Szenario abzuleiten; das Szenario wäre eine Erfindung — **Ausgang:** bei
  Closure (benannte Spec-Lücke statt Szenario).
- Szenarien zu einer Operation, die eine Umsetzung braucht (`TargetMapping` nach `SPEC-452`), laufen erst mit ihr —
  **Ausgang:** bei Closure.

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

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen: `BEO-ALL/benannt-statt-gebaut-ohne-traeger`:
dieser Slice ist der Träger, den `slice-143` §3 ohne Zusage nannte; `BEO-ALL/dod-sagt-ungebautes-zu` (verkörpert): die
DoD sagt nur zu, was die Abschnitte tragen; `BEO-ALL/tragende-stelle-ohne-fall` (verkörpert): je Zusage ein Fall mit
Einbau im Katalog; `BEO-ALL/szenario-der-nachweisliste-ohne-fall`: die Szenarien je Port werden gegen die Fälle gelesen;
`BEO-ALL/abschliessende-liste-unvollstaendig`: die Portliste ist die geschlossene Liste aus `SPEC-279` Nr. 1.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

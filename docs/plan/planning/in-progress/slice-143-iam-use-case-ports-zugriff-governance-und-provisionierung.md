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
implementiert und `open-iam-access` und `open-iam-governance` in der Transaktion des Aufrufers rufen.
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

- [ ] Die dreizehn Ports, `MatchAttributeDirectory`, `DormancyRecorder` und `AssignmentRevision` stehen mit den Typen
      ihrer Signaturen in `open-iam-api`;
      `ProvisioningOrderPort` nutzt die Typen von `slice-141` (`FieldKey`, Verweis-Typen), soweit `SPEC-483` sie
      nennt, und
      die vorhandenen Typen von `Provisioning.kt`; Typen von `SPEC-450`, die noch nicht angeglichen sind, nennt der
      Bericht.
- [ ] Je Port nennt der Bericht die `SPEC-*`-Stelle jeder Operation; Ports oder Operationen ohne Stelle sind als
      Spec-Lücke mit Träger benannt (Architect), nichts erfunden.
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
| `open-iam-api` (`Provisioning.kt`, neue Dateien) | update | Ports und Typen der drei Module; `DormancyRecorder`, `AssignmentRevision` nach `SPEC-341` Nr. 1 d) und e) |
| Aufrufer in `open-iam-provisioning`, `open-iam-access`, `referenzanwendung` | update | Signaturänderung, eine Ursache |

- Lesung vor dem Code: je Port Operationen und Datentypen der genannten `SPEC-*` gegen die Deklaration; was die
  Spezifikation nicht führt, steht im Bericht als benannte Spec-Lücke und wird nicht erfunden.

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

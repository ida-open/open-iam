# Slice slice-235: Lesesicht für IAM-Rollen-Neuberechnungsaufträge festlegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog),
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
[ADR-0095](../../adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md).

**Berührte Spec-Stellen:** `SPEC-299` Nr. 2 d) (2) b) · Bezug zu `SPEC-308` Nr. 5 b), `SPEC-402` Nr. 1, 2 und 7,
`SPEC-489` und `SPEC-531`

**Verantwortlich:** Codex (Architect)

**Autor:** Codex (Planner). **Datum:** 2026-12-07.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `SPEC-299` beschreibt die lesende Sicht des IAM-Testkits auf ausstehende Rollen-Neuberechnungsaufträge
je Mandant. Die vorgeschlagene Fixture-Entscheidung führt dieselbe Sicht. Damit hat `ROL-SC-15` in
`slice-202` eine eindeutige Grundlage für den Nachweis der Rolle und der Urheber einer Freigabe.

Die vorhandene BLF-Sicht `RecalculationJobView` aus `SPEC-489` betrifft berechnete Attribute und führt
`objectId` sowie `ruleVersion`. Die IAM-Sicht liest Rollen-Neuberechnungsaufträge aus `SPEC-308` und die
`causes` nach `SPEC-402`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kotlin-Typen und Fixture-Einstieg, `ROL-SC-15`, Doubles sowie seine Gegenproben liefert `slice-202`.
- Ausführen von Hintergrundarbeit, Änderungen an Produktionsports und weitere Fixture-Mittel sind
  außerhalb dieses Zuschnitts. Der bestehende Aufruf über `IamBackgroundWorkPort` trägt die Ausführung.
- `SPEC-489`, der Closure-Stand von `slice-183` und der ADR-Status bleiben bestehen. Die neue Festlegung
  präzisiert allein die IAM-Sicht.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] `SPEC-299` Nr. 2 d) (2) b) legt `FixtureReads.pendingRoleRecalculationJobs(): List<RoleRecalculationJobView>`
      und `RoleRecalculationJobView { roleId: UUID, causes: CauseSet }` fest. Die Sicht ist lesend, mandantengebunden
      und bewahrt mehrere gleiche Einträge. `forTenant(B)` bindet sie an B.
- [x] Die vorgeschlagene Fixture-Entscheidung Nr. 3 verweist bei „Lesen“ auf beide getrennten Sichttypen.
      Der Verweis führt zur Festlegung in `SPEC-299`. Die Übergabe zu `ROL-SC-15` nennt den Verbraucher.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register fortgeschrieben. Ein Beleg unter `../observations/` nennt die Beobachtung.
      Ist keine Beobachtung angefallen, steht das in §7.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Anker, Folge-Slice und Register sind verknüpft. Die nächste Welle-Closure prüft die drei Paarungen.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| [Spezifikation](../../../../spec/specification.md) | update | IAM-Lesesicht in `SPEC-299` Nr. 2 d) (2) b) |
| [ADR-0095](../../adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md) | update | Lesemittel in Nr. 3 ergänzen, Status bleibt Proposed |
| Plan von `slice-202` | Übergabe | `ROL-SC-15` und Startvoraussetzung an die festgelegte Lesesicht binden |

Nach `OutboxEntry` benennt die Regel die BLF-Neuberechnungsaufträge für berechnete Attribute
(`RecalculationJobView`, `SPEC-489`). Für Rollen stellt die IAM-Fixture die noch zu bearbeitenden Aufträge
ihres Mandanten als `RoleRecalculationJobView { roleId: UUID, causes: CauseSet }` bereit.
`roleId` nennt die Rolle. `causes` verwendet den öffentlichen BLF-Typ `CauseSet`.

`FixtureReads.pendingRoleRecalculationJobs(): List<RoleRecalculationJobView>` gehört zu den lesenden
Mitteln von `open-iam-testing`. Lesen ändert nichts. Die Liste bewahrt die Mehrzahl gleicher Einträge.
Für A gilt dieselbe Lesebindung wie für das Ergebnis von `forTenant(B)` in B. Eine Auftragskennung,
eine Regelversion, eine Ordnung und Auftragszustände stehen nicht in der Sicht. Fälliges bearbeitet
der Aufrufer über `IamBackgroundWorkPort` seines Aufbaus (`SPEC-531`).

**Übergabe-Orakel an Slice 202.** Nach Freigabe einer Berechtigungsänderung an einer Rolle mit genau
einer wirksamen Zuweisung ist vor dem Worker genau für diese Rolle ein zusätzlicher Auftrag sichtbar.
Seine `causes` tragen `APPROVAL` und die erwarteten ActorRecords des Vorschlagenden und Freigebenden.
Eine Freigabe allein zu Metadaten fügt keinen Auftrag hinzu. `work.runDue(ROLE_RECALCULATION, TENANT(A))`
bearbeitet die Arbeit. Danach ist der Auftrag nicht mehr ausstehend und der Folgeaufruf in A meldet
`processed = 0` und `more = false`. Die Gegenproben prüfen diese Beobachtungen. Wiederanlauf nach Abbruch
und Transaktionsatomarität gehören nicht zu diesem Fall.

Der Plan von `slice-202` hält fest, dass für `ROL-SC-15` die IAM-Sicht die frühere Annahme der
Formtabelle von `slice-183` ablöst. Er führt die Festlegung auf `main` als Voraussetzung dieses Falls.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Freigabe der Spezifikationsklärung liegt vor, der Architect-Auftrag
ist zugeordnet und der separate Lauf hat einen freien WIP-Platz.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Festlegung braucht Änderungen an weiteren Fixture-Mitteln.
- `in-progress` → `open` (blockiert): Die Quellen zu Rolle, Urhebern oder Geltungsraum widersprechen der Sicht.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die fachlich geprüfte Textfestlegung, der unabhängige Review und die Verifikation liegen vor.
`make gates` ist grün und die Closure-Notiz nennt den Lerneintrag. Der Verbraucher erhält den
belegten Stand der Spezifikation auf `main`.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Sicht verwechselt einen BLF-Objektauftrag mit einem IAM-Rollenauftrag oder verliert gleiche Einträge —
  **Ausgang:** entfallen. `SPEC-299` trennt beide Sichttypen. Die IAM-Liste bewahrt gleiche
  Einträge. `slice-202` trägt die Umsetzung und die beobachtbare Gegenprobe.
- Die Lesesicht wird als Nachweis der Atomarität oder des Wiederanlaufs gelesen —
  **Ausgang:** entfallen. Die Übergabe zu `ROL-SC-15` begrenzt das Orakel auf die lesbare
  Auftragsänderung und die reguläre Bearbeitung über den Hintergrundarbeitsport.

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

- **Was hat funktioniert:** `SPEC-299` legt für die ausstehenden IAM-Rollenaufträge eine lesende,
  mandantengebundene Sicht mit Rolle und Urhebern fest. Sie erhält die Mehrzahl gleicher Einträge.
  [ADR-0095](../../adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md) Nr. 3 führt
  dieselbe Sicht und bleibt `Proposed`. Die Festlegung bleibt in Spezifikation und Planungsdokumentation.
- **Was ging anders als geplant:** Der Verbraucherplan ging zunächst von der BLF-Sicht aus der
  Formtabelle von `slice-183` aus. Deren Felder beschreiben eine Objektneuberechnung.
  `slice-235` schärft die IAM-Form vor der Implementierung.
- **Belege:** Auf `fbbb7335` endete `make gates` mit Exit 0. Der unabhängige
  [Spec-Review](../../../reviews/2026-12-07-slice-235-spec-review.md) meldet keine Befunde. Die
  [Verifikation](../../../reviews/2026-12-07-slice-235-verifikation.md) bestätigt die normative Lesesicht
  und die Übergabe an `ROL-SC-15`.
  Dieser Nachweis gilt für den Spezifikations- und Dokumentationsdiff. Die Durchstich-Ausnahme
  folgt aus [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a).
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt).** Bevor ein Vertragsfall
  einen Sichttyp übernimmt, dessen Felder und Geltungsraum gegen den beobachteten fachlichen Datensatz
  halten. Bei Hintergrundarbeit lesen Aufbau und Orakel den Zustand über die geeignete Fixture-Sicht.
- **Beobachtungs-Register:** `BEO-ALL/spec-luecke-ohne-traeger` erhält den Beleg für die
  vor der Implementierung geklärte IAM-Lesesicht.
  [Registerbeleg](../observations/BEO-ALL/spec-luecke-ohne-traeger/evidence/slice-235.md)
- **Folge-Slices:** `slice-202` übernimmt die öffentliche Fixture im Testkit, `ROL-SC-15` und die
  Gegenproben. Grundlage ist die fachlich geprüfte Festlegung auf `main`.
- **Risiken aus §6:** Die Ausgänge betreffen die textliche Festlegung und ihre Übergabe.
  Ein beobachteter Lauf von `ROL-SC-15` ist Liefergegenstand von `slice-202`.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/spec-luecke-ohne-traeger` betrifft die Lesesicht.
Die Festlegung hat mit diesem Slice einen eigenen Träger. Der Verbraucher steht in §7.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

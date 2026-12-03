# Slice slice-137: Ports der Policy: `PolicyQueryPort`, `PolicyDataSource`, `SystemRoleProvider`, `CursorKeyProvider`

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit);
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell);
[LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen);
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) (Scope);
[ADR-0043](../../adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md),
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md).

**Berührte Spec-Stellen:** `SPEC-382` · `SPEC-383` · `SPEC-387` · `SPEC-388` · `SPEC-500` · `SPEC-279` · `SPEC-341` ·
`SPEC-440` · `SPEC-441` · `SPEC-001` · `SPEC-235`

**Verantwortlich:** Claude Code (open-iam-w2), Zweig slice-137

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Ports der Autorisierung stehen nach der Spezifikation: `PolicyPort`, `PolicyReadView` und
`AuthorizationStep` stimmen mit `SPEC-382` überein, neu sind `PolicyQueryPort` (`SPEC-387`), `PolicyDataSource`
(`SPEC-388` Nr. 7), `SystemRoleProvider` und `CursorKeyProvider`. Die Fälle `POL-CT` (`SPEC-382` Nr. 8), `PDS-CT`,
`SRP-CT` und `CKP-CT` laufen gegen Testdoubles, mit einer Verletzung je Familie.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die ausgelieferte Umsetzung in `blf-policy` und die Policy der Referenzanwendung — `wave-004-kern` (`slice-073`).
- Der Persistenzadapter von `PolicyDataSource` und seine Indizes — `wave-003-persistenz`.
- Beispiel-Umsetzung `OWN-ADAPTER-04` — `slice-147`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `PolicyPort` und `PolicyReadView` stimmen mit `SPEC-382` bzw. `SPEC-388` Nr. 7 überein; `AuthorizationStep` trägt
      `Caller.identity` und die Sicht über `PolicyDataSource` (ohne Aufruf von `SystemRoleProvider` und ohne Prüfung
      vorbehaltener Aktionen, siehe §3); `PolicyQueryPort` führt `check`, `explain`, `objects` und `identities` (ohne
      `checkModel` und `simulate`, ohne `limits` und `path[]`, siehe §3); `PolicyDataSource`, `SystemRoleProvider` und
      `CursorKeyProvider` stehen mit ihren Typen.
- [ ] `POL-CT` (ohne `POL-CT-06`, siehe §3), `PDS-CT`, `SRP-CT-01` bis `-03`, `CKP-CT-01` bis `-03` laufen im Gerüst von
      `slice-134` grün gegen ein vertragskonformes Testdouble und rot gegen eines mit Verletzung (`POL-CT-05`:
      Erlaubnis für eine nicht aktive Identität).
- [ ] Die Aufrufer des Durchstichs (`AuthorizationStep`, feste Zuteilung) sind nachgezogen, `make durchstich` grün.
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
| `blf-api` (`Authorization.kt`) | update | Angleichung an `SPEC-382`: Ressourcenarten und -felder, `Subject`, `Caller`, `PolicyDecision`, `PolicyPort` mit vier Operationen, `PolicyReadView` nach `SPEC-388` Nr. 7 |
| `blf-api` (`PolicyQuery.kt`, `PolicyData.kt`, `SystemAccess.kt`, `PolicyValues.kt`) | neu | `PolicyQueryPort`, `PolicyDataSource` mit `RestrictedRelationSource`, `SystemRoleProvider`, `CursorKeyProvider`, `UndeterminedValue` und `PseudonymizedValue` als Arten von `TypedValue`; neue Dateien, damit parallele Slices in `blf-api` nicht dieselben Zeilen ändern |
| `blf-testing` (`main`) | neu | je Familie ein Einstieg mit Fällen (`PolicyContract`, `PolicyDataSourceContract`, `SystemRoleContract`, `CursorKeyContract`) |
| `blf-testing` (`test`) | neu | Doubles im Speicher mit eigener Verletzungsliste `PolicyDefect` (nicht die gemeinsame `Defect`), eigene Einstiege `PolicyMemoryContracts`, eigener Test der Verletzungen |
| `blf-testing` (`ContractGateTest`) | update | Bericht und Liste der Fixture-Kennungen führen die vier Ports mit; die einzige Stelle, die der gemeinsame Bericht verlangt |
| Aufrufer in `blf-policy` (`GrantPolicy`), `blf-security` (`DefaultAuthorizationStep`), `referenzanwendung` (`Basiskomposition`) | update | Signaturänderung von `PolicyPort`, `PolicyReadView`, `Subject`: eine Ursache (Angleichung an `SPEC-382`); `DefaultAuthorizationStep` bildet die Sicht über `PolicyDataSource` |
| `referenzanwendung` (`NoPolicyData`) | neu | nicht öffentliche Sicht ohne Objekte und Beziehungen für die feste Zuteilung `GrantPolicy`, die nichts liest; in der Komposition statt im Kern, damit sie nicht den Pflichtvertrag der ausgelieferten Policy ersetzt (`SPEC-388` Nr. 1) |
| `harness/README.md` | update | Bindung der Zeile `make contract-test` (`AGENTS.md` §4) |
| `blf-persistence-postgresql` (`PostgresStores`), `open-iam-provisioning` (`ProvisioningOrder`) | update | Die zwei neuen Arten von `TypedValue` machen die geschlossenen Auswertungen dort unvollständig; die Arme weisen den Wert ab, wo der Weg ihn nicht schreibt; `BindTest` und `TargetObjectJsonTest` halten die Abweisung |

**Gelesen wurden** (nicht geändert): `SPEC-385` Nr. 7 und Nr. 8 (Bedeutung von `explicit`, `ALL_OF_TYPE`,
`ANY_OF_TYPE`), `SPEC-340` Nr. 7, `SPEC-304` Nr. 1.

**Mit dem Bestand baubar und gebaut:** `POL-CT-01` bis `-05`, `-07` bis `-19`; `PDS-CT-01` bis `-05`; `SRP-CT-01` bis
`-03`; `CKP-CT-01` bis `-03`.

**Benannt statt gebaut (die DoD sagt es nicht zu).** Der Träger nimmt den Posten auf, wenn der Planner ihn in der
Closure anlegt oder erweitert; dieser Slice ändert keinen Träger. Ein Träger führt je Posten:

- `POL-CT-06` (entscheidende Handlung über den Autorisierungsschritt, Orakel `IDENTITY_CONTEXT_MISSING` bzw.
  `ACCESS_DENIED`, keine Wirkung): Der Schritt kennt weder die Zuordnung der Identität (`SPEC-346` Nr. 3) noch die
  Bedingung entscheidender Handlungen (`SPEC-348` Nr. 2). Der Fall fehlt, statt abgeschwächt zu laufen;
  `ContractGateTest` führt ihn nicht als Soll. Ein Träger führt `POL-CT-06` namentlich und trägt die Zuordnung samt
  `Caller.identity`.
- Der Aufruf von `SystemRoleProvider` je Entscheidung und die Prüfung vorbehaltener Aktionen (`SPEC-382` Nr. 2 d)):
  Der Port steht mit seinen Fällen, `DefaultAuthorizationStep` setzt `systemRoles` leer. Ein Träger führt Aufruf,
  Prüfung und einen Fall je Weg (vorbehaltene Aktion mit und ohne Rolle).
- `PolicyQueryPort.checkModel` und `simulate`: Lücken der Spezifikation (`SPEC-387` Nr. 1 und Nr. 8). `packageRef` hat
  weder Typ noch Form; `ModelCheckReport` nennt drei Bestandteile (Inhaltsfehler, Ergebnisse der Prüffälle,
  rechterelevante Kennungen) ohne Elementform; `SimulationResult` ist `{ draft, active?, differs }`, offen ist allein
  der Typ von `draft` und `active`. Ein Träger (Slice in `open/` oder Entscheidung des Architects) schließt die
  Lücken in der Spezifikation und führt die zwei Operationen. Ebenso offen: `limits` der `Explanation`, `path[]` von
  `MatchedRule` und der Elementtyp von `unconsidered` (hier `String`).
- Isolationsfälle `ISO-*` für `PolicyDataSource`, `SystemRoleProvider` und `CursorKeyProvider` (`SPEC-304` Nr. 1,
  `SPEC-388` Nr. 1) über `PDS-CT-01`, `SRP-CT-01` und `CKP-CT-02` hinaus: Ein Träger führt sie namentlich je Port.
- Umsetzung von `PolicyDataSource` im Persistenzadapter und die ausgelieferte Policy — `wave-003-persistenz` bzw.
  `slice-073` (siehe §1). Ein Adapter bringt in `ObjectSeed` mit, wie er `UndeterminedValue` und `PseudonymizedValue`
  führt; `PostgresStores` weist sie bis dahin ab.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-134` liegt in `done/` (Gerüst von `make contract-test`), und kein Slice, der
dieselbe Datei in `blf-api` bzw. `open-iam-api` ändert, liegt in `in-progress/`.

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
- Eine Sicherung hält im Code ohne Fall, der unter ihrem Bruch rot wird (`BEO-ALL/tragende-stelle-ohne-fall`) —
  **Ausgang:** bei Closure.
- Die Träger der benannten Reste (§3) führen den Gegenstand erst, wenn der Planner sie bei der Closure anlegt oder
  erweitert; bis dahin hat `POL-CT-06` keinen Anker, und kein Gate meldet die Lücke — **Ausgang:** bei Closure.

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

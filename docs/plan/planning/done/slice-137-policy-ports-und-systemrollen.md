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

- [x] `PolicyPort` und `PolicyReadView` stimmen mit `SPEC-382` bzw. `SPEC-388` Nr. 7 überein; `AuthorizationStep` trägt
      `Caller.identity` und die Sicht über `PolicyDataSource` (ohne Aufruf von `SystemRoleProvider` und ohne Prüfung
      vorbehaltener Aktionen, siehe §3); `PolicyQueryPort` führt `check`, `explain`, `objects` und `identities` (ohne
      `checkModel` und `simulate`, ohne `limits` und `path[]`, siehe §3); `PolicyDataSource`, `SystemRoleProvider` und
      `CursorKeyProvider` stehen mit ihren Typen.
- [x] `POL-CT` (ohne `POL-CT-06`, siehe §3), `PDS-CT`, `SRP-CT-01` bis `-03`, `CKP-CT-01` bis `-03` laufen im Gerüst von
      `slice-134` grün gegen ein vertragskonformes Testdouble und rot gegen eines mit Verletzung (`POL-CT-05`:
      Erlaubnis für eine nicht aktive Identität).
- [x] Die Aufrufer des Durchstichs (`AuthorizationStep`, feste Zuteilung) sind nachgezogen, `make durchstich` grün.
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

**Benannt statt gebaut (die DoD sagt es nicht zu).** Die Closure hat je Posten einen Träger angelegt (`slice-160` bis
`slice-163`, hinter dem Posten genannt); dieser Slice ändert keinen Träger. Ein Träger führt je Posten:

- `POL-CT-06` (entscheidende Handlung über den Autorisierungsschritt, Orakel `IDENTITY_CONTEXT_MISSING` bzw.
  `ACCESS_DENIED`, keine Wirkung): Der Schritt kennt weder die Zuordnung der Identität (`SPEC-346` Nr. 3) noch die
  Bedingung entscheidender Handlungen (`SPEC-348` Nr. 2). Der Fall fehlt, statt abgeschwächt zu laufen;
  `ContractGateTest` führt ihn nicht als Soll. Ein Träger führt `POL-CT-06` namentlich und trägt die Zuordnung samt
  `Caller.identity`. Träger: `slice-161` (`wave-005-iam`); Nr. 2 c) (nicht aktive Identität) trägt `slice-160`.
- Der Aufruf von `SystemRoleProvider` je Entscheidung und die Prüfung vorbehaltener Aktionen (`SPEC-382` Nr. 2 d)):
  Der Port steht mit seinen Fällen, `DefaultAuthorizationStep` setzt `systemRoles` leer. Ein Träger führt Aufruf,
  Prüfung und einen Fall je Weg (vorbehaltene Aktion mit und ohne Rolle). Träger: `slice-160` (`wave-003-persistenz`).
- `PolicyQueryPort.checkModel` und `simulate`: Lücken der Spezifikation (`SPEC-387` Nr. 1 und Nr. 8). `packageRef` hat
  weder Typ noch Form; `ModelCheckReport` nennt drei Bestandteile (Inhaltsfehler, Ergebnisse der Prüffälle,
  rechterelevante Kennungen) ohne Elementform; `SimulationResult` ist `{ draft, active?, differs }`, offen ist allein
  der Typ von `draft` und `active`. Ein Träger (Slice in `open/` oder Entscheidung des Architects) schließt die
  Lücken in der Spezifikation und führt die zwei Operationen. Ebenso offen: `limits` der `Explanation`, `path[]` von
  `MatchedRule` und der Elementtyp von `unconsidered` (hier `String`). Träger: `slice-162` (`wave-002-ports`).
- Isolationsfälle `ISO-*` für `PolicyDataSource`, `SystemRoleProvider` und `CursorKeyProvider` (`SPEC-304` Nr. 1,
  `SPEC-388` Nr. 1) über `PDS-CT-01`, `SRP-CT-01` und `CKP-CT-02` hinaus: Ein Träger führt sie namentlich je Port.
  Träger: `slice-163` (`wave-002-ports`).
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
  eine Lücke und braucht einen eigenen Slice — **Ausgang:** entfallen. Der Plan hat die Beobachtung mit der Größe des
  Slice verwechselt: Sie beschreibt die Abweisung großer Änderungen an `POLICY_CHANGE_CHECK_EFFORT`, kein Port-Slice
  berührt sie. Kein Beleg angelegt, der Zähler bleibt bei 2×; der Slice hielt seine drei Liefer-Punkte ohne
  Rückführung.
- Eine Operation oder ein Typ steht in der Spezifikation nicht oder nur in Prosa; sie wird als Spec-Lücke benannt, nicht
  erfunden — **Ausgang:** eingetreten. `packageRef`, die Elementform von `ModelCheckReport`, der Typ von `draft` und
  `active`, `limits`, `path[]` und der Elementtyp von `unconsidered` sind benannt und nicht gebaut; Träger `slice-162`
  mit dem Start „Architect hat die Lücken geschlossen“.
- Eine Sicherung hält im Code ohne Fall, der unter ihrem Bruch rot wird (`BEO-ALL/tragende-stelle-ohne-fall`) —
  **Ausgang:** eingetreten und behoben. Die neuen Arme in `PostgresStores.bind` und `ProvisioningOrder` hatten keinen
  Fall (Review F-9); `BindTest` und `TargetObjectJsonTest` halten sie, die Mutationsprobe der Verifikation wird an
  beiden rot. Beleg: `evidence/slice-137.md`.
- Die Träger der benannten Reste (§3) führen den Gegenstand erst, wenn der Planner sie bei der Closure anlegt oder
  erweitert; bis dahin hat `POL-CT-06` keinen Anker, und kein Gate meldet die Lücke — **Ausgang:** eingetreten und
  aufgelöst. Review F-2 und Verifikation V-1 sperrten die Closure; `slice-160` bis `slice-163` liegen in `open/` und
  führen jeden Posten namentlich (§3). `slice-142`, `slice-143` und `slice-147` tragen den Gegenstand nicht und sind
  unverändert.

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

- **Gegenstand:** geliefert, wie §2 ihn nach der Plan-Änderung nennt; gekürzt gegenüber dem ersten Wortlaut der
  Zeilen 1 und 2 sind der Aufruf von `SystemRoleProvider` und die Prüfung vorbehaltener Aktionen, `POL-CT-06`,
  `checkModel` und `simulate`, `limits` und `path[]`, die `ISO-*`-Fälle der Policy-Ports und Nr. 2 c) von `SPEC-382`.
  Die Verifikation bestätigt Zeile 1 bis 6 gegen den gekürzten Wortlaut; die gekürzten Posten tragen `slice-160`
  (Schritt: Identität, Systemrollen, vorbehaltene Aktionen), `slice-161` (`POL-CT-06`), `slice-162` (Abfragen) und
  `slice-163` (`ISO-*`). Die Haken stehen für den gelieferten Teil, nicht für die gekürzten Posten.
- **Was hat funktioniert:** Bau, Review und Verifikation je in frischem Kontext. Die Spezifikation ließ sich Zeile für
  Zeile gegen `Authorization.kt`, `PolicyData.kt` und `PolicyQuery.kt` lesen; `make contract-test` führt `POL-CT` (ohne
  `-06`), `PDS-CT`, `SRP-CT` und `CKP-CT` grün gegen Doubles, und der Verletzungskatalog deckt jeden Fall. Fünf Mutanten
  der Verifikation wurden an dem Test rot, der die Zusage hält. `make gates` und die drei Durchstich-Targets endeten mit
  Exit 0 auf 4938ccd1.
- **Was ging anders als geplant:** Der Review fand 9 MEDIUM, kein HIGH: die DoD-Zeile 1 sagte Ungebautes zu (F-1),
  die genannten Träger trugen es nicht (F-2), `GrantPolicy` ließ eine nicht aktive Identität durch (F-3), ein leerer
  Ersatz von `PolicyDataSource` lag öffentlich im Kern (F-4), zwei Pflichtfälle bauten ihren Zustand über einen Weg,
  den der Adapter abweist (F-5), und weitere (F-6 bis F-9). Alle sind behoben oder tragen einen Ausgang. Die Closure
  war bis V-1 gesperrt: Der Plan hatte die Anlage der Träger der Closure überlassen. Nicht aufgefallen und erst in
  der Verifikation genannt: Nr. 2 c) von `SPEC-382` stand in keiner Liste (V-2).
- **Berichte:** [Review](../../../reviews/2026-12-03-slice-137-review.md),
  [Verifikation](../../../reviews/2026-12-03-slice-137-verifikation.md). Finding-Klassen der Läufe: DoD-Zeile sagt zu,
  was der Plan als benannt führt · Benannter Träger trägt den Gegenstand nicht · Umsetzung bricht Zusage des
  Port-Vertrags · Ersatz eines Pflichtvertrags im Kern · Pflichtfall-Aufbau über Port-Operation, die der Adapter
  abweist · Typ der Spezifikation ohne Feld und ohne Grenzvermerk · Ausnahme des Adapters außerhalb der Abbildung ·
  Kommentar sagt mehr als der Code · Tragende Stelle ohne Fall · Kotlin-Zeile über 120 Zeichen · Durchstich-Beleg auf
  Zweigstand.
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert):** Ein Plan, der
  Posten als „benannt statt gebaut“ führt, nennt je Posten einen Träger, der **beim Schnitt** existiert (Slice in
  `open/` oder Zeile der Roadmap); „der Planner legt ihn bei der Closure an“ ist kein Träger, es verlagert die Sperre
  der Closure in die Verifikation. Zweite Regel: Hält der Schritt und die Umsetzung dieselbe Zusage (hier die nicht
  aktive Identität), bekommt der Fall einen Zähler am Port, sonst deckt die zweite Absicherung den Bruch der ersten.
  Es wurde nichts verkörpert, deshalb steht kein Feld `liegt in`.
- **Beobachtungs-Register (`../observations/`):** Wieder aufgetreten, Datei `evidence/slice-137.md` je Eintrag:
  `BEO-ALL/dod-sagt-ungebautes-zu` (F-1), `BEO-ALL/tragende-stelle-ohne-fall` (F-9),
  `BEO-ALL/auslassung-ohne-benennung` (F-6, V-2), `BEO-ALL/pflichtfall-aufbau-nicht-herstellbar` (F-5),
  `BEO-ALL/kommentar-beschreibt-nicht-den-code` (F-8), `BEO-ALL/kotlin-zeile-ueber-120-zeichen` (F-10, V-5),
  `BEO-ALL/uebergebener-befund-ohne-traeger` (F-2, V-1) und `BEO-ALL/beleg-und-gelaufener-stand-getrennt` (V-3). Neu,
  je 1× und offen: `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus` (F-3),
  `BEO-ALL/ersatz-eines-pflichtvertrags-im-kern` (F-4) und `BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung`
  (F-7, V-4). `BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze` trat nicht auf (§6).
- **Folge-Slices:** `slice-160` (Autorisierungsschritt: nicht aktive Identität, Systemrollen, vorbehaltene Aktionen;
  `wave-003-persistenz`), `slice-161` (`POL-CT-06`; `wave-005-iam`), `slice-162` (`checkModel`, `simulate`, `limits`,
  `path[]`; `wave-002-ports`) und `slice-163` (`ISO-*` der Policy-Ports, `endsUnavailable`; `wave-002-ports`). Nach
  dem Gegenstand geprüft: `slice-142`, `slice-143` und `slice-147` führen keinen dieser Posten und sind unverändert.
- **Risiken aus §6:** siehe die Ausgänge dort. Weitere Punkte aus Review und Verifikation: V-3 (Beleg der drei
  Durchstich-Targets gilt für 4938ccd1 auf dem Zweig) — **weiter offen** bis zum Rebase: Die Targets laufen auf dem
  Stand, der in `main` geht, oder der Beleg nennt den Vorgänger mit der Dateiliste (`AGENTS.md` §6); vor dem Verschieben
  nach `done/` hält ihn, wer den Zweig umsetzt. V-4 (`endsUnavailable` fasst jede `RuntimeException`) — **weiter
  offen**, Träger `slice-163` (zweite Zeile der DoD), Trigger: dessen Start; im Double, kein Pfad der Lieferung. F-14
  (`PseudonymizedValue` gegen `slice-138`) — **weiter offen**, Absprache der Läufe beim Merge: Der Typ steht in
  `PolicyValues.kt`. V-5 (zwei Testzeilen über 120 Zeichen) — **entfallen**: Die Regel gilt für `src/main`.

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

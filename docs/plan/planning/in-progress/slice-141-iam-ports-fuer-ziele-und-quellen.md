# Slice slice-141: IAM-Ports für Ziele und Quellen: `ProvisioningTarget`, `TargetReferences`, `IdentitySource`

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung);
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen);
[LH-FA-29](../../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) (Scope);
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md),
[ADR-0062](../../adr/0062-zugangsdaten-ueber-secretprovider.md),
[ADR-0067](../../adr/0067-port-module-und-domain-modelle.md).

**Berührte Spec-Stellen:** `SPEC-093` · `SPEC-450` · `SPEC-452` · `SPEC-501` · `SPEC-358` · `SPEC-509` · `SPEC-500` ·
`SPEC-279`

**Verantwortlich:** Claude Code (Maschine w3, Zweig `slice-141`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Ports, an denen die Connectoren und Quell-Adapter hängen, stehen nach der Spezifikation in `open-iam-api`:
`ProvisioningTarget` mit allen Operationen und Typen von `SPEC-450` (die vorhandene Fassung ist angeglichen),
`TargetReferences` und `TargetReferencePort` (`SPEC-501`), `IdentitySource` mit `SourceRequest`, `SourceSnapshot`,
`SourceRecord` (`SPEC-358`), `TargetMapping` mit `TargetGrant` (`SPEC-452`), `FieldKey` und `FieldFlowDirectory`
(`SPEC-509`). `TGT-CT`, `REF-CT` und `SRC-CT` laufen gegen Testdoubles.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Connectoren, Quell-Adapter und Fake-Zielsystem (`SPEC-205`) — `wave-006-adapter`; hier allein Doubles.
- Die Nutzung der Ports durch `open-iam-provisioning` über das Nötige hinaus — `wave-005-iam`; hier die Angleichung der
  vorhandenen Aufrufer.
- Use-Case-Ports der Provisionierung (`ProvisioningOrderPort` und weitere) — `slice-143`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Die Ports und Typen stehen nach `SPEC-450`, `SPEC-452`, `SPEC-501`, `SPEC-358`, `SPEC-509`; der Keycloak-Connector
      und `open-iam-provisioning` sind auf die geänderte Signatur nachgezogen, `make durchstich-keycloak` und `make
      durchstich-ganzer-weg` grün.
- [ ] `TGT-CT` (`SPEC-450` Nr. 10) und `REF-CT` (`SPEC-501` Nr. 11) laufen im Gerüst von `slice-134` grün gegen ein
      vertragskonformes Testdouble, rot gegen eines mit Verletzung.
- [ ] `SRC-CT-01` bis `-04` (`SPEC-500`) laufen grün gegen ein Double und rot unter Verletzung; `fieldKeys` rein, `open`
      ohne eigene Uhr.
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
| `open-iam-api` (`TargetReferences.kt`, `FieldFlow.kt`) | neu | `TargetReferencePort`, `TargetReferences`, `ReferenceSession` und die Typen von `SPEC-501` Nr. 1; `FieldKey` mit dem Vergleich nach `SPEC-509` Nr. 1 und `FieldFlowDirectory` |
| `open-iam-api` (`src/test`) | neu | Test des Vergleichs von `FieldKey`; der Stempel der neuen Prüfeinheit `test-open-iam-api-jdk21` und `-jdk25` entsteht allein im Lauf (`AGENTS.md` §3.8) |
| `open-iam-api` (`Provisioning.kt`), `open-iam-provisioning`, `open-iam-connector-keycloak` | keine Änderung | Angleichung an `SPEC-450` und `SPEC-452` bleibt offen, Grund und Träger unten |
| `blf-testing` | keine Änderung | `TGT-CT`, `REF-CT`, `SRC-CT` bleiben offen, Grund und Träger unten |

**Gemessen vor dem Code:**

| Gegenstand | Befund | Folge |
|---|---|---|
| Zugang der Fälle zu den IAM-Ports | `blf-testing` darf nur `blf-*` als Projektkante führen (`.a-check.yml`, Zeile für `blf/testing/blf-testing/build.gradle.kts`), und die Schicht `werkzeug` hat keine Kante zu `iam-port`. Gemessen in einer Wegwerfkopie: `api(project(":open-iam-api"))` ergibt `shape-unlisted`, ein Import aus `iam.api` ergibt `wrong-direction: werkzeug -> iam-port`. Die Spezifikation verlangt die Fälle in `blf-testing` (`SPEC-299` Nr. 2 a)), die Matrix nennt dort allein „öffentliche Test-/Runtime-APIs“ (`SPEC-107`); `blf-testing` gehört zum BLF-Teil, `open-iam-api` zum IAM-Teil (`SPEC-062`). | Eine Kante `werkzeug` nach `iam-port` lockert eine Architekturregel und braucht eine ADR (`AGENTS.md` §3.6); ob der BLF-Teil vom IAM-Teil abhängen darf oder der IAM-Teil ein eigenes Testkit-Modul bekommt (Änderung der Matrix), entscheidet der Architect. Dieser Lauf baut keinen Fall. |
| `IdentitySource.open` | Der Parameter `binding` ist `OperatorBinding` (`SPEC-358` Nr. 1, `SPEC-357` Nr. 1); der Typ steht in `blf-api` nicht und gehört zu `OperatorBindingPort` aus `slice-140`. | `IdentitySource` und seine Typen folgen, sobald `slice-140` den Typ liefert. |
| `ProvisioningTarget` | `SPEC-450` fügt `checkMapping` und `listAccounts` hinzu und ändert `TargetRef` (`runDate`), `TargetAccess`, `TargetObject`, `CreationProof`, `ObservedObject`, `ApplySession`, `ProvisioningCommand`, `ProvisioningResult` und `ObjectMapping` (`SPEC-452`); jede Umsetzung braucht Verhalten für die zwei Operationen (`SPEC-363`, `SPEC-220`), und `runDate` bildet der Worker aus `Clock` je Übernahme (`SPEC-450` Nr. 2 i)). | Das ist Verhalten der Connectoren (`wave-006-adapter`) und der Nutzung durch `open-iam-provisioning` (`wave-005-iam`), beide nach §1 ausgeschlossen; ein Stub, der eine Operation ohne Verhalten meldet, wäre ein erfundener Vertrag. Ohne `TGT-CT` fehlt zudem das Maß für die Angleichung. |

**Benannt statt gebaut:**

- `IdentitySource`, `SourceRequest`, `SourceSnapshot`, `SourceRecord` und `SRC-CT-01` bis `-04` — Träger: ein Slice
  nach `slice-140` (Typ `OperatorBinding`).
- Angleichung von `ProvisioningTarget` samt `TargetMapping` und der Nachzug von Keycloak-Connector
  und `open-iam-provisioning`, `TGT-CT-01` bis `-15` — Träger: Slice, den der Planner nach der Entscheidung des
  Architects zum Zugang der Fälle schneidet; er schneidet nach Familie (Typen und Operationen · Fälle).
- `REF-CT-01` bis `-03` — Träger: derselbe Slice, sobald der Zugang entschieden ist.
- Fehlercodes der Ports von `SPEC-501` (`REFERENCE_STATE_CHANGED`, `REFERENCE_NAME_IN_USE`,
  `CONNECTOR_CONFIGURATION_INVALID`, `PRINCIPAL_KEY_UNAVAILABLE`): `ErrorCode` in `blf-api` führt sie nicht, und
  `blf-api` ändern in diesem Zeitraum andere Läufe; die Umsetzung in `open-iam-provisioning` (`wave-005-iam`) legt den
  Ort fest.

**Entscheidungen dieses Laufs:**

- `lockShared` von `ReferenceSession` liefert `WriteDecision` (`PROCEED` oder `STOP`), die Menge, die `SPEC-501` Nr. 1
  nennt und `ApplySession.beforeWrite` schon führt.
- `ReferenceQuery` prüft nicht beim Bauen: Reihenfolge und Fehlercode der Abweisung legt `SPEC-501` Nr. 4 für die
  Umsetzung fest, und eine Ausnahme im Konstruktor nähme ihr die Reihenfolge.
- `FieldKey` vergleicht `system` und `field` ohne Groß-/Kleinschreibung. `SPEC-509` Nr. 1 setzt den Zusatz hinter
  `field`; die Lesart auf beide Felder ist die strengere und erkennt mehr Kreisläufe. Spec-Lücke, im Bericht benannt.
- `FieldKey.sameAs` ist die Gleichheit der Angabe, nicht `equals`: Zwei Schlüssel mit disjunkten `selector` gelten als
  dieselbe Angabe (`SPEC-509` Nr. 1); die Beziehung ist nicht transitiv.

**Gelesen wurden (nicht geändert):** `SPEC-093`, `SPEC-450`, `SPEC-452`, `SPEC-501`, `SPEC-358`, `SPEC-509`,
`SPEC-500`, `SPEC-279`, `SPEC-357`, `SPEC-107`, `SPEC-299`. Der Diff ändert keine Stelle der Spezifikation.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-134` liegt in `done/` (Gerüst von `make contract-test`) und `slice-072`
ebenso (er ändert `Provisioning.kt`), und kein Slice, der dieselbe Datei in `blf-api` bzw. `open-iam-api` ändert, liegt
in `in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Mehr als zwei Schichten (Deklaration, Double, Fälle) wachsen
  über die Ports hinaus; die Ports teilen sich dann in zwei Slices nach Familie.
- `in-progress` → `open` (blockiert — Carveout?): Eine `SPEC-*` der genannten Ports wird in Name, Operation oder Typ
  geändert.

**Vorbedingung der Fälle:** `TGT-CT`, `REF-CT` und `SRC-CT` und ihre Doubles liegen in `open-iam-testing`, nicht in
`blf-testing` ([ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md)); sie warten auf
[`slice-148`](../open/slice-148-testkit-modul-der-iam-ports.md) in `done/`. Die Deklaration der Ports und Typen (erster
Liefer-Punkt der DoD) läuft davon unberührt.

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
- Der Zugang der IAM-Fälle zu `blf-testing` verlangt eine Entscheidung zu Architekturregel und Modulmatrix (§3,
  „Gemessen vor dem Code“); bis dahin trägt der Slice weder `TGT-CT` noch `REF-CT` noch `SRC-CT` — **Ausgang:** bei
  Closure.
- Die Angleichung von `ProvisioningTarget` bricht den Keycloak-Connector des Durchstichs; die beiden Durchstich-Targets
  fangen es — **Ausgang:** bei Closure.
- Die Zeile `blf-testing` in §3 und die Fälle in §2 sind so zu lesen, dass sie `open-iam-testing` meinen
  ([ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md)); ein Fall in `blf-testing` oder eine Kante von
  dort auf `open-iam-api` weist `make architecture-check` ab — **Ausgang:** bei Closure.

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

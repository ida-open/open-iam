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

**Ziel:** Der Verweis-Port und die Feldschlüssel stehen nach der Spezifikation in `open-iam-api`:
`TargetReferences` und `TargetReferencePort` samt Typen (`SPEC-501`), `FieldKey` mit dem Vergleich der Angabe und
`FieldFlowDirectory` (`SPEC-509`); die vier Fehlercodes von `SPEC-501` stehen in `ErrorCode` von `blf-api`. Der Slice
schließt auf diesen Stand (Entscheid des Architects); was die ursprüngliche Fassung darüber hinaus nannte, steht in §3
unter „Benannt statt gebaut“ mit Träger.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Connectoren, Quell-Adapter und Fake-Zielsystem (`SPEC-205`) — `wave-006-adapter`.
- Die Nutzung der Ports durch `open-iam-provisioning` und die Angleichung der vorhandenen Aufrufer — `wave-005-iam`;
  dieser Slice ändert `open-iam-provisioning` nicht.
- Use-Case-Ports der Provisionierung (`ProvisioningOrderPort` und weitere) — `slice-143`.
- `IdentitySource`, `ProvisioningTarget`-Angleichung, `TGT-CT`, `REF-CT`, `SRC-CT` und Doubles — Träger je Punkt in §3
  „Benannt statt gebaut“.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] `TargetReferences`, `TargetReferencePort` und ihre Typen stehen nach `SPEC-501` Nr. 1; `FieldKey` mit `sameAs` und
      `FieldFlowDirectory` stehen nach `SPEC-509`; der Test von `FieldKey` ist rot unter Mutation des Vergleichs.
- [x] `REFERENCE_STATE_CHANGED`, `REFERENCE_NAME_IN_USE`, `CONNECTOR_CONFIGURATION_INVALID` und
      `PRINCIPAL_KEY_UNAVAILABLE` stehen in `ErrorCode` von `blf-api`; der Test hält sie in der Menge und ist rot, wenn
      einer fehlt oder anders heißt.
- [x] `make gates` grün; `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` grün.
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
| `open-iam-api` (`TargetReferences.kt`, `FieldFlow.kt`) | neu | `TargetReferencePort`, `TargetReferences`, `ReferenceSession` und die Typen von `SPEC-501` Nr. 1; `FieldKey` mit dem Vergleich nach `SPEC-509` Nr. 1 und `FieldFlowDirectory` |
| `blf-api` (`Errors.kt`, `src/test`) | update, neu | die vier Fehlercodes von `SPEC-501` in `ErrorCode`; `ErrorCodeTest` hält sie in der Menge |
| `open-iam-api` (`src/test`) | neu | Test des Vergleichs von `FieldKey`; der Stempel der neuen Prüfeinheit `test-open-iam-api-jdk21` und `-jdk25` entsteht allein im Lauf (`AGENTS.md` §3.8) |
| `open-iam-api` (`Provisioning.kt`), `open-iam-provisioning`, `open-iam-connector-keycloak` | keine Änderung | Angleichung an `SPEC-450` und `SPEC-452` bleibt offen, Grund und Träger unten |
| `blf-testing` | keine Änderung | `TGT-CT`, `REF-CT`, `SRC-CT` bleiben offen, Grund und Träger unten |

**Gemessen vor dem Code:**

| Gegenstand | Befund | Folge |
|---|---|---|
| Zugang der Fälle zu den IAM-Ports | `blf-testing` darf nur `blf-*` als Projektkante führen (`.a-check.yml`, Zeile für `blf/testing/blf-testing/build.gradle.kts`), und die Schicht `werkzeug` hat keine Kante zu `iam-port`. Gemessen in einer Wegwerfkopie: `api(project(":open-iam-api"))` ergibt `shape-unlisted`, ein Import aus `iam.api` ergibt `wrong-direction: werkzeug -> iam-port`. Die Spezifikation verlangt die Fälle in `blf-testing` (`SPEC-299` Nr. 2 a)), die Matrix nennt dort allein „öffentliche Test-/Runtime-APIs“ (`SPEC-107`); `blf-testing` gehört zum BLF-Teil, `open-iam-api` zum IAM-Teil (`SPEC-062`). | Eine Kante `werkzeug` nach `iam-port` lockert eine Architekturregel und braucht eine ADR (`AGENTS.md` §3.6); ob der BLF-Teil vom IAM-Teil abhängen darf oder der IAM-Teil ein eigenes Testkit-Modul bekommt (Änderung der Matrix), entscheidet der Architect. Dieser Lauf baut keinen Fall. |
| `IdentitySource.open` | Der Parameter `binding` ist `OperatorBinding` (`SPEC-358` Nr. 1, `SPEC-357` Nr. 1); der Typ steht in `blf-api` nicht und gehört zu `OperatorBindingPort` aus `slice-140`. | `IdentitySource` und seine Typen folgen, sobald `slice-140` den Typ liefert. |
| `ProvisioningTarget` | `SPEC-450` fügt `checkMapping` und `listAccounts` hinzu und ändert `TargetRef` (`runDate`), `TargetAccess`, `TargetObject`, `CreationProof`, `ObservedObject`, `ApplySession`, `ProvisioningCommand`, `ProvisioningResult` und `ObjectMapping` (`SPEC-452`); jede Umsetzung braucht Verhalten für die zwei Operationen (`SPEC-363`, `SPEC-220`), und `runDate` bildet der Worker aus `Clock` je Übernahme (`SPEC-450` Nr. 2 i)). | Das ist Verhalten der Connectoren (`wave-006-adapter`) und der Nutzung durch `open-iam-provisioning` (`wave-005-iam`), beide nach §1 ausgeschlossen; ein Stub, der eine Operation ohne Verhalten meldet, wäre ein erfundener Vertrag. Ohne `TGT-CT` fehlt zudem das Maß für die Angleichung. |

**Benannt statt gebaut** (je Punkt Träger und Trigger; Ausgang „weiter offen“, §6):

- `TGT-CT-01` bis `-15`, `REF-CT-01` bis `-03`, `SRC-CT-01` bis `-04` und die Doubles — Träger: der Architect legt ihn
  fest; Trigger: die ADR zum Zugang der IAM-Fälle (eigenes Testkit-Modul für die IAM-Ports oder Kante von `blf-testing`
  nach `open-iam-api`).
- `IdentitySource`, `SourceRequest`, `SourceSnapshot`, `SourceRecord` — Träger: `slice-140` (`OperatorBindingPort`,
  Typ `OperatorBinding`), danach `slice-142` oder ein neuer Punkt, den w1 zuordnet; Trigger: `slice-140` liegt in
  `done/`.
- Angleichung von `ProvisioningTarget` und `TargetMapping` (`SPEC-450`, `SPEC-452`: `checkMapping`, `listAccounts`,
  `runDate` aus `Clock`) samt Nachzug von Keycloak-Connector und `open-iam-provisioning` — Träger: `wave-005-iam` und
  `wave-006-adapter`; Trigger: Start des Slice, der den Connector bzw. `open-iam-provisioning` an den Port angleicht.

**Entscheidungen dieses Laufs:**

- `lockShared` von `ReferenceSession` liefert `WriteDecision` (`PROCEED` oder `STOP`), die Menge, die `SPEC-501` Nr. 1
  nennt und `ApplySession.beforeWrite` schon führt.
- `ReferenceQuery` prüft nicht beim Bauen: Reihenfolge und Fehlercode der Abweisung legt `SPEC-501` Nr. 4 für die
  Umsetzung fest, und eine Ausnahme im Konstruktor nähme ihr die Reihenfolge.
- `FieldKey` vergleicht `system` und `field` nach der Lesart `SPEC-509` Nr. 1 a) bis c): je Zeichen die einfache Groß-,
  dann Kleinbuchstabenabbildung, ohne Locale, ohne Normalisierung, ohne längenändernde Abbildung; `String.equals` mit
  `ignoreCase` erfüllt das. `FieldKeyTest` hält die Randformen für `system` und für `field` fest (dotloses `ı` gleicht
  `i`, Kelvin-Zeichen gleicht `k`, `ß` gleicht `SS` nicht, NFC gleicht NFD nicht, türkische Locale ohne Wirkung) und die
  Regeln des `selector` (Namen und Werte genau, leere Zeichenkette ist ein Wert, Fehlen ist kein Unterschied).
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

**Vorbedingung der Fälle:** [ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) steht auf `Proposed`;
`SPEC-299` Nr. 2 a) nennt `blf-testing` noch. Bei Annahme liegen `TGT-CT`, `REF-CT` und `SRC-CT` und ihre Doubles in
`open-iam-testing`, und sie warten auf [`slice-148`](../in-progress/slice-148-testkit-modul-der-iam-ports.md) in `done/`.
Die Deklaration der Ports und Typen (erster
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

- Der Slice ist auf das Gebaute gekürzt und liegt unter der Aufwandsgrenze — **Ausgang:** entfallen.
- Der Zugang der IAM-Fälle zu `blf-testing` verlangt eine Entscheidung zu Architekturregel und Modulmatrix (§3,
  „Gemessen vor dem Code“); `TGT-CT`, `REF-CT`, `SRC-CT` und die Doubles stehen aus — **Ausgang:** weiter offen;
  Träger: `slice-152` (`open-iam-testing`, nach `slice-148` und `slice-141`; `SRC-CT-01` bis `-04` zusätzlich nach
  `slice-142` und `slice-140`, `SRC-CT-05` hängt nur an `FieldKey`); Trigger: Annahme von
  [ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md).
- `IdentitySource` hängt am Typ `OperatorBinding` — **Ausgang:** weiter offen; Träger: `slice-142` (`IdentitySource`
  und die vier `SOURCE_*`-Codes); Vorbedingung `slice-140` (`OperatorBinding`); Trigger: `slice-140` liegt in `done/`.
- Die Angleichung von `ProvisioningTarget` an `SPEC-450` und `SPEC-452` steht aus; der Keycloak-Connector des
  Durchstichs bleibt unverändert und grün — **Ausgang:** weiter offen; Träger: Halbsätze der Zeilen
  `wave-005-iam` und `wave-006-adapter` der Roadmap; Trigger: Start des Slice, der den Connector bzw.
  `open-iam-provisioning` an den Port angleicht.
- `FieldKey` (`SPEC-509` Nr. 1): Die Lesart ist festgelegt (`SPEC-509` Nr. 1 a) bis c)); `FieldKeyTest` deckt sie —
  **Ausgang:** entfallen.
- Spec-Lücken zu `IdentitySource`, jetzt gelesen: `SourceRecord.defect` ist ein Wahrheitswert (`SPEC-358` Nr. 1);
  `IdentitySource.open` wirft eine `BlfException` mit `SOURCE_UNAVAILABLE`, `SOURCE_FORMAT_INVALID`,
  `SOURCE_LIMIT_EXCEEDED` oder `SOURCE_COLUMN_MISSING`, auch beim Durchlauf von `records()`, und liefert nie einen
  Teilinhalt als `SourceSnapshot`. Die vier `SOURCE_*`-Codes in `ErrorCode` und die Deklaration von `IdentitySource`
  trägt `slice-142` — **Ausgang:** weiter offen; Träger: `slice-142`; Trigger: Schnitt von `IdentitySource`.
- Bei Annahme von [ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) (heute `Proposed`) meinen die
  Zeile `blf-testing` in §3 und die Fälle `open-iam-testing`; ein Fall in `blf-testing` oder eine Kante von dort auf
  `open-iam-api` weist heute `make architecture-check` ab — **Ausgang:** weiter offen; Träger:
  [ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md)
  und `slice-152`; Trigger: Annahme der ADR.
- Keine Prüfung hält die Signaturen von `TargetReferencePort`, `TargetReferences`, `ReferenceSession` und die Menge von
  `ReferenceOutcome`; es gibt keinen Aufrufer und keine Umsetzung (Verifikation V-6). — **Ausgang:** weiter offen;
  Träger: `slice-147` (Signaturstand der Ports) und `slice-152`; Trigger: Start von `slice-147`.
- Die KDoc von `TargetReferencePort`, `TargetReferences` und `FieldFlowDirectory` nennt Umsetzungen, die es noch nicht
  gibt (Verifikation V-8). — **Ausgang:** weiter offen; Träger: die Slices der Umsetzungen (`wave-005-iam`,
  `wave-006-adapter`); Trigger: Start des Slice, der die erste Umsetzung baut.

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

Gegenstand: Die Fälle `TGT-CT`, `REF-CT`, `SRC-CT` mit Doubles gehen an `slice-152`, `IdentitySource` mit den
`SOURCE_*`-Codes an `slice-142`, die Angleichung von `ProvisioningTarget` an die Halbsätze von `wave-005-iam` und
`wave-006-adapter` der Roadmap.

- **Was hat funktioniert:** Bau (Implementer-Subagent), Review und Verifikation je in frischem Kontext, die Verifikation
  auf einer anderen Maschine als der Bauer. `FieldKey.sameAs` ist durch Fälle und zehn Mutanten gehalten, die vier
  `ErrorCode`-Zusätze durch `ErrorCodeTest`. Beleg: Die drei Durchstich-Targets enden auf `main` (3fb5474c) mit Exit 0
  (`make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg`), `make gates` auf dem Closure-Stand mit
  Exit 0; seit 3fb5474c ändert `src/main` allein KDoc (`Errors.kt`, `FieldFlow.kt`).
- **Was ging anders als geplant:** Die DoD sagte `TGT-CT`, `REF-CT`, `SRC-CT`, `IdentitySource` und die Angleichung von
  `ProvisioningTarget` zu. Gebaut ist der Teil, den die Architektur trägt: `blf-testing` darf `open-iam-api` nicht
  erreichen ([ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md),
  `Proposed`), `IdentitySource` braucht `OperatorBinding` aus `slice-140`, die Angleichung ist
  Connector-Umfang. Der Architect schloss die Spec-Lücken zu `FieldKey`, `SourceRecord.defect` und `IdentitySource.open`
  nach dem Bau.
- **Berichte:** [Review](../../../reviews/2026-12-03-slice-141-review.md),
  [Verifikation](../../../reviews/2026-12-03-slice-141-verifikation.md).
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert):** Vor dem Schnitt
  eines Slice, der Fälle gegen ein Testkit verlangt, prüft der Plan, ob das Testkit den Port erreichen darf
  (Modulmatrix, `make architecture-check`); die Messung steht in §3 vor dem Code, nicht erst im Lauf. Es wurde nichts
  verkörpert, deshalb steht kein Feld `liegt in`.
- **Beobachtungs-Register (`../observations/`):** `BEO-ALL/dod-sagt-ungebautes-zu` trat wieder auf (DoD sagte
  `TGT-CT`, `IdentitySource` und die Angleichung zu); der Fund steht als Datei unter `evidence/`.
- **Folge-Slices:** `slice-142`, `slice-152`; die übrigen Punkte stehen mit Träger und Trigger in §6.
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

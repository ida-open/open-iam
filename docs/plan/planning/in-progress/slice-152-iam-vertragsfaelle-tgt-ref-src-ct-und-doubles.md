# Slice slice-152: IAM-Vertragsfälle `TGT-CT`, `REF-CT`, `SRC-CT` und ihre Doubles in `open-iam-testing`

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung);
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung);
[LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen);
[LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität);
[ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) (`Proposed`),
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md),
[ADR-0067](../../adr/0067-port-module-und-domain-modelle.md).

**Berührte Spec-Stellen:** `SPEC-299` · `SPEC-110` · `SPEC-450` · `SPEC-501` · `SPEC-358` · `SPEC-509` · `SPEC-279` ·
`SPEC-081` · `SPEC-304` · `SPEC-300`

**Verantwortlich:** Claude Code (Maschine w3, Zweig `slice-152`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Vertragsfälle der IAM-Driven-Ports stehen mit ihren Doubles in `open-iam-testing`: `REF-CT-01` bis `-03`
(`TargetReferencePort`, `SPEC-501`), `SRC-CT-01` bis `-05` (`IdentitySource`, `SPEC-358`, `SPEC-509` Nr. 1) und
`TGT-CT-01` bis `-15` (`ProvisioningTarget`, `SPEC-450`); je Fall läuft er grün gegen ein vertragskonformes Double und
rot gegen eines mit eingespielter Verletzung. Dazu stehen `ISO-08` und `ISO-09` (`SPEC-304` Nr. 1, `SPEC-299` Nr. 2 b))
für die Driving Adapter von IAM: ein Einstieg, den ein Aufrufer mit seinem Adapter und den Mitteln nach `SPEC-299` Nr. 2
d) füllt, hier gegen ein Double, das den Vertrag erfüllt, und eines mit Verletzung. Der Slice ist der Träger, den
`slice-141` §3 und §6 für `TGT-CT`, `REF-CT` und `SRC-CT` und `slice-142` für `ISO-08` und `ISO-09` nennen;
`slice-148` legt das Modul an und liefert keinen Fall.
`ISO-09` ruft `IssuerRejectionPort.record` (`slice-136`) und prüft `ISSUER_TENANT_REJECTED` im Audit der Installation.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Das Modul `open-iam-testing` und `make contract-test` über beide Testkit-Module — `slice-148`; dieser Slice füllt den
  Ort, den `slice-148` anlegt.
- Die Deklaration von `TargetReferencePort` und `FieldKey` — `slice-141` (in `done/` vor dem Start); die von
  `IdentitySource` und der vier `SOURCE_*`-Codes — `slice-142`.
- Die Angleichung von `ProvisioningTarget` und `TargetMapping` an `SPEC-450`, `SPEC-452` (`checkMapping`,
  `listAccounts`, `runDate`) und der Nachzug von Connector und `open-iam-provisioning` — `wave-005-iam` und
  `wave-006-adapter` (Zeilen der Wellentabelle der Roadmap). Die Fälle, die eine dieser Operationen verlangen, laufen
  erst mit ihr; dieser Slice schreibt für sie keinen Stub, der ohne Verhalten antwortet (erfundener Vertrag).
- Adapter, die die Fälle bestehen (Connectoren, Quell-Adapter, Fake-Zielsystem `SPEC-205`) — `wave-006-adapter`; hier
  allein Doubles.
- Der Beispiel-Adapter `OWN-ADAPTER-06` (`SPEC-299` Nr. 5) — `slice-147`, das ihn führt; er setzt `SRC-CT` voraus und
  folgt diesem Slice.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `REF-CT-01` bis `-03`, `SRC-CT-01` bis `-05` und `ISO-08`, `ISO-09` (als Driving-Adapter-Double: Mandant aus dem
      Aufruf ohne Bindung an die Authentisierung, Aussteller ohne Bindung an den Mandanten) stehen in
      `open-iam-testing` mit je einem Double, das den Vertrag erfüllt, und je einem mit eingespielter Verletzung; jeder
      Fall ist grün gegen das erste, rot gegen das zweite (Mutationsprobe am Double).
- [ ] `TGT-CT-01` bis `-15` stehen in `open-iam-testing` gegen ein Double des `ProvisioningTarget`, soweit der Port sie
      heute trägt; jeder Fall, der `checkMapping`, `listAccounts` oder `runDate` aus `Clock` verlangt, ist im Bericht
      als nicht lauffähig benannt, mit Träger und Trigger (Angleichung, siehe §1), nichts erfunden.
- [ ] `make gates` grün; `make contract-test` führt die neuen Fälle im Lauf mit `blf-testing` und im Bericht
      (`SPEC-081`) mit `modul`.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist (`docs/developer/bauen-und-testen.md`).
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
| `open-iam-testing` (`src/test`: Fälle `REF-CT`, `SRC-CT`, `ISO-08`, `ISO-09`) | neu | Fälle nach `SPEC-501`, `SPEC-358`, `SPEC-509` Nr. 1, `SPEC-304` Nr. 1 gegen Doubles |
| `open-iam-testing` (`src/test`: Fälle `TGT-CT`) | neu | Fälle nach `SPEC-450` gegen ein Double des heutigen Ports |
| `open-iam-testing` (`src/main` oder `src/test`: Doubles) | neu | je Port ein vertragskonformes Double und eines mit Verletzung; wo sie liegen, folgt dem Aufbau von `slice-148` |
| `docs/developer/bauen-und-testen.md` | update | Fälle der IAM-Ports in `make contract-test` |

- Lesung vor dem Code: je Fall Zeile und Erwartung der Fall-Tabelle der genannten `SPEC-*`; der Bau schreibt sie nicht
  um. Ein Fall, den der Port von `slice-141` oder `slice-142` nicht tragen kann, steht im Bericht als Spec-Lücke
  oder als Fall mit Träger, nicht als erfundener Stub.
- `SRC-CT-05` (`sameAs`) hängt allein an `FieldKey` aus `slice-141`; `SRC-CT-01` bis `-04` hängen an `IdentitySource`
  aus `slice-142`. Der Plan führt alle fünf, weil `SPEC-358` sie als eine Reihe führt.
- `ISO-08` und `ISO-09` laufen im Gerüst von `slice-134` gegen `TenantAdministrationPort` und die Driving Ports aus
  `slice-142`; `ISO-09` ruft die Mandantenverwaltung und die Liste der Mandanten (`SPEC-304` Nr. 1).
- Die drei Punkte der DoD (`REF-CT`/`SRC-CT`, `TGT-CT`, Gate-Lauf) sind unabhängig lieferbar; wächst `TGT-CT` über die
  Aufwandsgrenze, geht es in einen eigenen Slice (Rückführung unten).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-148` (Modul `open-iam-testing`) und `slice-141` (`TargetReferencePort`,
`FieldKey`) liegen in `done/`; für `SRC-CT-01` bis `-04`, `ISO-08` und `ISO-09` auch `slice-142` (Deklaration von
`IdentitySource` und der Driving Ports), die selbst `slice-140` (`OperatorBinding`) voraussetzt; liegt `slice-142` noch
nicht in `done/`, startet der Slice mit `REF-CT` und `TGT-CT`, und `SRC-CT-01` bis `-04`, `ISO-08`, `ISO-09` folgen
(Start der `ISO`-Fälle nach `slice-148` und `slice-142`). Für `ISO-09` liegt auch `slice-136` in `done/`
(`IssuerRejectionPort`). Kein Slice, der dieselben Dateien in `open-iam-testing` ändert, liegt in `in-progress/`.
[ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) steht auf `Proposed`; ein Bau darauf trägt das
Risiko `BEO-ALL/abweichung-gedeckt-von-proposed-adr`.

Kein Kreis: `slice-141` und `slice-148` nennen diesen Slice als Folge, nicht als Voraussetzung; er geht `slice-147`
(`OWN-ADAPTER-06`) voraus.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): `TGT-CT` allein füllt den Lauf; die Fälle teilen sich dann in
  zwei Slices nach Familie (`REF-CT`/`SRC-CT`, `TGT-CT`).
- `in-progress` → `open` (blockiert — Carveout?): [ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md)
  wird anders angenommen, oder eine `SPEC-*` der Fall-Tabellen ändert Name, Operation oder Typ eines Ports.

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

- [ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) steht auf `Proposed`; wird sie anders
  angenommen, ist das Nacharbeit an Ort und Doubles — **Ausgang:** bei Closure.
- Die Fälle `TGT-CT`, die `checkMapping`, `listAccounts` oder `runDate` verlangen, laufen vor der Angleichung nicht;
  ihr Maß fehlt dann bis `wave-005-iam` bzw. `wave-006-adapter` — **Ausgang:** bei Closure (weiter offen mit Träger
  der Roadmap-Zeilen, falls die Angleichung dann nicht liegt).
- `SRC-CT-01` bis `-04`, `ISO-08` und `ISO-09` warten auf `slice-142`, das auf `slice-140` wartet; die Reihenfolge
  verzögert den Slice, nicht den Plan — **Ausgang:** bei Closure.
- Der Slice liegt an der Aufwandsgrenze (drei Familien von Fällen); erreicht
  `BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze`
  mit ihm 3×, ist sie eine Lücke — **Ausgang:** bei Closure.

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

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/abweichung-gedeckt-von-proposed-adr` (Risiko in §4),
`BEO-ALL/slice-ueber-der-grenze-der-liefer-punkte` (höchstens drei Liefer-Punkte, gezählt in §2: drei),
`BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze` (Risiko in §6). Die Zähler-Stände zählt die Sichtung bei Start.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

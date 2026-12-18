# Slice slice-531: Stand und Code fremder Ausnahmen an den Fangstellen außerhalb des Ladens

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit).

**Berührte Spec-Stellen:** `SPEC-041` e), h) und i) · `SPEC-442` Nr. 1 · `SPEC-382` Nr. 1 b) · `SPEC-386` Nr. 5 ·
`SPEC-004` j) · `SPEC-441` Nr. 2 a).

**Verantwortlich:** pt9912 mit Claude, Zweig `slice-531`

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** An jeder Stelle, die eine `RejectedRulePackageLoad` oder `RejectedModelLoad` fängt und daraus ein
Audit-Ereignis eines Ladevorgangs mit Stand und Code macht, vergibt allein die eigene Prüfung beim Laden Stand und Code.
Eine solche Ausnahme aus einem anderen Vertrag im selben Block erhält den Ausgang, den die Spec-Stelle der Fangstelle
nennt, ohne Stand. Die Stellen sind:

- `RulePackageCatalog.Rejection.unless` (`blf-catalog`): Im Block liegen neben der Prüfung beim Laden
  `RecordStore`, `AuditWriter` und `TenantAllowlist.ordered`.
- `ObjectTransactions.executePrepared` (`blf-engine`, `SPEC-442` Nr. 1).
- `RecalculationRunner.expireFailure` und `processJob` (`blf-engine`).
- `RuleActivationWork.verifiedStand` (`blf-engine`).
- `ObjectComponent.checkActiveModel` (`blf-engine`, `SPEC-386` Nr. 5).
- `ObjectProcessRelationCommands.checkActiveModel` (`blf-engine`), mit dem Merge von `main` in slice-376 hinzugekommen.
  Es gilt dasselbe Fangmuster wie bei `ObjectComponent`.
- `DefaultAuthorizationStep` (`blf-security`, `SPEC-382` Nr. 1 b)): `policyAttempt` reicht eine `RejectedModelLoad`
  auch aus `policyData.view` durch, und der Fang um `policy.decide` macht daraus ein Ereignis mit Stand.

**Planänderung (Implementer, 2026-12-18):** Dazu kommt die Ladestelle `RulePackageCatalog.modelCandidate`
(`blf-catalog`). Sie gibt jeder `BlfException` ihres Blocks den Stand und bringt ihn über `compiler.check` an
`Rejection.unless` (§3, Messung vor dem Code).

Herkunft: slice-376 §6, „Rest der Klasse aus der Nachschau N-3“, Klasse „Code einer fremden Ausnahme übernommen“
(Code-Review F-1, Nachschau N-3, Nachverifikation NV-3 von slice-376). Im Bestand erzeugt kein Adapter die beiden
Typen. Die Stellen halten also heute, aber kein Fall wird rot, wenn ein Vertrag im Block sie wirft.

**Zustandsraum:** Je Stelle die Quelle der gefangenen Ausnahme mit zwei Ständen, eigene Prüfung beim Laden der Stelle
oder anderer Vertrag im Block. Dazu je Quelle die Typen `RejectedRulePackageLoad`, `RejectedModelLoad`,
`BlfException` mit einem Code der Prüfung beim Laden (`RULE_PACKAGE_INTEGRITY_FAILED`) und `IllegalArgumentException`.
Die eigene Prüfung ist die Kontrolle (Stand, Code, Ereignis wie heute). Die Zellen des anderen Vertrags erwarten kein
Ereignis eines Ladevorgangs, keinen Stand und den Ausgang nach der Spec-Stelle der Fangstelle.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Ladestellen `checkedLoad`, `activeModel`, `PackageApprovals.keys`, `TenantModelPolicy.attempt`,
  `ModelRightsChangeGuard.open` und `ProcessKernel.step`: Sie hat slice-376 geschlossen, mit Fall und Mutation.
- `ProcessKernel` wertet einen Code aus `stepSource` weiter nach dem Code aus (`OWN_ADVANTAGE_REJECTED` eines
  Befehls): Das trägt
  [slice-530](../open/slice-530-ausloesende-eintraege-nach-rolle-in-beiden-pfaden-waehlen.md) (Nachschau N-2 von
  slice-376).
- Kein neuer Fehlercode und kein neuer Typ in `blf-api`: Die Stellen unterscheiden die Quelle über interne Typen oder
  über die Lage des Fangs, wie slice-376 mit `LoadCheckFailed` und `stepSource`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Matrix: §3 trägt vor dem ersten Fall je Stelle die Zellen des Zustandsraums aus §1 mit Erwartung und
      Spec-Stelle, dazu die Satztabelle der zitierten Spec-Stellen. Jeder Satz hat einen Ausgang: Zelle mit Fall, Probe
      mit Träger oder Ausnahme mit Grund. Nennt die Spec-Stelle einer Fangstelle den Ausgang einer fremden Ausnahme
      nicht, entscheidet der Architect vor dem Code, mit Zeile in der Historie.
- [x] Stellen: Je Stelle aus §1 ein Fall zu
      [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) und
      [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit). Ein Vertrag im
      Block wirft die Typen der Matrix, und der Fall zeigt den Ausgang nach Spec ohne Stand und ohne Ereignis eines
      Ladevorgangs; ausgenommen ist P2, wo `ProcessKernel` die fremde Ausnahme nach der Fangstelle als Ladeabweisung
      wertet (§3 „Grenzen des Wegs, benannt statt gebaut“, Träger
      [slice-550](../in-progress/slice-550-vorgang-der-ladeabweisungen-im-prozesspfad-oeffnen.md); die Closure hat den
      Träger von slice-530 umgehängt, §7). Die eigene Prüfung bleibt mit Stand und Ereignis die Kontrolle. Der Code
      folgt.
- [x] Mutation: Je Stelle eine Mutation, die der fremden Ausnahme wieder Stand oder Code gibt, in einer Wegwerfkopie
      (`AGENTS.md` §6). Jede ist rot und steht mit Commit in §3.
- [x] Tags: Jeder neue oder geänderte Fall trägt seine Kennungen als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [x] `make gates` grün; `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)). E2E nach `SPEC-542` Anm. 10 Nr. 6 b),
      wenn der Diff einen Auslöser nach Nr. 7 ändert.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/domain/blf-model/src/main/` (`LoadRejections`) | neu | Vermerk der Abweisungen eines Ladevertrags im laufenden Vorgang (§3, Weg) |
| `blf/core/blf-catalog/src/main/` (`RulePackageCatalog`, `Rejection.unless`, `modelCandidate`; `PackageContentReader` allein KDoc) | update | Stand allein aus der Prüfung beim Laden der Aktivierung; `modelCandidate` nach der Planänderung in §1 |
| `blf/core/blf-engine/src/main/` (`ObjectTransactions`, `RecalculationRunner`, `ObjectComponent`, `ObjectProcessRelationCommands`) | update | Stand und Code allein aus der eigenen Prüfung; `RuleActivationWork` bleibt unverändert, A2 hält ihren bestehenden Fang |
| `blf/core/blf-security/src/main/` (`DefaultAuthorizationStep`) | update | `RejectedModelLoad` aus `policyData.view` ist ein Ausfall ohne Stand (`SPEC-382` Nr. 1 b)) |
| `blf/core/blf-engine/src/main/` (`RuleStands`, `ObjectMutationRights`, `RecalculationPreparation`, `RecalculationRightCheck`, `RecalculationScheduler`) | update | Aufrufe der Ladeverträge vermerken ihre Abweisung (§3, Weg) |
| `blf/core/blf-catalog/src/test/`, `blf/core/blf-engine/src/test/`, `blf/core/blf-security/src/test/`, `blf/testing/blf-testing/src/test/`, `blf/testing/blf-model-tests/src/test/` | update | Fälle je Zelle der Matrix, nach dem Negative der Anforderung zu Regelpaketen und Punkt n) der Anforderung zum Audit (Bezug im Kopf) |
| `spec/specification.md` | update, nur nach Entscheidung des Architects | Ausgang einer fremden Ausnahme, wo die Stelle ihn nicht nennt |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`) |
| `stempel/` | update | Stempel, die `make gates` und `make integration-test` schreiben (`AGENTS.md` §3.8) |

- Der Implementer liest vor der Matrix je Stelle, welche Verträge im Block liegen, und hält die Menge gegen den
  Bestand (`grep` über `catch (failure: Rejected`), wie die Tabelle zu Review F-1 in slice-376 §3.

### Messung vor dem Code (Implementer, 2026-12-18)

Gelesen wurden: `SPEC-041` d), e), h) und i), `SPEC-442` Nr. 1 bis 6, `SPEC-382` Nr. 1 b), `SPEC-386` Nr. 5,
`SPEC-004` j) (Absatz „Gelesen und unverändert“), das Negative von
[LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete), §3, §6 und §7 von
slice-376 und die Fänge im Bestand (`grep` über `catch (failure: Rejected` und `catch (rejection: Rejected` in den
Hauptquellen unter `blf/`).

Die Menge der Fänge gegen §1: Außerhalb der Ladestellen fangen `RulePackageCatalog.Rejection.unless`,
`ObjectTransactions.executePrepared`, `RecalculationRunner.expireFailure` und `processJob`,
`RuleActivationWork.verifiedStand`, `ObjectComponent.checkActiveModel`, `ObjectProcessRelationCommands.checkActiveModel`
und `DefaultAuthorizationStep.authorize`. Das sind die Stellen aus §1, keine fehlt und keine kommt hinzu. Die übrigen
Fänge sind Ladestellen (`TenantModelPolicy`, `PackageApprovals.keys`, `RulePackageCatalog.checked`,
`PackageContentReader`) oder liegen in `ProcessKernel` und `ProcessClaimPlanner` (§1, slice-376).

Eine Ladestelle derselben Klasse fehlt in der Liste von slice-376: `RulePackageCatalog.modelCandidate` gibt **jeder**
`BlfException` aus seinem Block den Stand, auch einer aus `RecordStore` beim Lesen des Lebenszyklus. Die Aktivierung
eines Modells erreicht sie über `compiler.check` in `Rejection.unless`. **Planänderung (Implementer, 2026-12-18):** Der
Slice nimmt sie mit, mit Fall und Mutation. Grund: Sie bringt den Stand einer fremden Ausnahme an die Fangstelle
`Rejection.unless`, die §1 nennt; der Weg ist derselbe wie an `checkedLoad` und `activeModel`.

**Weg.** Die Quelle einer Ladeabweisung entscheidet am Aufruf des Ladevertrags, nicht am Typ. Ein Ladevertrag ist ein
Aufruf, dessen Abweisung nach `SPEC-041` i) ein Ereignis verlangt: in `blf-engine` `RuleStands` (Laden eines Stands),
`ObjectMutationModelSource.active`, `RightsChangeGuard.open` und `RecalculationRightsSource.current`, im Katalog
`checkedLoad` und `PolicyModelCompiler.check` (lädt den entgegengenommenen Modellstand über `modelCandidate`). Der
Aufruf vermerkt eine Abweisung seiner Art (`RejectedRulePackageLoad` bzw. `RejectedModelLoad`) im laufenden Vorgang; die
Fangstelle öffnet den Vorgang und gibt allein einer vermerkten Abweisung Stand und Code. Der Vermerk liegt in
`blf-model` (`LoadRejections`), weil Katalog und Engine ihn brauchen; er gilt im Faden des Vorgangs und verfällt mit
ihm.

Ein interner Typ je Modul wie `LoadCheckFailed` trägt hier nicht: Die Ladeabweisungen der Engine verlassen ihre
Fangstellen auf mehreren Wegen unverändert, etwa aus einem Befehl eines Prozesses an `ProcessKernel`, das eine
`RejectedRulePackageLoad` des Befehls auditiert (slice-376, `stepSource`). Ein anderer Typ dort änderte diesen Weg. Der
Vermerk ändert keinen Typ und keinen Weg außerhalb der Fangstellen.

**Matrix der Stände** (Zelle: Quelle und Typ → Erwartung, Spec-Stelle). Die fremden Typen je Stelle sind
`RejectedRulePackageLoad`, `RejectedModelLoad`, `BlfException` mit `RULE_PACKAGE_INTEGRITY_FAILED` und
`IllegalArgumentException`. „Eigen“ ist die Kontrolle.

- K1 `Rejection.unless` (Aktivierung), eigen: `checkedLoad` eines aktiven Stands → `REJECTED` mit `ruleApproval`
  `LOADED` und dem Stand, Code der Prüfung; `SPEC-041` i). Kontrolle: `FreigabenachweisTest` „Aktivierung mit
  beschaedigtem Vorgaenger erfasst den versuchten Ladevorgang“.
- K2 `Rejection.unless`, fremd: `RecordStore` beim Lesen der aktiven Stände wirft eine der drei `BlfException` →
  Aktivierung abgewiesen mit deren Code, ein Ereignis `REJECTED` des Aufrufers mit diesem `reasonCode` ohne `LOADED`,
  aktiver Stand unverändert; `SPEC-041` e) letzter Satz und h). `IllegalArgumentException` → erreicht den Aufrufer
  unverändert, kein Ereignis, aktiver Stand unverändert (kein Abschnitt verlangt eines).
  Gemessen: `AuditWriter` und `TenantAllowlist.ordered` liegen nicht im Block (`ordered` umschließt die Transaktion,
  `audit.append` steht danach); `PackageApprovals` nimmt Ladeabweisungen der Schlüssel seit slice-376 den Stand.
- K3 `Rejection.unless`, fremd im Modellpfad: `PolicyModelCompiler.checkCandidate` bei der Entgegennahme wirft
  `RejectedModelLoad` → wie K2 (kein gespeicherter Stand wird geladen).
- K4 `modelCandidate` (Planänderung), eigen: Digest des gespeicherten Modellstands passt nicht → Aktivierung mit
  `LOADED`; Kontrolle `ModellKatalogTest`. Fremd: `RecordStore` beim Lesen des Lebenszyklus wirft
  `BlfException(PERSISTENCE_UNAVAILABLE)` → Aktivierung abgewiesen mit diesem Code, kein `LOADED`; `SPEC-041` i), h).
- O1 `ObjectTransactions.executePrepared`, eigen: `ObjectMutationModelSource` wirft `RejectedModelLoad` →
  `POLICY_UNAVAILABLE`, Ereignis `LOADED` mit dem Stand und dem Code der Abweisung; `RuleStands` mit falschem Digest →
  Code der Abweisung, Ereignis `LOADED`; `SPEC-041` i), `SPEC-442` Nr. 1. Kontrolle Regeln:
  `RecalculationLoadAuditTest` „falscher Digest verwirft die Mutation …“; Modell: neuer Fall.
- O2 `ObjectTransactions.executePrepared`, fremd: `ObjectStore.update` wirft einen der vier Typen → die Operation
  scheitert mit dem Code der Ausnahme ohne Stand, keine Wirkung, kein Ereignis `RULE_PACKAGE_CHANGE`; eine
  `IllegalArgumentException` erreicht den Aufrufer unverändert. Für eine fremde Ausnahme verlangt kein Abschnitt ein
  Ereignis, `SPEC-442` gilt nicht (Satz 2 dort).
- O3 wie O2 an einer Objektkomponente ohne gebundene Prüfung (Weg über `ObjectComponent.checkActiveModel`, kein aktives
  Modell); `SPEC-386` Nr. 5 nennt allein das nicht auswertbare Modell.
- C1 `ObjectComponent.checkActiveModel`: Der Block umfasst allein den Ladevertrag `catalog.activeModel`; eine fremde
  Ausnahme kann ihn nicht erreichen. **Ausnahme mit Grund**; die fremden Verträge der Operation hält O3. Kontrolle:
  `ObjectMutationCommandRightsTest` „ein abgewiesenes Laden des Modells weist die Operation ab und steht im Audit“.
- P1 `ObjectProcessRelationCommands.checkActiveModel`, eigen: `catalog.activeModel` wirft `RejectedModelLoad` →
  `CommandRejected` mit `POLICY_UNAVAILABLE` und Ereignis `LOADED` mit Stand; `SPEC-386` Nr. 5, `SPEC-041` i). Neuer
  Fall (keiner im Bestand).
- P2 dieselbe Operation, fremd: `ObjectStore.typeOf` wirft einen der drei `BlfException`-Typen → kein
  `CommandRejected` mit Ereignis, die Ausnahme verlässt den Befehl mit ihrem Code; `IllegalArgumentException`
  unverändert. Ob `ProcessKernel` sie danach auditiert, ist dessen Weg (§1).
- R1 `RecalculationRunner.processJob`, eigen: `RuleStands` bzw. `RecalculationRightsSource` → `RETRY` bzw. nach
  Erschöpfung Ladeaudit; Kontrolle `RecalculationLoadAuditTest`. R2 fremd: `ObjectStoreReads.find` in der Vorbereitung
  wirft einen der vier Typen → gescheiterter Versuch nach dem Code ohne Ladeaudit (`countsAttempt`), kein Ereignis
  `RULE_PACKAGE_CHANGE`; `SPEC-004` j) letzter Satz vor dem Absatz, d) und e).
- R3 `RecalculationRunner.expireFailure`, eigen: Kontrolle `RecalculationLoadAuditTest` „abgelaufene letzte Lease …“
  (beide). R4 fremd: `ObjectStoreReads.find` in `checkReloads` wirft `RejectedModelLoad` bzw. `RejectedRulePackageLoad`
  mit einem Code außerhalb von `RULE_SNAPSHOT_UNAVAILABLE` und `POLICY_*` → die Übernahme scheitert mit dem Code ohne
  Stand, kein Ladeaudit, Auftrag unverändert.
- A1 `RuleActivationWork.verifiedStand`, eigen: `standAt` wirft `RejectedRulePackageLoad` → Ladeaudit; Kontrolle
  `RuleActivationWorkTest`. A2: Der Fang umfasst allein `standAt`; die übrigen Verträge des Laufs liegen außerhalb.
  Fall: `ObjectStoreReads.page` wirft `RejectedRulePackageLoad` → kein Ladeaudit, die Ausnahme verlässt den Lauf.
- S1 `DefaultAuthorizationStep.authorize`, eigen: `PolicyPort.decide` wirft `RejectedModelLoad` →
  `AuditedAuthorizationRejection` mit `POLICY_UNAVAILABLE` und Ereignis `LOADED`. S2 fremd: `PolicyDataSource.view`
  wirft `RejectedModelLoad` → `BlfException(POLICY_UNAVAILABLE)` ohne Stand und ohne Ereignis; `SPEC-382` Nr. 1 b)
  („Ausfall beim Bilden der Lesesicht“). Die übrigen drei Typen aus der Sicht ergeben schon heute `POLICY_UNAVAILABLE`.

**Satztabelle der zitierten Stellen** (Satz → Ausgang):

| Stelle, Satz | Ausgang |
|---|---|
| `SPEC-041` i), Ereignis je abgewiesenem Vorgang mit `LOADED` | Kontrollen K1, K4, O1, P1, R1, R3, A1, S1 |
| `SPEC-041` i), Weg nach `SPEC-442`, auch lesend | O1 (Abweisung, Rücksetzen, Ereignis, dann Code); lesend: Ausnahme mit Grund, der Slice ändert den lesenden Weg nicht |
| `SPEC-041` e) letzter Satz, h) (jede Abweisung `REJECTED`) | K2, K3 |
| `SPEC-442` Satz 2 (gilt, wenn ein Abschnitt ein Ereignis verlangt) | O2, O3 |
| `SPEC-441` Nr. 2 a), Fehler aus `work` wird nach dem Zurückrollen weitergegeben | O2, P2, A2, R4 (Code ohne Stand, Entscheidung des Architects unten) |
| `SPEC-442` Nr. 1 a) bis d) | O1 (Bestand, unverändert) |
| `SPEC-442` Nr. 2 bis 6 | Ausnahme: der Slice ändert Transaktionsfolge und Schreibfehler nicht |
| `SPEC-382` Nr. 1 b), Ausfall beim Bilden der Lesesicht | S2 |
| `SPEC-382` Nr. 1 b), `rejectedStand` bei Prüfung beim Laden | S1 (Bestand, Weg über `decideForAuthorization`) |
| `SPEC-382` Nr. 1 b) übrige Sätze (`HIDE`, Codes, `Error`, `TransactionFailed`) | Ausnahme: unverändert, Fälle im Bestand von `SecurityTest` |
| `SPEC-386` Nr. 5, nicht auswertbares Modell | C1, P1 |
| `SPEC-386` Nr. 5 übrige Sätze (Vorteil, Aufwand) | Ausnahme: nicht berührt |
| `SPEC-004` j), Prüfung des letzten Versuchs mit `POLICY_*` | Ausnahme mit Grund, §6 Risiko 2 unten |

**Risiko 2 aus §6, entschieden durch die Matrix:** `expireFailure` wertet eine `BlfException` ohne Stand weiter nach
ihrem Code aus (`RULE_SNAPSHOT_UNAVAILABLE` schreibt, `POLICY_*` lässt den Auftrag unverändert). `SPEC-004` j) knüpft
den Ausgang an das Ende der Prüfung des letzten Versuchs, nicht an den Vertrag, der den Code wirft. Das gehört nicht zur
Klasse „Stand und Code einer fremden Ladeabweisung“; der Slice ändert es nicht.

**Grenzen des Wegs, benannt statt gebaut:**

- Ein fremder Vertrag, der selbst einen Ladevertrag der Engine aufruft, gibt dessen vermerkte Abweisung weiter; sie
  zählt als eigene. Im Bestand ruft kein Adapter einen Ladevertrag.
- `PolicyModelCompiler.check` zählt als Ganzes als Ladevertrag; eine `RejectedModelLoad` aus den Sichten seiner
  Prüffälle trüge den Stand. Im Bestand werfen die Sichten keine.
- `ProcessKernel` wertet jede `RejectedRulePackageLoad` eines Befehls als Ladeabweisung, auch eine aus einem fremden
  Vertrag im Befehl (P2). Das liegt in `ProcessKernel.step`, das §1 ausschließt; Träger
  [slice-550](../in-progress/slice-550-vorgang-der-ladeabweisungen-im-prozesspfad-oeffnen.md) b).
- Im Prozesspfad öffnet keine Fangstelle einen Vorgang: `ProcessKernel` ruft `ObjectProcessRelationCommands` außerhalb
  von `LoadRejections.within`. Die Markierungen dort (`guard.open` und die Quellen in `prepareRelation`) vermerken
  daher nichts, und ihr Entfernen bleibt grün. Ausnahme mit Grund: Den Ausgang einer Ladeabweisung im Befehl trägt
  `ProcessKernel` (§1); ein Vorgang dort macht die Markierungen wirksam, ohne sie zu ändern. Träger
  [slice-550](../in-progress/slice-550-vorgang-der-ladeabweisungen-im-prozesspfad-oeffnen.md) a), mit Fall und Mutation
  an
  `guard.open`.

**Mutationen** (Implementer, 2026-12-18): je eine in einem Wegwerf-Arbeitsbaum auf Commit `037502643`, die Zeilen
zu K2, O1, O2, O3 und C1 auf `52135102a` (Fälle in eigenen Klassen), mit dem engen Testlauf des Moduls; jede ist rot.
Die Mutation macht die Stelle so, wie sie vor dem Slice war, oder weitet einen engen Fang auf die Operation.

| Stelle (Zelle) | Mutation | rot wird |
|---|---|---|
| `Rejection.unless` (K2, K3) | `noted` nicht gefragt: jede Ladeabweisung trägt den Stand | `FremderVertragInDerAktivierungTest` „Ausnahme eines anderen Vertrags in der Pruefung der Aktivierung ist kein Ladevorgang“, `ModellKatalogTest` „eine Ladeabweisung aus der Pruefung bei der Entgegennahme ist kein Ladevorgang“ |
| `modelCandidate` (K4) | jede `BlfException` des Blocks wird `RejectedModelLoad` | `ModellKatalogTest` „ein Lesefehler beim Laden des Modellstands fuer den Compiler ist kein Ladevorgang“ |
| `checkedLoad` vermerkt (K1) | ohne `LoadRejections.rules` | `FreigabenachweisTest` „Aktivierung mit beschaedigtem Vorgaenger erfasst den versuchten Ladevorgang“ |
| `executePrepared` (O2, O3) | ohne `withoutStand` für nicht vermerkte | `FremderVertragInDerObjektoperationTest` „Ausnahme eines anderen Vertrags in der Operation ist kein Ladevorgang“ |
| Modellquelle vermerkt (O1) | `models.active` ohne `LoadRejections.model` | `FremderVertragInDerObjektoperationTest` „eine abgewiesene Quelle des Modells der gebundenen Pruefung steht als Ladevorgang im Audit“ |
| `RuleStands` vermerkt (O1, R1, R3) | `active` und `of` ohne `LoadRejections.rules` | `RecalculationLoadAuditTest` „falscher Digest verwirft die Mutation …“, „Neuberechnung mit falschem Digest …“, „abgelaufene letzte Lease holt das Ladeaudit …“ |
| `processJob` (R2) | Stand nach dem Typ | `RecalculationLoadAuditTest` „Ausnahme eines anderen Vertrags im Versuch zaehlt ohne Ladeaudit“ |
| `expireFailure` (R4) | Stand nach dem Typ | `RecalculationLoadAuditTest` „Ausnahme eines anderen Vertrags in der Pruefung der letzten Lease traegt keinen Stand“ |
| `verifiedStand` (A2) | Fang um `materialize` | `RuleActivationWorkTest` „Ladeabweisung eines anderen Vertrags im Lauf ist kein Ladevorgang“ |
| `ObjectComponent.checkActiveModel` (C1, O3) | Fang des Modells um die ganze Operation ohne gebundene Prüfung | `FremderVertragInDerObjektoperationTest` „Ausnahme eines anderen Vertrags in der Operation ist kein Ladevorgang“ |
| `ObjectProcessRelationCommands.checkActiveModel` (P2) | Fang des Modells um den ganzen Befehl | `ObjectProcessRelationCommandsTest` „ohne gebundene Pruefung traegt allein das Laden des Modells den Stand“ |
| `DefaultAuthorizationStep` (S2) | Lesesicht ohne Fang der `RejectedModelLoad` | `SecurityTest` „eine Ladeabweisung traegt den Stand allein aus der Policy, nicht aus der Lesesicht“ |

**Mutationen des Vorgangs und der Markierungen** (Implementer, 2026-12-18): je eine in einem Wegwerf-Arbeitsbaum auf
Commit `807d73e72`, mit dem engen Testlauf des Moduls. Die Mutation nimmt dem Aufruf eines Ladevertrags seine
Markierung bzw. dem Vorgang Aufräumen oder Einschluss.

| Stelle | Mutation | rot wird |
|---|---|---|
| `LoadRejections.within`, Aufräumen | ohne `noted.remove()` | `LoadRejectionsTest` „nach dem Vorgang ist nichts mehr vermerkt“ |
| `LoadRejections.within`, Einschluss | ohne `if (noted.get() != null) return block()` | `LoadRejectionsTest` „ein offener Vorgang schliesst den inneren ein“ |
| `ObjectMutationRights.prepare`, `targets.current` | ohne `LoadRejections.model` | `FremderVertragInDerObjektoperationTest` „eine abgewiesene Quelle des Modells der gebundenen Pruefung steht als Ladevorgang im Audit“ |
| `ObjectMutationRights.verify`, `models.active` | ohne `LoadRejections.model` | dieselbe |
| `ObjectMutationRights.verify`, `targets.current` | ohne `LoadRejections.model` | dieselbe |
| `ObjectComponent`, `guard.open` | ohne `LoadRejections.model` | dieselbe |
| `RecalculationScheduler.changesModelInput`, `commandRights` | ohne `LoadRejections.model` | dieselbe |
| `RecalculationRightCheck.open` | ohne `LoadRejections.model` | `RecalculationAuthorsTest` „eine abgewiesene Rechtepruefung des Rueckschreibens steht als Ladevorgang im Audit“ |
| `ObjectProcessRelationCommands`, `guard.open` | ohne `LoadRejections.model` | keiner: `blf-engine`, `blf-process` und `blf-testing` bleiben grün; Ausnahme mit Grund unter „Grenzen des Wegs“ |

**Boundary und Negative der Bezüge:** Das Negative von
[LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) („beim Laden …
abgelehnt … und der Vorfall wird auditiert“) halten die Kontrollen je Stelle; jeder fremde Fall wird rot, wenn die
Fangstelle der fremden Ausnahme Stand oder Ereignis gibt. Punkt n) von
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) (Audit einer Abweisung,
ausgeführt in `SPEC-442`) halten O1 und O2. Happy Path und Boundary beider Anforderungen betreffen das Laden nicht;
der Slice ändert dort nichts.

### Entscheidung des Architects (2026-12-18)

Geprüft: die Ableitung des Implementers zu O2, R2, R4, P2 und A2 gegen `spec/specification.md` und alle Absätze und
Kriterien von
[LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete), dazu Punkt n)
von [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit).

**Verdikt: Die Ableitung trägt; die Spezifikation bleibt unverändert.** Der Ausgang „Code der Ausnahme, kein Stand,
kein Ereignis“ folgt aus drei Stellen, die zusammen jede der fünf Zellen schließen:

- **Kein Ereignis eines Ladevorgangs:** `SPEC-041` i) knüpft das Ereignis an das Scheitern der Prüfung eines
  gespeicherten Stands beim Laden nach d). Eine Ausnahme aus `ObjectStore`, `ObjectStoreReads` oder einem anderen
  Vertrag ist keine solche Prüfung, auch wenn sie den Typ einer Ladeabweisung trägt. Das Negative von
  [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete)
  („Laden … versucht“) und seine Lesart in `SPEC-041` d) meinen den gespeicherten Stand eines Pakets oder Modells.
- **Kein anderes Ereignis:** `SPEC-442` gilt nur, wenn ein Abschnitt ein Ereignis verlangt (Satz 2), und `SPEC-123` e)
  führt die Abweisungen, für die das gilt. Die Ausnahme eines Vertrags außerhalb seiner Zusage steht dort nicht.
  Punkt n) von
  [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit)
  setzt ein verlangtes Ereignis voraus und greift deshalb nicht.
- **Code der Ausnahme, keine Wirkung:** `SPEC-441` Nr. 2 a): Wirft `work`, wird zurückgerollt und der Fehler
  weitergegeben. Das trägt O2, P2, A2 und in R4 die Übernahme, die mit dem Code scheitert. Wie die Neuberechnung
  einen Code wertet (R2, R4), sagt der Code, nicht der Vertrag: `SPEC-004` d), e) und h) und der Absatz „Gelesen und
  unverändert“ in j). Die Speicher-Verträge (`SPEC-441` Nr. 1,
  `SPEC-446` Nr. 3) sagen keine dieser Typen zu. Ein Adapter, der sie wirft, verlässt seinen Vertrag. Die Spezifikation
  bildet das nicht ab und muss es nicht. `withoutStand` nimmt den Stand und behält den Code. Mehr verlangt keine Stelle.

**Folge für den Plan:** In der Satztabelle trägt `SPEC-442` Satz 2 nur „kein Ereignis“. Den Code von O2, P2 und A2
trägt `SPEC-441` Nr. 2 a); die Satztabelle führt die Zeile mit Ausgang O2, P2, A2, R4. Code und Fälle bleiben, wie sie
sind. Die Spezifikation ändert sich nicht, deshalb entsteht keine Zeile in ihrer Historie. Der DoD-Punkt „entscheidet
der Architect vor dem Code“ ist mit diesem Abschnitt erfüllt. Die Rückführung nach §4 („mehr als zwei Stellen erst
festlegen“) ist nicht eingetreten: Keine der fünf Zellen brauchte eine neue Festlegung.

**Akzeptierte Negative** (bewusst ohne Folge-Slice):

- Eine fremde `RejectedModelLoad` behält in `processJob` ihren eigenen Code. In R2 trägt sie
  `RULE_PACKAGE_INTEGRITY_FAILED` und zählt als Versuch (`attempts` 1); nach `SPEC-004` h) zählt jeder Code außer
  `POLICY_UNAVAILABLE` und `POLICY_LIMIT_EXCEEDED`. Ein Adapter, der sie dauerhaft außerhalb seines Vertrags wirft,
  bringt den Auftrag deshalb nach `MAX_RECALC_ATTEMPTS` Versuchen in die Quarantäne. Allein eine fremde Abweisung mit
  einem Code `POLICY_*` zählt nicht und hält den Auftrag ohne Quarantäne in der Wiederholung. Das folgt aus dem
  Wortlaut, und ein solcher Adapter ist ein Programmfehler. Kein Adapter im Bestand wirft den Typ (§1).
- `withoutStand` gibt die ursprüngliche Ausnahme nicht als Ursache weiter. Keine Spec-Stelle verlangt sie. Für die
  Diagnose eines Adapters außerhalb seines Vertrags wäre sie nützlich, das ist ein Hinweis an Review, kein Befund.

**Ort von `LoadRejections` (benannt, nicht geändert):** Die Richtung hält
[ADR-0001](../../adr/0001-hexagonale-kotlin-module.md): `blf-model` hängt allein an `blf-api` und dem JDK. Katalog
und Engine erreichen es nach innen, und `blf-api` wäre als öffentliches Port-Modul der schlechtere Ort. Zwei
Punkte sind Lesart, kein Verstoß:

- `SPEC-107` beschreibt `blf-model` als „domänenneutrale Typen; Ausdruck, Regel und Prozessdefinition“. Ein
  fadengebundenes Aufrufjournal ist Ablaufmechanik der Anwendungsschicht, kein Typ des Modells. Es ist zudem öffentlich
  im Artefakt von `blf-model`. Akzeptiert, weil es das einzige gemeinsame innere Modul beider Nutzer ist und ein
  eigenes Modul für ein Objekt mehr kostet als trägt. Kommt ein zweiter solcher Ablaufmechanismus dazu, braucht er
  einen eigenen Ort; das ist dann eine ADR.
- Der Vermerk gilt im Faden. `SPEC-441` Nr. 2 b) lässt Transaktionen auch in einer Coroutine zu. Wechselt ein
  Ladevertrag je den Faden, verliert eine eigene Abweisung ihren Vermerk und damit ihr Ladeaudit, und das Negative
  von
  [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete)
  bricht. Heute ruft keine Hauptquelle unter `blf/` eine `suspend`-Funktion oder Coroutine. Das Review
  eines Slice, der das einführt, prüft diesen Vermerk. Träger der Folgepflicht:
  [slice-550](../in-progress/slice-550-vorgang-der-ladeabweisungen-im-prozesspfad-oeffnen.md) c), eine Prüfung, die beim
  Eintritt der Bedingung rot wird.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): slice-376 liegt in `done/`, und
[slice-454](../done/slice-454-restarbeit-und-leerlauf-der-neuberechnung.md), der `RecalculationRunner` ändert,
liegt nicht in `in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Architect muss für mehr als zwei Stellen den Ausgang
  einer fremden Ausnahme erst festlegen. Dann teilt der Planner nach Modul (`blf-catalog`, `blf-engine`,
  `blf-security`).
- `in-progress` → `open` (blockiert): Ein anderer Slice in `in-progress/` ändert eine der Dateien aus §3; dieser Slice
  wartet auf dessen Closure.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, und die Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Fall braucht an manchen Stellen einen Vertrag im Block, der eine Ladeabweisung wirft. Gibt das Testdouble des
  Moduls diese Stelle nicht her, wächst der Prüfaufbau. **Ausgang:** *entfallen* — jede Stelle aus §1 hat ihren Fall
  im Slice (Verifikation, DoD „Stellen“); der Aufbau für Aktivierung und Objektoperation liegt in zwei eigenen
  Testklassen (`52135102a`).
- `RecalculationRunner.expireFailure` unterscheidet `RULE_SNAPSHOT_UNAVAILABLE` und `POLICY_*` nach dem Code einer
  `BlfException`, gleich aus welchem Vertrag. Ob das zur Klasse gehört, entscheidet die Matrix. **Ausgang:**
  *entfallen* — §3 „Risiko 2 aus §6, entschieden durch die Matrix“: `SPEC-004` j) knüpft den Ausgang an das Ende der
  Prüfung des letzten Versuchs, nicht an den Vertrag; die Unterscheidung nach dem Code gehört nicht zur Klasse.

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

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

**Belege.** Code-Review: [Report](../../../reviews/2026-12-18-slice-531-code.md) in `5bcf22786` (F-1 MEDIUM
merge-blockierend, F-2 LOW, F-3 und F-4 INFO). Verifikation:
[Bericht](../../../reviews/2026-12-18-slice-531-verifikation.md) in `a3a593e7c` (V-1 MEDIUM merge-blockierend,
V-2 bis V-7 nicht), Nachschau in `2ee6acc64` an `0aec53dda`: V-1 bis V-4, V-6, V-7, F-1 und F-2 behoben, V-5
bleibt INFO, neu N-1 LOW. Die Nacharbeit liegt in `807d73e72` (Fälle für Vorgang und Markierungen, KDoc der
Lesesicht) und `8f91b9b81` (Plan). Entscheidung des Architects in §3 (`f1488acf0`): Die
Ableitung zu O2, R2, R4, P2 und A2 trägt, die Spezifikation bleibt unverändert.

**DoD.** Die Haken „Matrix“, „Stellen“, „Mutation“ und „Tags“ stützen sich auf die Verifikation samt Nachschau. Die
Entscheidung des Architects kam nach dem Code (V-5); sie ändert weder Spezifikation noch Fälle. `make gates` endete auf
`0aec53dda` mit Exit 0; die Nachschau bestätigt den Gate-Nachweis per Hash in einer Wegwerfkopie dieses Commits.
`make integration-test` lief mit `PASS`, die Stempel stehen in `0aec53dda`; `make stempel-check` nennt dort keine
Integrations- oder Generator-Einheit ohne gültigen Stempel (Exit 0, Nachschau). Doku-Update: kein öffentlicher Vertrag
geändert; `LoadRejections` ist neu und öffentlich in `blf-model`, Ort und Sichtbarkeit hat der Architect angenommen
(F-4). Offen bleibt allein die Prüfung der Paarungen durch die Wellen-Closure.

**E2E.** Der Diff gegen `main` (`6a611c1e1`) ändert keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7: keine Datei unter
`referenzanwendung/`, nichts am Rahmen nach `SPEC-513` Anm. 6 Satz 3 und keines der Skripte der E2E-Targets. Geändert
sind Haupt- und Testquellen unter `blf/` sowie Dateien unter `docs/` und `stempel/` (Verifier bestätigt in der
Nachschau). Nach Nr. 6 b) fährt ein Diff ohne Auslöser keines. Nimmt der Zweig bis zum Merge nach `main` einen Auslöser
auf, gilt das nicht mehr.

**Befunde ohne Nacharbeit, mit Ausgang.**

- N-1 (Träger der Ausnahme im Prozesspfad): *weiter offen*, Träger
  [slice-550](../in-progress/slice-550-vorgang-der-ladeabweisungen-im-prozesspfad-oeffnen.md) a) und b), mit dieser
  Closure
  angelegt und in [wave-004-kern](../wave-004-kern.md) §4 und §5 eingetragen. slice-530 trägt den Gegenstand nicht:
  Sein §1 schließt die Rolle der Urhebereinträge und `FINAL_CODES`, er hat drei Liefer-Punkte und einen Start-Trigger
  am ersten Schreiber von `onlyBy`. §2 „Stellen“ und §3 „Grenzen des Wegs“ nennen jetzt slice-550.
- Bindung des Vermerks an den Faden (`SPEC-441` Nr. 2 b), Entscheidung des Architects in §3): *weiter offen*,
  Träger slice-550 c): Eine Prüfung wird rot, sobald eine Hauptquelle unter `blf/` eine `suspend`-Funktion oder
  `kotlinx.coroutines` nutzt. Gewählt, weil die Folgepflicht dieselbe Mechanik betrifft und ohne eigene Zusage ist;
  ein eigener Slice nur mit Trigger wäre schwerer und machte den Eintritt nicht beobachtbar.
- F-3 (Ursache beim Umverpacken verworfen) und das zweite akzeptierte Negativ des Architects: *hingenommen mit Grund*,
  keine Spec-Stelle verlangt die Ursache, der Code bleibt gleich.
- F-4 (Ablaufmechanik im Domänenmodul): *hingenommen mit Grund*, vom Architect in §3 angenommen; kommt ein zweiter
  solcher Mechanismus dazu, braucht er eine ADR.
- V-5 (Entscheidung nach dem Code): *hingenommen*, nicht nachholbar und ohne Folge im Ergebnis.

**Ausgang der Risiken aus §6:** beide *entfallen*, Begründung je Risiko in §6.

**Lerneintrag.**

- *Wiederkehr, gezählt, 3×:* Die Klasse „Code einer fremden Ausnahme übernommen“ kehrte an einer Ladestelle wieder,
  die slice-376 nicht führte (`modelCandidate`), gefunden in der Messung vor dem Code. Gezählt in
  `BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung`; der Eintrag erreicht damit 3× (slice-137, slice-376,
  slice-531) und geht an die Steering-Loop-Einträge der Closure von [wave-004-kern](../wave-004-kern.md).
- *Neuer Sensor, geplant:* Ein Weg, dessen Zusage an einem fadengebundenen Vermerk hängt, bekommt eine Prüfung, die
  den Wechsel des Fadens sichtbar macht, statt eine Pflicht an das Review eines künftigen Slice zu hängen. Träger
  slice-550 c); verkörpert ist damit nichts.
- *Geschärfte Lesart, gezählt:* Ein Mechanismus, der die Zusage von der Fangstelle an jeden Aufruf eines Ladevertrags
  verlegt, macht jede Markierung zur tragenden Stelle; die Matrix führte allein die Fangstellen, Review (F-1) und
  Verifikation (V-1) fanden die Markierungen. Gezählt in `BEO-ALL/tragende-stelle-ohne-fall` (verkörpert, Prosa-Form
  ausgeschöpft); kein neuer Träger.

**Beobachtungs-Register.** `evidence/slice-531.md` angelegt in:

- `BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung` (`modelCandidate`, P2), damit 3×;
- `BEO-ALL/tragende-stelle-ohne-fall` (F-1, V-1), verkörpert;
- `BEO-ALL/kommentar-beschreibt-nicht-den-code` (F-2), verkörpert;
- `BEO-ALL/dod-sagt-ungebautes-zu` (V-3), verkörpert;
- `BEO-ALL/plan-tabelle-neben-dem-code` (V-7, Tabelle), verkörpert;
- `BEO-ALL/kopf-des-plans-hinter-diff-und-dod` (V-7, Kopf), verkörpert;
- `BEO-ALL/trigger-nennt-slice-der-ihn-nicht-traegt` (N-1), verkörpert.

Es gibt keine neue Klasse. Mit diesem Slice erreicht allein
`BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung` 3×. Ohne eigenen Eintrag bleiben V-2 (Plan nannte für R2
einen Code, den der Code nicht vergibt; behoben), V-4 (Ausgang außerhalb der zugelassenen Formen; behoben), V-5, V-6
(Zweig hinter `main`; mit dem Merge behoben), F-3 und F-4, je oben mit Ausgang; keiner führt eine Klasse des Registers.

**Folge-Slice:** [slice-550](../in-progress/slice-550-vorgang-der-ladeabweisungen-im-prozesspfad-oeffnen.md),
eingetragen in
[wave-004-kern](../wave-004-kern.md) §4 und §5.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt `blf-catalog`,
`blf-engine` und `blf-security`.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-17 durchgegangen. Treffer:
`BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung` (offen, 2×), dieselbe Klasse an anderen Stellen;
`BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder` (verkörpert): Die Matrix aller Stellen steht vor dem ersten Fall.

Alle berührten Sub-Areas GF.

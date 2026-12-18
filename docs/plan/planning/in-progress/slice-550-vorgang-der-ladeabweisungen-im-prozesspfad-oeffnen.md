# Slice slice-550: Vorgang der Ladeabweisungen im Prozesspfad öffnen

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
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität).

**Berührte Spec-Stellen:** `SPEC-041` i) · `SPEC-401` Nr. 3 e) (1) und (3) · `SPEC-441` Nr. 2 a) und b), Nr. 9 ·
`SPEC-386` Nr. 5 · `SPEC-005` Nr. 3 · `SPEC-462` Nr. 7 · `SPEC-082` (`ARCH-NEG-40`).

**Verantwortlich:** pt9912 mit Claude, Zweig `slice-550`

**Autor:** Claude (Planner). **Datum:** 2026-12-18.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Im Prozesspfad vergibt allein die eigene Prüfung beim Laden Stand und Ereignis eines Ladevorgangs, wie an den
Fangstellen, die
[slice-531](../done/slice-531-stand-und-code-fremder-ausnahmen-an-den-fangstellen-ausserhalb-des-ladens.md)
geschlossen hat. Zwei Lücken bleiben dort benannt:

- a) **Markierungen ohne Vorgang.** `ProcessKernel` ruft die Befehle eines Prozesses außerhalb eines Vorgangs von
  `LoadRejections.within`. Die Markierungen in `ObjectProcessRelationCommands` (`guard.open` und die Quellen in
  `prepareRelation`) vermerken deshalb nichts; ohne sie bleiben `blf-engine`, `blf-process` und `blf-testing` grün
  (slice-531 §3, letzte Zeile der Mutationen und „Grenzen des Wegs“). `ProcessKernel` öffnet den Vorgang um die
  Befehle und Auswertungen eines Schritts, und ein Fall wird rot, wenn die Markierung an `guard.open` fehlt.
- b) **Fremde Ladeabweisung aus einem Befehl (P2).** Eine `RejectedRulePackageLoad` aus einem anderen Vertrag im
  Befehl, etwa `ObjectStore.typeOf`, verlässt den Befehl heute mit ihrem Stand, und `ProcessKernel` auditiert sie als
  Ladeabweisung (Verifikation von slice-531, V-3). Mit dem Vorgang aus a) gibt `ProcessKernel` allein einer vermerkten
  Abweisung Stand und Ereignis; eine fremde ist ohne Stand ein gescheiterter Versuch nach `retryPolicy` (`SPEC-441`
  Nr. 2 a), `SPEC-005` Nr. 3, `SPEC-462` Nr. 7).
- c) **Bindung des Vermerks an den Faden.** Der Vermerk gilt im Faden des Vorgangs. `SPEC-441` Nr. 2 b) lässt
  Transaktionen auch in einer Coroutine zu; wechselt ein Ladevertrag den Faden, verliert eine eigene Abweisung ihren
  Vermerk und damit ihr Ladeaudit, und das Negative von
  [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) bricht
  (Entscheidung des Architects in slice-531 §3, „Ort von `LoadRejections`“). Heute ruft keine Hauptquelle unter `blf/`
  eine `suspend`-Funktion oder eine Coroutine. Der Slice macht den Eintritt dieser Bedingung beobachtbar, statt ihn
  dem Review eines späteren Slice zu überlassen.

Herkunft: Closure von
[slice-531](../done/slice-531-stand-und-code-fremder-ausnahmen-an-den-fangstellen-ausserhalb-des-ladens.md),
Nachschau der Verifikation N-1 (a) und b)) und Entscheidung des Architects in §3 (c)).

**Zustandsraum:** Je Pfad im Kern (Befehl in `executeCommand`, Auswertung in `evaluate`) die Quelle der Ausnahme mit
zwei Ständen, eigener Ladevertrag im Befehl (`catalog.activeModel`, `guard.open`, Quellen in `prepareRelation`) oder
anderer Vertrag im Befehl (`ObjectStore`, `ObjectStoreReads`). Dazu je Quelle die Typen `RejectedRulePackageLoad`,
`RejectedModelLoad`, `BlfException` mit `RULE_PACKAGE_INTEGRITY_FAILED` und `IllegalArgumentException`. Für c) der
Faden des Ladevertrags mit zwei Ständen, gleich dem Faden des Vorgangs oder ein anderer.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `FINAL_CODES` und eine `BlfException(OWN_ADVANTAGE_REJECTED)` aus einem Handler (`SPEC-401` Nr. 3 e) (3)): Das trägt
  [slice-530](../open/slice-530-ausloesende-eintraege-nach-rolle-in-beiden-pfaden-waehlen.md) als Punkt c). Beide Slices
  ändern
  `ProcessKernel.kt`; der Start-Trigger in §4 hält sie nacheinander.
- Die Fangstellen außerhalb des Prozesspfads: Sie hat slice-531 mit Fall und Mutation geschlossen.
- Ein Vermerk, der eine Coroutine überdauert (etwa als Kontext-Element): Heute läuft keine; c) macht den Eintritt
  sichtbar. Ein solcher Vermerk ist eine Entscheidung des Slice, der die erste Coroutine einführt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Vorgang im Prozesspfad (a)).** `ProcessKernel` öffnet `LoadRejections.within` um Befehl und Auswertung eines
      Schritts. Fall zu
      [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) als Kette
      aus zwei Fällen (§3, Nachtrag nach dem Code-Review): In `blf-engine` verlässt eine eigene Abweisung aus
      `guard.open` in `ObjectProcessRelationCommands` den Handler als dieselbe Instanz und vermerkt; im Kern steht eine
      vermerkte Abweisung aus dem Befehl mit Stand und Ereignis `LOADED` im Audit (`SPEC-041` i)). Die Mutation
      „`guard.open` ohne `LoadRejections.model`“ ist rot, ebenso je eine Mutation der Quellen in `prepareRelation`.
- [x] **Fremde Ausnahme aus einem Befehl (b)).** Fälle je Zelle der Matrix in §3: Eine fremde Ausnahme aus einem
      Befehl trägt keinen Stand, erzeugt kein Ereignis eines Ladevorgangs und scheitert mit ihrem Code nach
      `retryPolicy` (`SPEC-441` Nr. 2 a), `SPEC-005` Nr. 3); die eigene
      Abweisung bleibt mit Stand und Ereignis die Kontrolle. Nennt die Spezifikation den Ausgang einer Zelle nicht,
      entscheidet der Architect vor dem Code.
- [x] **Faden (c)).** Eine Prüfung wird rot, sobald eine Hauptquelle unter `blf/` eine `suspend`-Funktion oder
      `kotlinx.coroutines` nutzt, solange `LoadRejections` an den Faden gebunden ist; die Probe mit einer eingefügten
      `suspend`-Funktion ist rot und steht mit Commit in §3. Die Form (Regel von a-check mit Beispiel nach
      [ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) oder Fall) entscheidet der
      Architect vor dem Code.

### Abnahme- und Closure-Pflichten

- [x] Zustands- und Satztabelle: §3 trägt vor dem ersten Fall die Matrix aus §1 mit Erwartung und Spec-Stelle und jeden
      Satz von `SPEC-041` i), `SPEC-401` Nr. 3 e) (1) und (3) und `SPEC-441` Nr. 2 a) und b) mit Fall, Probe mit
      Träger oder Ausnahme mit Grund.
- [x] Mutationen auf committetem Stand in einer Wegwerfkopie (`AGENTS.md` §6), je Zelle und Markierung, mit dem Fall,
      der rot wird, in §3.
- [x] Tags: Jeder neue oder geänderte Fall trägt seine Kennungen als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure jedes E2E-Target nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8); unabhängige Verifikation belegt die DoD.
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

Reihenfolge: erst die Entscheidungen des Architects zu b), wo die Spezifikation schweigt, und zur Form von c), dann
Matrix und Satztabelle hier, dann Code. Die Entscheidung zu c) kann Zeilen streichen oder ergänzen; das ist eine
Planänderung vor dem Code.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-process/src/main/` (`ProcessKernel`, `ProcessClaimPlanner`, neu `ProcessStepSource.kt`) | update | Vorgang um Schritt und Übernahme; Stand und Ereignis allein für eine vermerkte Abweisung (a), b)); `definitions` vermerkt; `stepSource` in eigener Datei (Planänderung beim Bau) |
| `blf/core/blf-engine/src/main/` (`ObjectProcessRelationCommands`) | unverändert | Die Markierungen werden mit dem Vorgang wirksam; geprüft, nicht geändert |
| `blf/domain/blf-model/src/main/` (`LoadRejections`) | update, allein KDoc | Faden des Vermerks und die Prüfung aus c) |
| `blf/core/blf-security/src/main/` (`SystemRolesAtDecision` nach Paket `frist`, `DefaultAuthorizationStep`), `blf/core/blf-security/src/test/` (`SecurityTest`) | move, update | Zone des Fristwächters als Paket statt Datei (c), Nachtrag nach dem Code-Review F-1): reiner Umzug, danach Paketzeile, Importe und KDoc |
| `.a-check.yml`, `tools/repo/architecture/beispiele/`, `tools/repo/architecture-fixtures.sh` | update | Regel `ARCH-NEG-40` aus c) mit Beispiel und `beispiele_soll` nach [ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 1; Zone und Kommentar der Zeile mit dem Paket `frist`; zweite und dritte Datei unter `B40` in `blf-security` (Pakete `fristnah` und `frist`) |
| `harness/sensors/architecture-check.md` | update | Zeile der Regel, Beispiel 40 und Grenze 11 der Regel aus c) mit dem Paket `frist` (`AGENTS.md` §4) |
| `blf/core/blf-process/src/test/` (`ProcessKernelLoadRejectionTest` über `ProcessKernelFixture`, `ProcessKernelTest`, `ProcessKernelGrundlageTest`), `blf/core/blf-engine/src/test/` (`ObjectProcessRelationCommandsTest`) | update | Fälle der Matrix nach dem Negative von [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete); M1 mit dem Teil ohne Vorgang (Code-Review F-4) |
| `spec/specification.md` | update durch den Architect, vor dem Code | `ARCH-NEG-40` in `SPEC-082`, der Thread von `work` in `SPEC-441` Nr. 2 a) und b) mit `PERS-CT-27` (c)); für a) und b) keine Änderung |
| `blf/testing/blf-testing/src/main/` (`UnitOfWorkContract`, `portId` `unit-of-work`) | update | Vertragsfall `PERS-CT-27` in beiden Geltungsräumen (c), Code-Review F-2) |
| `blf/testing/blf-testing/src/testFixtures/` (`Defect`, `MemoryDatabase`), `blf/testing/blf-testing/src/test/` (`ContractGateTest`, `ContractViolationTest`) | update | Verletzungen `WORK_IN_OTHER_THREAD` (Installation) und `TENANT_WORK_IN_OTHER_THREAD` (Mandant) des Doubles; `PERS-CT-27` in der Sollmenge von `unit-of-work` |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/` (`PersistenzVertragsfaelleTest`) | update | Fall `PERS-CT-27` unter `TENANT(A)` auf dem Weg mit Rechtesperre (`rightsSnapshot`, `withSharedRights`); der Vertragslauf fährt beide Geltungsräume mit `READ COMMITTED` |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`) |
| `stempel/` | update | Stempel, die `make gates` und `make integration-test` schreiben (`AGENTS.md` §3.8) |
| `docs/reviews/` (`2026-12-18-slice-550-spec.md`, `…-code.md`, `…-verifikation.md`) | add | Berichte von Spec-Review, Code-Review und Verifikation mit ihren Nachschauen |
| `docs/plan/planning/observations/BEO-ALL/` (je Klasse `evidence/slice-550.md`) | add | Belege der Closure im Beobachtungs-Register (§7) |

### Entscheidung des Architects (2026-12-18)

Geprüft: §1 bis §3 gegen `SPEC-041` d) und i), `SPEC-005` Nr. 3, `SPEC-386` Nr. 5, `SPEC-401` Nr. 3 e), `SPEC-441`
Nr. 2, `SPEC-462` Nr. 7, `SPEC-082`,
[ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) und
[ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md), dazu `ProcessKernel`, `ProcessClaimPlanner`,
`ObjectProcessRelationCommands` und `LoadRejections`. Die Bezüge
[LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) (Negative:
Ladeabweisung auditiert) und
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) (Prozessschritt) gelten.

**a) Keine Änderung der Spezifikation.** `SPEC-041` i) nennt den Prozessschritt und verlangt das Ereignis je
abgewiesenem Vorgang. Code und Folge einer vermerkten `RejectedModelLoad` aus `guard.open` stehen in `SPEC-386` Nr. 5
(nicht auswertbares Modell ist `POLICY_UNAVAILABLE`) und `SPEC-401` Nr. 3 e) (3) (kein Versuch, Wiederholung ohne
Höchstzahl, jeder Durchlauf erfasst sein Ereignis), wie P1 in slice-531. Heute verlässt sie den Handler mit
`RULE_PACKAGE_INTEGRITY_FAILED`, und `ProcessKernel` zählt sie ohne Ereignis als Versuch; a) schließt deshalb auch Code
und Folge. `ProcessKernel` gibt einer vermerkten `RejectedModelLoad` das Ereignis `LOADED` mit ihrem Stand und ihrem
Code als `reasonCode` und wertet den Schritt mit `POLICY_UNAVAILABLE`, wie `ObjectTransactions.executePrepared`. Die
Matrix führt diese Zelle mit `step_attempts` unverändert. `ObjectProcessRelationCommands` bleibt unverändert.

**b) Keine Änderung der Spezifikation; Stelle geschärft.** Eine fremde Ausnahme ist keine Abweisung nach `SPEC-401`
Nr. 3 e); e) (3) regelt allein `CommandRejected`. Ihr Ausgang: kein Ereignis (`SPEC-041` i), `SPEC-442` Satz 2),
der Fehler unverändert weitergegeben (`SPEC-441` Nr. 2 a)), der Schritt scheitert mit ihrem Code nach der Retry-Policy
(`SPEC-005` Nr. 3, `SPEC-462` Nr. 7). §1 b) und §2 nennen diese Stellen. Eine fremde `RejectedModelLoad` trägt
`RULE_PACKAGE_INTEGRITY_FAILED` und zählt ebenso als Versuch.

**Weg für a) und b):**

- Der Vorgang umschließt in `step` die Definition, `applyWithRights` und die Wertung der Ausnahme; `noted` gilt nur
  im offenen Vorgang. Am einfachsten macht `stepSource`, das im Vorgang läuft, eine nicht vermerkte Ladeabweisung zu
  `withoutStand`, und `finishStepFailure` wertet weiter nach dem Typ.
- `definitions` ist ein Ladevertrag des Kerns: Digest-Vergleich und `PackageLoad.read` laufen in
  `LoadRejections.rules`, sonst verliert die eigene Abweisung ihr Ladeaudit (§6, erstes Risiko).
- Die Übernahme gehört zum Prozesspfad: `ProcessClaimPlanner.plan` und `verifyExpiredLease` werten
  `RejectedRulePackageLoad` heute nach dem Typ. Ein Vorgang umschließt die Planung der Übernahme; nicht vermerkt geht
  in den bestehenden Zweig für `BlfException`. Die Matrix führt beide Stellen mit eigener (Definition, `RuleStands`)
  und fremder Quelle (`ObjectStoreReads` in der Auswertung). Dieselben Stellen tragen den Ausgang; die Rückführung nach
  §4 tritt nicht ein.

**c) Regel von a-check, keine ADR.** a-check drückt die Regel als Textmuster unter `constructs` aus; nach
[ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 1 bringt der Slice sie mit
Beispiel, ein Test wäre der zweite Prüfer, den Option C dort verwirft. Ein Test, der fremde Module liest, bräuchte
zudem eigene Stempel-Eingänge (dort Nr. 3 a)), sonst bleibt sein Stempel grün, wenn ein anderes Modul sich ändert. Die
Fehlerklasse `construct-leak` besteht ([ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md)); eine
neue ADR braucht es nicht.

Geschlossen über die Menge: Den Vermerk verliert jede Abgabe von Code des Kerns an einen anderen Thread im Vorgang,
nicht allein eine Coroutine. Auch ein Executor, `Thread`, `CompletableFuture`, `ForkJoinPool` und `parallelStream`
tun das, ebenso eine `UnitOfWork`, die `work` auf einem anderen Thread ausführt. Die Spezifikation trägt das ab dem
Commit dieser Entscheidung: `ARCH-NEG-40` in `SPEC-082` und in `SPEC-441` Nr. 2 a) „`execute` führt `work` im Thread
seines Aufrufers aus“ mit dem Vertragsfall `PERS-CT-27` (Nr. 9).

Nachtrag nach dem Spec-Review (`docs/reviews/2026-12-18-slice-550-spec.md`, F-1 bis F-6): Der Bestand startet in
`SystemRolesAtDecision` (`blf-security`) mit `Thread.ofVirtual` einen Thread für die Frist nach `SPEC-382` Nr. 3. Diese
Stelle liegt in einer Zone ohne Befund mit Grund in `ARCH-NEG-40` a), dem Paket `frist` von `blf-security`, in das die
Klasse zieht (Nachtrag nach dem Code-Review, F-1): `SystemRoleProvider` erhält keine `Transaction` und erreicht keine
Prüfung beim Laden. Das Muster erfasst `Thread.ofVirtual`, `Thread.ofPlatform` und
`Thread.startVirtualThread`. `UnitOfWork` bekommt statt des akzeptierten Negativs einen Vertragsfall.

Form für den Implementer:

- `.a-check.yml`, eine Zeile unter `constructs`: `match: regex`, `strings: ignore`, Muster sinngemäß
  `\bsuspend\b|\bkotlinx?\.coroutines\b|\bThread\s*\(|\bThread\.(ofVirtual|ofPlatform|startVirtualThread)\b|`
  `\bthread\s*[({]|\bExecutors?\b|\bExecutorService\b|\bCompletableFuture\b|\bForkJoinPool\b|\bparallelStream\b`.
  Die Zone (erlaubt) sind `/adapter/driving/`, `blf/testing/`, das Paket `frist` von `blf-security` (Pfad bis
  `…/blf/security/frist/`, keine Datei; Nachtrag nach dem Code-Review) und die Verzeichnisse unter `iam/`. Keine
  Zone darf einen Pfad unter `blf/` außer diesen treffen; `openiam/` steht in jedem Paketpfad, im Zweifel die
  IAM-Verzeichnisse einzeln nennen wie die Sperrliste der Typmodule. a-check prüft Zeilen außerhalb von Kommentaren;
  mit `strings: ignore` bleiben Zeichenketten ohne Befund.
- Der Bestand bleibt grün: Worker in `adapter.driving`, Executors im Testkit, `Thread.ofVirtual` allein in
  `SystemRolesAtDecision`, `Thread` im KDoc von `Persistence.kt` als Kommentar. Den Beleg gibt der erste Lauf von
  `make architecture-check`.
- Beispiel `B40` in `blf-engine`: Zeile 3 deklariert eine `suspend`-Funktion (`construct-leak`); ein Bezeichner, der
  mit `suspend` beginnt, `"tenant.suspend-own"` und `Thread.ofVirtual` in einem Kommentar bleiben ohne Befund. Dazu
  `erwartet.txt` und `beispiele_soll`.
- Vertragsfall `PERS-CT-27` im Testkit der Persistenz-Ports (`portId` `unit-of-work`): `execute` aus einem eigenen
  Thread des Falls, `work` hält seinen Thread fest, Orakel: der rufende Thread. Er läuft gegen das Double in
  `make test` und gegen den Persistenzadapter in seiner Integrationseinheit; die Closure fährt sie nach §2.
- Proben: Zeile aus `.a-check.yml` genommen ergibt `make architecture-fixtures` rot; eine eingefügte `suspend`-Funktion
  in einer Hauptquelle unter `blf/core/` ergibt `make architecture-check` rot (DoD c)), je mit Commit hier.
- Grenze in `harness/sensors/architecture-check.md` nach `ARCH-NEG-40` b): Eine Abgabe an einen Thread über ein
  Konstrukt außerhalb des Musters sieht die Regel nicht, ebenso nicht, ob Code in den Zonen ohne Befund auf einem
  anderen Thread eine Prüfung beim Laden in einem Vorgang erreicht; das Review hält beides. Das KDoc von
  `LoadRejections` nennt `ARCH-NEG-40`.
- Die Proben ändern `.a-check.yml` und Beispiele; ob das ein Auslöser nach `SPEC-542` Anm. 10 Nr. 7 ist, prüft die
  Closure (§6, zweites Risiko).

Nachtrag nach dem Code-Review (`docs/reviews/2026-12-18-slice-550-code.md`, F-1 bis F-3; Verifikation F-2, F-3):

- **F-1, Zone des Fristwächters.** Eine Zone, die eine einzelne Datei nennt, ist nach
  [ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md) Nr. 3 f) eine Ausnahme, und für
  `architecture-check` gibt es keine. Die ADR bleibt, wie sie ist. `SystemRolesAtDecision` zieht in das neue Paket
  `io.github.pt9912.openiam.blf.security.frist`, dessen Rolle `ARCH-NEG-40` a) nennt: ein Driven Port ohne
  `Transaction` auf eigenem Thread mit Frist. Die Zone nennt das Paket, wie `adapter.driving` ein Paket mit Rolle ist.
  Ein Owner und ein Ablaufdatum nach
  [LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)
  braucht es nicht, weil keine Ausnahme vorliegt. Umzug und Inhalt sind zwei Commits (`AGENTS.md` §3.3). Beispiel
  `B41` (oder eine zweite Datei unter `B40`, als Variante desselben Falls nach
  [ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 1): `Thread.ofVirtual` in
  `blf-security` außerhalb von `frist` ergibt `construct-leak`, dieselbe Zeile in `frist` bleibt ohne Befund. Ob
  Code im Paket eine `Transaction` erhält, hält das Review (`ARCH-NEG-40` b)).
- **F-2, Geltungsräume von `PERS-CT-27`.** Der Fall fährt `execute` je einmal mit `TENANT(A)` und mit `INSTALLATION`
  und erwartet beide Male den rufenden Thread. Je Geltungsraum verlegt eine Verletzung des Doubles `work`. Gegen
  PostgreSQL fährt der Vertragslauf beide Geltungsräume mit `READ COMMITTED`; den `TENANT`-Weg mit
  `IsolationMode.RIGHTS` (`rightsSnapshot`) fährt ein eigener Fall `PERS-CT-27` in `PersistenzVertragsfaelleTest`
  derselben Integrationseinheit, weil dieser Weg `INSTALLATION` abweist.
- **F-3 (Verifikation F-2), Fall bis ins Audit.** Die DoD-Zeile a) nennt jetzt die gebaute Kette aus zwei Fällen. Den
  ganzen Weg mit Persistenz zeigte allein ein Durchstich gegen PostgreSQL mit beschädigtem Modellstand. Das wiegt den
  Aufwand nicht auf, weil die Naht zwischen beiden Gliedern die Bindung in `Basiskomposition.processes` ist: Die
  Komposition reicht die Handler der Komponente unverändert an den Kern. Akzeptiertes Negativ: Eine Hülle dort, die
  Ausnahmen abbildet, trennte Instanz und Vermerk, ohne dass ein Fall rot wird. Eine solche Hülle widerspräche
  `SPEC-401` Nr. 3 e) („reicht sie unverändert“), das Review hält das.
- **Verifikation F-3.** Der Kopf nennt
  [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)
  und `SPEC-441` Nr. 9.

**Akzeptierte Negative** (bewusst ohne Folge-Slice):

- Ein Handler außerhalb von `blf/` (etwa aus `open-iam-access`) läuft im Vorgang des Kerns. Gibt er einen Vertrag des
  Kerns an einen anderen Thread, sieht die Regel das nicht. Keine Hauptquelle unter `iam/` nutzt Coroutinen oder
  Executoren. Ein Verbot dort sperrte Clients auf Coroutinen, die `tech` den Adaptern erlaubt (`io.ktor`), für einen
  Fall ohne Bestand.
- Eine Activity ([slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md)) auf eigenem Thread
  ruft `ProcessCommands.execute` außerhalb des Vorgangs des Kerns. `SPEC-401` Nr. 3 e) verlangt dort `CommandRejected`
  und `SPEC-041` i) das Ereignis; der Slice der Activities erfüllt das an `ProcessCommands.execute`, die Spezifikation
  sagt es schon.
- Aus slice-531 übernommen: Eine fremde `BlfException` mit `POLICY_*` aus einem Befehl zählt nicht als Versuch
  (`POLICY_RETRY_CODES`). Ein solcher Adapter ist ein Programmfehler; die Matrix führt ihn nicht.

### Plan des Implementers (2026-12-18)

**Gemessen gegen den Bestand** (`grep`, vor dem Code): `ProcessKernel.step` ruft `definition`, `applyWithRights` und
`finishStepFailure` ohne Vorgang; `stepSource` umschließt Auswertung und Handler, nicht `commandModes.mode`.
`ProcessClaimPlanner.plan` und `verifyExpiredLease` werten `RejectedRulePackageLoad` nach dem Typ. `definitions` ruft
`catalog.standContent`, vergleicht den Digest und liest mit `PackageLoad.read`, ohne Vermerk. In der Komposition ist
`commandModes` `ObjectProcessRelationCommands.mode`; es ruft `prepareRelation` in der Transaktion des Schritts vor dem
Handler, eine Abweisung der Quellen dort erreicht den Kern also zuerst aus `mode`.

**Planänderungen gegenüber der Entscheidung, mit Grund:**

- `definitions` vermerkt als Ganzes, einschließlich `catalog.standContent`, wie `RuleStands.load`. Grund: Der Katalog
  weist einen Stand ohne Eingangsbeleg mit einer `RejectedRulePackageLoad` außerhalb von `checkedLoad` ab
  (`RulePackageCatalog.standContent`), und `RuleStands` zählt dieselbe Ausnahme als eigene. Mit dem engeren Schnitt
  verlöre diese Abweisung im Prozesspfad ihr Ladeaudit.
- `commandModes.mode` läuft in `stepSource`. Grund: Sonst erreicht eine vermerkte Abweisung der Quellen in
  `prepareRelation` den Kern ohne Quelle und zählt als Versuch ohne Ereignis; die Mutationen dieser Quellen aus §2
  blieben grün.
- Folge von `definitions` außerhalb des Schritts: Der Start einer Instanz in der Transaktion einer Mutation (Vorgang
  von `ObjectTransactions`) vermerkt eine Abweisung des Prozessstands jetzt; `ObjectTransactions` gibt ihr Stand und
  Ereignis (`SPEC-041` i), „eine Mutation“). Zelle M1 unten.

**Matrix der Stände** (Zelle: Pfad, Quelle und Typ → Erwartung, Spec-Stelle). Fremde Typen je Zelle:
`RejectedRulePackageLoad`, `RejectedModelLoad`, `BlfException` mit `RULE_PACKAGE_INTEGRITY_FAILED`,
`IllegalArgumentException`. „Eigen“ ist ein Aufruf eines Ladevertrags im Vorgang.

- S1 Schritt, Definition, eigen: `definitions` weist den Stand ab → `LOADED` mit Stand und Code, Versuch nach
  `MAX_ATTEMPTS`, `RETRY`; `SPEC-041` i) „einen Prozessschritt“.
- S2 Schritt, Auswertung, eigen (`RuleStands`, im Fall ein vermerkender Double) → `LOADED` mit Stand und Code, Versuch
  gezählt; `SPEC-041` i).
- S3 Schritt, Auswertung, fremd (`ObjectStoreReads`, im Fall ein Double ohne Vermerk), die vier Typen → kein Ereignis,
  Versuch gezählt, `RETRY`; `SPEC-041` i), `SPEC-441` Nr. 2 a), `SPEC-005` Nr. 3, `SPEC-462` Nr. 7.
- S4 Schritt, Befehl, eigen, `RejectedModelLoad` aus `guard.open` → `LOADED` mit Stand und ihrem Code als
  `reasonCode`; Wertung `POLICY_UNAVAILABLE`: kein Versuch (`step_attempts` unverändert), `RETRY`; `SPEC-041` i),
  `SPEC-386` Nr. 5, `SPEC-401` Nr. 3 e) (3).
- S5 Schritt, Befehl, eigen, `RejectedModelLoad` aus den Quellen in `prepareRelation` (`models.active`,
  `targets.current`), erreicht über `mode` → wie S4.
- S6 Schritt, Befehl, eigen, `RejectedRulePackageLoad` (`RuleStands` in `prepareRelation`) → `LOADED`, Versuch
  gezählt; `SPEC-041` i).
- S7 Schritt, Befehl, fremd (`ObjectStore.typeOf`), die vier Typen → kein Ereignis, Versuch gezählt, `RETRY`, auch
  aus `mode`; `SPEC-041` i), `SPEC-442` Satz 2, `SPEC-441` Nr. 2 a), `SPEC-005` Nr. 3, `SPEC-462` Nr. 7.
- C1 Übernahme, Definition, eigen → `LOADED`, die Übernahme scheitert mit `PERSISTENCE_UNAVAILABLE`, Instanz
  unverändert; `SPEC-041` i).
- C2 Übernahme, Definition, fremd: **Ausnahme mit Grund.** `definitions` ist als Ganzes Ladevertrag; kein anderer
  Vertrag liegt im Block.
- C3 Übernahme, Leseprobe am Ende des Budgets, eigen (`RuleStands`) → `LOADED`, `FAILED`; `SPEC-041` i).
- C4 Übernahme, Leseprobe, fremd (`ObjectStoreReads`), die drei `BlfException`-Typen → kein Ereignis, Übernahme
  scheitert mit `PERSISTENCE_UNAVAILABLE`, Instanz unverändert; `IllegalArgumentException` erreicht den Aufrufer
  unverändert; `SPEC-441` Nr. 2 a).
- M1 Start in der Transaktion einer Mutation, Definition, eigen → im Vorgang vermerkt (Ausgang an `ObjectTransactions`
  nach slice-531 O1), ohne Vorgang nicht vermerkt; `SPEC-041` i).

**Satztabelle der zitierten Stellen:**

| Stelle, Satz | Ausgang |
|---|---|
| `SPEC-041` i), Ereignis je abgewiesenem Vorgang, auch Prozessschritt | S1, S2, S4, S5, S6, C1, C3, M1 |
| `SPEC-041` i), Weg nach `SPEC-442` | S1 bis S6: das Ereignis entsteht in der Transaktion der Folge (`fail`); Bestand |
| `SPEC-401` Nr. 3 e) (1), Weg der Abweisung | Ausnahme: allein `CommandRejected`, unverändert; Fälle im Bestand |
| `SPEC-401` Nr. 3 e) (3), `POLICY_UNAVAILABLE` ohne Versuch, jeder Durchlauf erfasst sein Ereignis | S4, S5 |
| `SPEC-401` Nr. 3 e) (3), übrige Sätze (Vorteil, Guard-Vorbedingung, Erschöpfung) | Ausnahme: [slice-530](../open/slice-530-ausloesende-eintraege-nach-rolle-in-beiden-pfaden-waehlen.md) c), §1 |
| `SPEC-441` Nr. 2 a), Fehler unverändert weitergegeben | S3, S7, C4 |
| `SPEC-441` Nr. 2 a), `work` im Thread des Aufrufers | `PERS-CT-27` unter `TENANT(A)` und `INSTALLATION` (Double und `blf-persistence-postgresql`, dort auch `rightsSnapshot`), M15, M16 |
| `SPEC-441` Nr. 2 b), Transaktion allein im Thread des Aufrufers von `execute` | `PERS-CT-27`; Abgabe aus `blf/` heraus: `ARCH-NEG-40` (B40, Proben unten) |
| `SPEC-386` Nr. 5, nicht auswertbares Modell | S4, S5 |
| `SPEC-005` Nr. 3, `SPEC-462` Nr. 7, Versuch nach `retryPolicy` | S3, S7 |

**Benannt statt gebaut:** Die Zelle C2 (oben). Eine `RejectedModelLoad` in der Leseprobe der Übernahme ist kein
eigener Fall: `StepEvaluation` lädt kein Modell; eine solche geht wie C4.

**Fälle und Träger:**

- `blf-process`, `ProcessKernelLoadRejectionTest`: S1, S2, S3, S4 (Double vermerkt), S5 (Double von `mode` vermerkt),
  S6, S7 (je aus Handler und `mode`), C1, M1.
- `blf-process`, `ProcessKernelGrundlageTest`: C3 (der Double der Auswertung vermerkt jetzt) und C4.
- `blf-engine`, `ObjectProcessRelationCommandsTest`: Die `RejectedModelLoad` aus `guard.open` im Befehl und aus
  `models.active` und `targets.current` in `mode` verlässt die Komponente als dieselbe Instanz und ist im Vorgang
  vermerkt; die aus `typeOf` ist es nicht. Mit S4 und S5 im Kern trägt die Kette den Fall aus §2 a).
- Regel `ARCH-NEG-40`: Beispiel B40 in `make architecture-fixtures`, Proben unten.
- `PERS-CT-27` in `UnitOfWorkContract` (`portId` `unit-of-work`) unter `TENANT(A)` und `INSTALLATION`, gegen das
  Double in `make test` und gegen `blf-persistence-postgresql` (`READ COMMITTED`) in dessen Integrationseinheit; dort
  zusätzlich der Fall `PERS-CT-27` unter `TENANT(A)` mit `rightsSnapshot`. Die eingespielten Verletzungen
  `WORK_IN_OTHER_THREAD` (Installation) und `TENANT_WORK_IN_OTHER_THREAD` (Mandant) des Doubles färben in
  `ContractViolationTest` je allein `PERS-CT-27` rot.
- Regel `ARCH-NEG-40`, Zone `frist`: zweite und dritte Datei unter B40 nach dem Vorbild von B18,
  `Thread.ofVirtual` in `blf-security` im Paket `fristnah` (`construct-leak`) und im Paket `frist` (ohne Befund).

Kein Fall entfällt oder zieht um.

**Planänderung beim Bau (2026-12-18), mit Grund:**

- Statt eines neuen Falls in `blf-testing` über `ObjectComponent.processRelations` und `ProcessKernel` trägt ein Fall
  in `ObjectProcessRelationCommandsTest` die Komponente, S4 und S5 in `ProcessKernelLoadRejectionTest` den Kern. Grund:
  `blf-testing` führt keine Welt, die beide zusammensetzt; der Kern sieht von der Komponente allein die Instanz der
  Ausnahme und ihren Vermerk, und beide Glieder halten genau diese. Die Mutationen der drei Markierungen sind rot
  (M12 bis M14). Den Weg über eine echte Komposition bis ins Audit zeigt kein Fall in einem Lauf.
- Nach dem Code-Review F-2: `WORK_IN_OTHER_THREAD` verlegt `work` mit `TransactionScope.Installation`,
  `TENANT_WORK_IN_OTHER_THREAD` jedes `work` mit `TransactionScope.Tenant`. Das verlegte `work` läuft in einem Faden
  der Uhr des Doubles (`ContractClock.start`), und der Aufrufer wartet auf der Uhr; so wartet eine Sperre im verlegten
  `work` wie im Faden des Aufrufers, und `ISO-07` bleibt grün. Mit einem Faden außerhalb der Uhr färbte die Verletzung
  unter `Tenant` auch `ISO-07`, je nach Lauf als `FAIL` oder `ERROR`.
- Die neuen Fälle des Kerns stehen in `ProcessKernelLoadRejectionTest`; den Aufbau teilt sie mit `ProcessKernelTest`
  über `ProcessKernelFixture`, und `stepSource` steht in `ProcessStepSource.kt`. Grund: `make solid-check` wies
  `ProcessKernel` und `ProcessKernelTest` mit `MAX_LINES_PER_CLASS` ab. Kein Fall des Hauptzweigs zieht um; die
  Mutationen unten liefen vor dieser Teilung, als die Fälle noch in `ProcessKernelTest` standen.

**Umsetzung** (Commits `708348ab9`, `6791aedfd`, `f93f8bff0`): Punkte 1 bis 8 der Entscheidung mit dem Nachtrag.
Die Zone der Regel nennt neben den Einträgen der Entscheidung `referenzanwendung/` — dort starten Durchstich und
Messung Threads, und der Pfad liegt nicht unter `blf/`. Der erste Lauf von `make architecture-check` auf `708348ab9`
hat 0 Befunde.

**Proben** (Wegwerfklon von `6791aedfd`, Aufruf der Skripte mit `A_CHECK_REF` aus `a-check.mk`):

- Zeile der Regel aus `.a-check.yml` genommen: `tools/repo/architecture-fixtures.sh` Exit 1, es fehlt
  `B40Coroutine.kt:3: construct-leak`.
- `suspend`-Funktion in `blf/core/blf-process/src/main/`: `tools/repo/architecture-check.sh` Exit 1 mit einem
  `construct-leak` an dieser Zeile; ebenso je einzeln `Thread.ofPlatform`, `Thread.startVirtualThread`,
  `parallelStream`, `CompletableFuture` und `thread {`.

**Proben zur Zone `frist`** (Wegwerfkopie von `57635da56`, dieselben Skripte):

- unverändert: `tools/repo/architecture-check.sh` Exit 0, 0 Befunde; `tools/repo/architecture-fixtures.sh` Exit 0,
  „40 Beispiele, 59 Befunde wie erwartet“.
- `Thread.ofVirtual` in einer neuen Datei im Paket `blf.security`, außerhalb von `frist`: `architecture-check.sh`
  Exit 1, ein `construct-leak` an dieser Zeile; dieselbe Datei im Paket `frist`: Exit 0.
- Zone ohne Schrägstrich am Ende (`…/security/frist`): `architecture-fixtures.sh` Exit 1, es fehlt
  `fristnah/B40Nachbar.kt:3: construct-leak`.
- Zone `frist` aus der Zeile genommen: `architecture-check.sh` Exit 1 an `frist/SystemRolesAtDecision.kt:36`;
  `architecture-fixtures.sh` Exit 1 mit dem zusätzlichen Befund `frist/B40Frist.kt:3: construct-leak`.

**Mutationen** (Wegwerfklon von `6791aedfd`, gedeckelt 6G, enger Gradle-Lauf je Mutation):

| Nr. | Mutation | Ergebnis, roter Fall |
|---|---|---|
| M1 | `step` ohne `LoadRejections.within` | rot: S4, S5, S2/S6, S1 |
| M2 | `stepSource`, `RejectedRulePackageLoad` ohne `noted` | rot: S3/S7 |
| M3 | `stepSource`, `RejectedModelLoad` ohne `noted` | rot: S3/S7 |
| M4 | `definitions` ohne `LoadRejections.rules` | rot: C1, M1, S1 |
| M5 | `commandModes.mode` außerhalb von `stepSource` | rot: S5 |
| M6 | vermerkte `RejectedModelLoad` nicht `POLICY_UNAVAILABLE` | rot: S4, S5 |
| M7 | vermerkte `RejectedModelLoad` ohne `LOADED` | rot: S4, S5 |
| M8 | `plan` ohne Vorgang | rot: C1, C3 (zwei Fälle in `ProcessKernelGrundlageTest`) |
| M9 | `plan` ohne `noted` | grün: Zelle C2, Ausnahme mit Grund |
| M10 | Leseprobe ohne `noted` | rot: C4 |
| M11 | Leseprobe wertet die vermerkte wie eine fremde | rot: C3 |
| M12 | `guard.open` ohne `LoadRejections.model` | rot: Fall in `ObjectProcessRelationCommandsTest` |
| M13 | `models.active` in `prepare` ohne Vermerk | rot: derselbe Fall |
| M14 | `targets.current` in `prepare` ohne Vermerk | rot: derselbe Fall |
| M15 | `work` in einem anderen Faden (`WORK_IN_OTHER_THREAD`) | rot: `PERS-CT-27`, dauerhaft in `ContractViolationTest` |

**Mutationen der Nacharbeit** (Wegwerfkopie von `57635da56`, gedeckelt 6G bzw. 8G, enger Gradle-Lauf je Mutation):

| Nr. | Mutation | Ergebnis, roter Fall |
|---|---|---|
| M16 | `work` des Mandanten in einem anderen Faden (`TENANT_WORK_IN_OTHER_THREAD`) | rot: `PERS-CT-27` allein, dauerhaft in `ContractViolationTest` (679 Fälle grün mit beiden Verletzungen) |
| M17 | `PERS-CT-27` allein unter `INSTALLATION` | rot: `ContractViolationTest` „unit-of-work `TENANT_WORK_IN_OTHER_THREAD`“, erwartet `PERS-CT-27=FAIL`, gemeldet nichts |
| M18 | `PERS-CT-27` allein unter `TENANT(A)` | rot: `ContractViolationTest` „unit-of-work `WORK_IN_OTHER_THREAD`“, ebenso |
| M19 | `LoadRejections` vermerkt auch ohne offenen Vorgang | rot: M1 „… ist im Vorgang vermerkt und ohne Vorgang nicht“, allein dieser Fall von sieben |
| M20 | `PostgresUnitOfWork` mit Rechtesperre führt `runTransaction` über `CompletableFuture.supplyAsync` aus | rot: allein „UnitOfWork mit Rechtesperre führt work unter dem Mandanten im Thread des Aufrufers aus“ (15 Fälle in `PersistenzVertragsfaelleTest`, 1 rot), Integrationseinheit gegen PostgreSQL |

**Auslöser nach `SPEC-542` Anm. 10 Nr. 7:** Keiner. Der Diff berührt weder `referenzanwendung/` noch den Rahmen nach
`SPEC-513` Anm. 6 noch ein Skript eines E2E-Targets; `.a-check.yml`, die Beispiele unter
`tools/repo/architecture/` und `tools/repo/architecture-fixtures.sh` stehen nicht in der Liste.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): slice-531 liegt in `done/`, und
[slice-530](../open/slice-530-ausloesende-eintraege-nach-rolle-in-beiden-pfaden-waehlen.md) liegt nicht in
`in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Architect muss für mehr als zwei Zellen aus b) den
  Ausgang erst festlegen. Dann trägt ein eigener Slice c), und dieser behält a) und b).
- `in-progress` → `open` (blockiert): slice-530 geht nach `in-progress/`; dieser Slice wartet auf dessen Closure.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz verankert Review
und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Vorgang um den ganzen Schritt schließt die Auswertung und die Befehle ein; eine Ladeabweisung aus
  `stepSource { definition(...) }` (Laden des Prozessstands) muss vermerkt bleiben, sonst verliert sie ihr Ladeaudit.
  Die Matrix in §3 führt diese Quelle als Kontrolle.
  **Ausgang: entfallen.** `definitions` vermerkt als Ganzes in `LoadRejections.rules` (Planänderung in §3); S1, C1 und
  M1 tragen die Quelle, M4 (`definitions` ohne `LoadRejections.rules`) färbt sie rot.
- Wählt der Architect für c) eine Regel von a-check, ändert der Diff `.a-check.yml` und Beispiele unter `tools/repo/`;
  das kann ein Auslöser nach `SPEC-542` Anm. 10 Nr. 7 sein, und die Closure fährt dann die E2E-Targets.
  **Ausgang: entfallen.** Nr. 7 nennt weder `.a-check.yml` noch die Beispiele unter `tools/repo/architecture/` noch
  `tools/repo/architecture-fixtures.sh`; der Diff gegen `main` berührt keinen Auslöser (§3, §7).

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

**DoD a), Kette statt eines Falls bis ins Audit** (Code-Review F-3, Verifikation F-2; Entscheidung des Architects in
§3, Nachtrag nach dem Code-Review): Zwei Fälle tragen den Weg, in `blf-engine` die Komponente (dieselbe Instanz,
vermerkt) und im Kern S4 und S5 (vermerkte Abweisung mit Stand und `LOADED`). Die Naht dazwischen ist die Bindung in
`Basiskomposition.processes`, die die Handler der Komponente unverändert an den Kern reicht. Akzeptiertes Negativ: Eine
Hülle dort, die Ausnahmen abbildet, trennte Instanz und Vermerk, ohne dass ein Fall rot wird; sie widerspräche
`SPEC-401` Nr. 3 e) („reicht sie unverändert“), das Review hält das. Den ganzen Weg mit Persistenz zeigte allein ein
Durchstich gegen PostgreSQL mit beschädigtem Modellstand; das wiegt den Aufwand nicht auf.

**Ergebnis.** Im Prozesspfad vergibt allein die eigene Prüfung beim Laden Stand und Ereignis: `ProcessKernel` öffnet
den Vorgang um Schritt und Übernahme, `definitions` vermerkt, und eine fremde Ausnahme aus einem Befehl scheitert ohne
Stand nach `retryPolicy` (a), b), Matrix S1 bis S7, C1 bis C4, M1). Die Abgabe an einen anderen Thread unter `blf/`
macht `ARCH-NEG-40` rot, mit Zone `frist` für den Fristwächter und Beispiel `B40` in drei Dateien; `PERS-CT-27` hält
den Thread von `work` in beiden Geltungsräumen gegen das Double und gegen PostgreSQL, dort auch mit Rechtesperre (c)).

**Belege.** Spec-Review: [Report](../../../reviews/2026-12-18-slice-550-spec.md) in `a3ab30056`, Nachschauen in
`bf056d880` und `8c65bbedb` (konform; N2-3 und N2-4 an die Closure). Code-Review:
[Report](../../../reviews/2026-12-18-slice-550-code.md) in `29e3c484b` (F-1 HIGH merge-blockierend, F-2 bis F-4
MEDIUM), Nachschau in `6bbd02425` an `f9a66b2a1`: F-1 bis F-4 geschlossen, nicht mehr merge-blockierend, N-1 an die
Closure. Verifikation: [Bericht](../../../reviews/2026-12-18-slice-550-verifikation.md) in `06b696c2e`,
Nachverifikation in `3fd9aae02`: DoD bestätigt, F-1 bis F-4 erledigt, F-5 INFO. Entscheidungen des Architects in §3
(`4087837d2`, Nachtrag nach dem Code-Review in `e2b7cde78`); die Zone als Paket statt Datei lässt
[ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md) unverändert (Spec-Nachschau N2-5).

**DoD.** Die Liefer-Punkte und die Haken zu Matrix, Mutationen und Tags stützen sich auf die Verifikation samt
Nachverifikation. Nach dem Merge von `main` (slice-551 Teil A, Merge `ef8343e2c`, Konflikt allein in der Historie der
Spezifikation, beide Blöcke behalten) liefen `make test` (Exit 0), `make stempel-check` (Exit 0, keine Integrations-
oder Generator-Einheit ohne gültigen Stempel) und `make spec-abdeckung` (Exit 0, 0 Befunde); die Matrix bleibt
bytegleich mit der in `f9a66b2a1`. Doku-Update: `ARCH-NEG-40` und `PERS-CT-27` stehen in der Spezifikation, Zeile,
Beispiel 40 und Grenze 11 in `harness/sensors/architecture-check.md`. `make gates` endete auf `53cb1119b` mit Exit 0
ohne geänderten Stempel; der Lauf auf dem Commit mit diesem Satz steht im Gate-Nachweis. Offen bleibt die Prüfung der
Paarungen durch die Wellen-Closure.

**E2E.** Der Diff gegen `main` ändert keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7: keine Datei unter
`referenzanwendung/`, nichts am Rahmen nach `SPEC-513` Anm. 6 Satz 3, keines der Skripte der E2E-Targets (Verifier
bestätigt). Nach Nr. 6 b) fährt die Closure keines. Nimmt der Zweig bis zum Merge nach `main` einen Auslöser auf, gilt
das nicht mehr.

**Befunde ohne Nacharbeit, mit Ausgang.**

- Code-Review N-1 (Nachtrag nach dem Spec-Review nannte `SystemRolesAtDecision` als Zone): mit dieser Closure in §3
  berichtigt; Zone ist das Paket `frist`.
- Spec-Nachschau N2-4 (Datei-Tabelle gegen Diff): mit dieser Closure geschlossen. Die Tabelle in §3 ist gegen den
  ganzen Diff `main..slice-550` gehalten; nachgetragen sind die Berichte unter `docs/reviews/` und die Belege des
  Registers, jede andere geänderte Datei steht in einer Zeile.
- Spec-Nachschau N2-3 (Wortlaut „Paket mit einer Rolle“ in `ARCH-NEG-40` a), „Rolle“ in `SPEC-279` Nr. 2 die
  hexagonale): *gestrichen mit Begründung.* LOW ohne Wirkung auf Verhalten oder Prüfung: Der Satz nennt den Zweck jeder
  Zone selbst (Driven Port ohne `Transaction` auf eigenem Thread mit Frist), die Regeln nach `SPEC-279` Nr. 3 gelten
  für `frist` unverändert, und keine Regel und kein Fall hängt an dem Wort. Gezählt in
  `BEO-ALL/begriff-an-zwei-stellen-mit-verschiedener-reichweite`; hängt eine Regel künftig an „Rolle“ einer Zone, ist
  das dort der Anlass.
- Code-Review F-6 (Zonen als Teilstring träfen ein künftiges Paket gleichen Namens unter `blf/`): *gestrichen mit
  Begründung.* Im Bestand trifft keiner der Einträge einen anderen Pfad unter `blf/`; ein Paket in einer Zone fällt
  unter Grenze b) von `ARCH-NEG-40`, die das Review hält. Gezählt in `BEO-ALL/waechter-zusage-gilt-am-rand-nicht`.
- Code-Review F-5 (Zone `referenzanwendung/` ohne Wirkung) und Verifikation F-5 (Felder `actor`, `author`, `approver`
  ohne eigene Zeile der Satztabelle, im unveränderten `RejectedStand.loadRejection`): INFO, ohne Handlungsbedarf.
- Verifikation F-6 und N-1 (Zweig hinter `main`): mit dem Merge `ef8343e2c` und den Läufen danach erledigt.

**Ausgang der Risiken aus §6:** beide *entfallen*, Begründung je Risiko in §6.

**Lerneintrag.**

- *Wiederkehr, gezählt:* Die Korrektur des Spec-Befunds F-1 (Bestand trifft die Verbotsregel) führte eine Zone ein, die
  eine einzelne Datei nennt, also eine Ausnahme nach
  [ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md) Nr. 3 f); die Nachschau der Spezifikation
  prüfte die ADR ohne die Form der Zone, erst das Code-Review fand es (F-1 HIGH). Gezählt in
  `BEO-ALL/korrektur-erzeugt-neue-luecke` (verkörpert). Die geschärfte Lesart steht mit Spec-Nachschau N2-5 in
  `ARCH-NEG-40` a): Eine Zone ohne Befund ist Teil der Regel, wenn sie ein Paket mit Zweck nennt, der für jeden
  künftigen Code darin gilt; eine Datei oder Klasse ist eine Ausnahme.
- *Wiederkehr, gezählt, 2×:* Die Bestandsmessung vor einer neuen Verbotsregel lief gegen das Muster, nicht gegen die
  Menge, die die Spezifikation verbietet (Spec-Review F-1). Gezählt in
  `BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung`; die Regel in `.claude/commands/plan-welle.md` Schritt 6
  griff zum zweiten Mal nicht.
- *Wächter-Rand, gezählt:* Ein Vertragsfall prüfte einen Geltungsbereich, die Zusage gilt für alle (Code-Review F-2,
  Spec-Nachschau N2-1 zum Weg mit Rechtesperre, Spec-Review F-6 zur Randform Kommentar). Gezählt in
  `BEO-ALL/waechter-zusage-gilt-am-rand-nicht` (verkörpert); kein neuer Träger.
- *Plan gegen Bau, gezählt:* Eine DoD-Zeile blieb nach der Planänderung beim Bau stehen (Code-Review F-3,
  Verifikation F-2), ein Nachbarsatz nach der Schärfung (Spec-Review F-4, Code-Review N-1). Gezählt in
  `BEO-ALL/plan-abschnitte-nennen-eine-verlassene-ausgangsmenge` (verkörpert).

**Beobachtungs-Register.** `evidence/slice-550.md` angelegt in:

- `BEO-ALL/korrektur-erzeugt-neue-luecke` (Code-Review F-1), verkörpert;
- `BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung` (Spec-Review F-1), offen, damit 2×;
- `BEO-ALL/waechter-zusage-gilt-am-rand-nicht` (Code-Review F-2, F-6; Spec-Review F-6, N2-1), verkörpert;
- `BEO-ALL/plan-abschnitte-nennen-eine-verlassene-ausgangsmenge` (Code-Review F-3, N-1; Verifikation F-2;
  Spec-Review F-4), verkörpert;
- `BEO-ALL/kommentar-beschreibt-nicht-den-code` (Code-Review F-4), verkörpert;
- `BEO-ALL/zusage-ohne-prueffall` (Spec-Review F-2, F-3), verkörpert;
- `BEO-ALL/begriff-an-zwei-stellen-mit-verschiedener-reichweite` (Spec-Review F-5, N2-3), offen, damit 2×;
- `BEO-ALL/plan-tabelle-neben-dem-code` (Verifikation F-4, Spec-Nachschau N2-4), verkörpert;
- `BEO-ALL/kopf-des-plans-hinter-diff-und-dod` (Verifikation F-3), verkörpert;
- `BEO-ALL/beleg-und-gelaufener-stand-getrennt` (Verifikation F-1, Matrix vor den Stempeln), verkörpert.

Es gibt keine neue Klasse, und kein Eintrag erreicht mit diesem Slice 3×. Ohne eigenen Eintrag bleiben Code-Review
F-5, Verifikation F-5, F-6 und N-1 sowie Spec-Nachschau N2-2 (Ratelücke im Plan, vom Implementer geschlossen), je oben
oder im Report mit Ausgang.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt `blf-process`,
`blf-engine`, `blf-model` und gegebenenfalls die Konfiguration von a-check.

**Vorgelagert — offene Beobachtungen sichten:** Register beim Anlegen am 2026-12-18 gesichtet. Treffer:
`BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung` (3× mit slice-531), dieselbe Klasse im Prozesspfad;
`BEO-ALL/tragende-stelle-ohne-fall` (verkörpert) — die Mutationen der Markierungen in §2. Beim Start erneut zu
sichten.

Alle berührten Sub-Areas GF.

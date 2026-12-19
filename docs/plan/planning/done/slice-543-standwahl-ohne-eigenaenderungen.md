# Slice slice-543: Standwahl ohne Eigenänderungen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) (Scope);
[ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md),
[ADR-0021](../../adr/0021-workflow-engine.md).

**Berührte Spec-Stellen:** `SPEC-401` Nr. 3 und Nr. 4 a) bis d), f) bis h) · `SPEC-457` Nr. 5 · `SPEC-462` Nr. 2 c) ·
`SPEC-386` Nr. 6 · `SPEC-454` Nr. 11 · `SPEC-309` · `SPEC-341` Nr. 11 · `SPEC-123` · `SPEC-456` Nr. 5 · `SPEC-124` ·
`ARC-004` · `ARC-087`

**Verantwortlich:** pt9912 mit Claude, Zweig `slice-543`

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

Herkunft: Zerlegung von [slice-057](../done/slice-057-entscheiden-auf-dem-stand-des-ereignisses.md) nach dessen
Startabgleich in §3 (Rückführung „zu groß“); dieser Slice trägt dort Teil b).

**Bedrohung, im Wortlaut** (Grenze `ARC-004` mit `ARC-087`; Eigenschaft, die sie verletzt: die Prüfung auf Vorteile
der auslösenden Person nach [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), Fall `SEC-53`
zu `THR-046`): Eine Prozessinstanz liest das auslösende Objekt beim Schritt, nicht beim Ereignis, und trägt dabei die
Urheber ihres Ereignisses. Beispiel: P1 setzt die Abteilung von P2 auf `vertrieb`, Instanz I1 entsteht mit den
Urhebern {P1}. Bevor I1 entscheidet oder wirkt, setzt P2 sich selbst zurück auf `berichte`; Instanz I2 entsteht mit
{P2}. I1 liest jetzt `berichte`, entscheidet „zutreffend“ und weist P2 die Rolle zu, geprüft allein gegen {P1}; I2
findet die Zuweisung vor und endet mit `NO_EFFECT` statt `OWN_ADVANTAGE_REJECTED`. Das Fenster reicht vom Ereignis bis
zum Befehl, über einen Warteschritt bis zu dessen Frist. Dazu kommt die Folge derselben Ursache ohne zweite Person:
Wirkt eine frühere Instanz nach einer späteren, bleibt eine Rolle stehen, deren Regel nicht mehr zutrifft.

**Ziel:** Der fällige `APPLY_COMMAND` bildet nach
[ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 2 und Nr. 3 unter der Objektsperre
den Kandidaten O auf der Ereignisversion und N am gesperrten Stand, wählt zwischen beiden und wirkt über `prepare` und
`apply` der gebundenen Handler. Das Beispiel aus der Bedrohung endet in beiden Reihenfolgen ohne Zuweisung an P2 und
mit `OWN_ADVANTAGE_REJECTED` für I2. Der Slice gilt für Profile ohne Eigenänderungen: Solange kein Prozess eine
Attributposition des auslösenden Objekts schreibt, besteht O allein aus der Ereignisversion.

Dazu schließt er den Rest der Instanzsperre nach `SPEC-454` Nr. 11: „Wer die Instanz ändert, liest sie … mit `lock`
`EXCLUSIVE`, in der Reihenfolge nach SPEC-386 Nr. 6.“ Die Schrittausführung (`held` vor `applyStep` und `fail` in
`ProcessKernel`) und die Aufrufe des Prozess-Adapters (`ProcessDispatch`) schreiben noch per Compare-and-Set ohne
Sperre. Im Schritt sperrt der Befehl Objektzeilen, die vor den Prozessinstanzen stehen; die Instanzsperre folgt
deshalb erst nach der Objektsperre vor der Wahl.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Felder der Instanz nach `SPEC-124`, `start_key` mit Upgrade und der Instanzlesezugriff unter `EXCLUSIVE` bei
  Übernahme, Abschluss nach abgelaufener Lease und Vormerkung des Abbruchs —
  [slice-057](../done/slice-057-entscheiden-auf-dem-stand-des-ereignisses.md) legt diese Grundlage vorher;
  dieser Slice schreibt in die Felder, er legt sie nicht an.
- Wegwechsel nach `SPEC-401` Nr. 4 e), Rückwechselgrenze, Fortschreiben von `pathChanges` und `branchReturns` und der
  Gegenfall K-1 — [slice-544](../done/slice-544-wegwechsel-mit-rueckwechselgrenze.md). Weicht der gewählte Weg
  vom
  gelaufenen
  ab, gilt bis dahin der Zwischenausgang, den Liefer-Punkt 1 festlegt
  ([CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-47).
- Eigenänderungen derselben Instanz in O (`SPEC-401` Nr. 4 a)), Positions- und Wegbelege der Prozessschreibung
  (`SPEC-441` Nr. 4 f)), Gegenfall K-2 und gültige Eigenwirkung —
  [slice-545](../open/slice-545-eigenaenderungen-mit-positionsbelegen.md). Eine eigene Schreibung ohne Positionsbeleg
  endet
  hier nach `SPEC-401` Nr. 4 g).
- Der Ausdruck `result` — [slice-312](../open/slice-312-produktive-prozessausdruecke-anbinden.md); `resultSteps` in
  `CandidateDependencies` bleibt bis dahin leer.
- Objekte, die eine Regel über Relationen liest, und andere Auslöser als `ObjectChanged.v2` —
  [slice-061](../open/slice-061-urheber-ueber-relationspfade-und-andere-ausloeser.md).
- Prüfung auf Vorteile über den Weg hinaus, den die Instanz geht (`SPEC-386`, `SPEC-404`) — `wave-005-iam`.
- Anlage der Instanzen über einen Vertrag für alle Schreiber — [ADR-0021](../../adr/0021-workflow-engine.md) Nr. 5,
  `slice-071`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Entscheidung des Architects vor dem Code**, festgehalten in der Spezifikation, mit einer ADR mit `Schärft:`,
      wo die Antwort Architektur-Wirkung hat. Der Architect bestätigt, dass die Standwahl ohne Eigenänderungen mit
      [ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 2 vereinbar ist: O allein aus
      der Ereignisversion, solange kein Objektbefehl eine Attributposition des auslösenden Objekts schreibt, und eine
      eigene Schreibung ohne Positionsbeleg endet nach `SPEC-401` Nr. 4 g). Er legt fest, wie ein Schritt endet, dessen
      gewählter Weg vom gelaufenen abweicht, bis slice-544 den Wegwechsel trägt, und wie das Ergebnis JVM-kompatibel
      an `StepInputs` bindet ([Review vom 2026-12-09](../../../reviews/2026-12-09-slice-057-code.md) F-1).
- [x] **Kandidaten, Wahl und Wirkung in `make test`.** `ProcessCandidateEvaluation` nach `SPEC-457` Nr. 5; O auf der
      Ereignisversion, N am gesperrten Stand mit den Urhebern der Fremdherkunft (`SPEC-401` Nr. 4 b)), die Wahl nach
      c), `prepare` und `apply` der gebundenen Handler mit dem Fallback nach d), die Folgeinstanz nach f) ohne
      Wegwechsel. Fehlende Herkunft endet mit `PROVENANCE_MISSING` nach g), getrennt von der regulär gelöschten
      Ereignisversion und dem vorübergehenden Lesefehler. Das Audit-Ereignis trägt `processSelection` (`SPEC-123`), der
      Decision Trace `processBasis` (`SPEC-456` Nr. 5) für diese Anlässe. Die Aktivierung ohne gebundenen
      `ProcessCandidateCommandHandler` ist `PROCESS_DEFINITION_INVALID` (`SPEC-401` Nr. 3 b)). Die Fälle folgen aus
      der Matrix in §3.
- [x] **Sperrfolge und Beispiel am produktiven Weg.** `AssignmentGate` hält die übergreifende Sperrfolge nach
      `SPEC-386` Nr. 6 beim Rollenentzug ([CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md)
      R-16), auch unter der Standwahl; Schritt und `ProcessDispatch` sperren die Instanz `EXCLUSIVE` nach den
      Objektzeilen, je Weg ein Fall,
      der bei vertauschter Folge rot wird. Das Beispiel aus §1 läuft in beiden Reihenfolgen mit erzwungener
      Reihenfolge am produktiven `advance` in `make e2e-embedded`: keine Zuweisung an P2,
      `OWN_ADVANTAGE_REJECTED` für I2. Die Fallback-Probe aus `SPEC-401` Nr. 4 h) letzter Satz zeigt, dass der Commit
      bei Zählerstand und Wirkungs-Audit der alleinigen Ausführung von O entspricht; die Tresorreferenzen trägt
      [slice-528](../in-progress/slice-528-objektbefehle-eines-prozesses-anbinden.md). Der Durchstich „Herkunft“ aus der
      Fitness Function von [ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) läuft ebenso
      in `make e2e-embedded`, mit dauerhafter Lücke, gelöschter Ausgangsversion und aufgeräumter Outbox.

### Abnahme- und Closure-Pflichten

- [x] Zustands- und Satztabelle: §3 nennt nach dem Commit der Entscheidung und vor dem ersten Code-Commit den
      Zustandsraum aus dem Wortlaut von `SPEC-401` Nr. 4 a) bis d), f), g) und h), soweit dieser Slice sie trägt (je
      Kandidat: Weg und Befehlsfelder gleich oder verschieden, Befehl in beiden oder einem, hinzugekommene Identität,
      Abweisung von N, Herkunft belegt, fehlend, regulär gelöscht oder vorübergehend unlesbar, Replay; Paare, wo die
      Spezifikation eine Rangfolge setzt, etwa Wahl vor Fallback), und jeden Satz dieser Stellen mit Fall, Probe mit
      Träger oder Ausnahme mit Grund.
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
- [x] E2E an der Closure nach `SPEC-542` Anm. 10 Nr. 7 (der Diff ändert Dateien unter `referenzanwendung/`): jedes
      E2E-Target nach Nr. 1 einmal, nacheinander, auf dem Stand, der nach `main` geht; Exit und Commit in §7
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update für den neuen Vertrag in `blf-api` und `docs/user/regelpakete.md`, soweit die Standwahl dort
      beschrieben ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/`: `ProcessCandidateEvaluation` mit `CandidateSubject`, `CandidateStepInputs`, `CandidateDependencies`, `CandidateRead`; `ProcessCandidateCommandHandler` | neu | Kandidaten-Auswertung nach `SPEC-457` Nr. 5, Vorbereiten und Anwenden nach `SPEC-401` Nr. 3 b) |
| Signaturstand der Ports (`make port-signaturen-schreiben`) | update | neuer Vertrag in `blf-api` |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessKernel.kt` | update | Kandidaten unter der Objektsperre, Wahl, Fallback, Folgeinstanz, `PROVENANCE_MISSING` |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessInstances.kt` | update | Folgeinstanz mit `followUpOf` und dem Schlüssel `followUp` aus slice-057 |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessStepAudit.kt` | update | `processSelection` am Audit-Ereignis (`SPEC-123`) |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Runtime.kt` | update | `processBasis` im Decision Trace (`SPEC-456` Nr. 5) |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/EngineObjectWriter.kt` | update | Versionsherkunft für N lesen (Vertrag aus [slice-295](../done/slice-295-herkunft-von-objektversionen-bewahren.md)) |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ObjectProcessRelationCommands.kt` | update | `prepare` und `apply` der Relationsbefehle |
| `iam/application/open-iam-access/src/main/kotlin/io/github/pt9912/openiam/iam/access/AssignmentGate.kt` | update | Bindung des geschützten Rollenbefehls an die Sperrfolge nach `SPEC-386` Nr. 6 (R-16) |
| `blf/core/blf-process/src/test/kotlin/io/github/pt9912/openiam/blf/process/ProcessKernelTest.kt` und neue Testklasse der Standwahl daneben | update / neu | Fälle der Matrix nach `SPEC-401` Nr. 4 |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/` | neu | Beispiel aus §1 in beiden Reihenfolgen und Fallback-Probe am produktiven `advance` |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |

### Entscheidung des Architects (Liefer-Punkt 1)

Stand 2026-12-18. Keine neue ADR: Punkt 1 bestätigt
[ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md), Punkt 2 ist eine befristete Abweichung
des gebauten Stands und steht im Carveout, Punkt 3 präzisiert eine Vertragsform in der Spezifikation.

1. **Vereinbarkeit mit Nr. 2 der ADR: bestätigt.** O ist dort die Ereignisversion, ergänzt um die wirksamen
   Eigenänderungen derselben Instanz mit Positionsbeleg. Im gebauten Stand schreibt kein Prozessbefehl eine
   Attributposition des auslösenden Objekts: `CREATE_OBJECT` und `UPDATE_OBJECT` haben keinen Handler
   ([slice-528](../in-progress/slice-528-objektbefehle-eines-prozesses-anbinden.md)), Relations- und Zuweisungsbefehle
   schreiben keine Attributposition. Die Menge der Eigenänderungen ist leer, und O allein aus der Ereignisversion ist
   ihr Spezialfall, keine Abweichung. Den gelaufenen Weg führt O damit nicht: Er entstand am Stand des
   Regelschritts (`SPEC-462` Nr. 2 c)), O liest die Ereignisversion. Liegt zwischen Ereignisversion und gesperrter
   Version eine Version mit Herkunft aus dieser Instanz ohne Positionsbeleg, endet der Schritt nach `SPEC-401` Nr. 4
   g); das ist der Wortlaut von g), kein Zwischenausgang. Ob ein Handler aus slice-528 den Beleg nach `SPEC-401`
   Nr. 3 b) schreibt, trägt slice-528; hier belegt eine gestellte Version ohne Positionsbeleg den Ausgang (Risiko
   in §6).
2. **Zwischenausgang bei abweichendem Weg: Lesart (a), als
   [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-47.** Verglichen wird der Weg des
   gewählten Kandidaten mit dem gelaufenen, nicht mit O: nach der Wahl nach `SPEC-401` Nr. 4 c) und erneut nach dem
   Rückgriff auf O nach d). O weicht ab, wenn vor dem Regelschritt eine Fremdänderung lag; `SPEC-401` Nr. 4 d)
   („Führt O zum Wegwechsel, wirkt e).“) sieht das vor. Gleicher Weg mit anderen Befehlsfeldern ist keine
   Abweichung und wirkt nach c) und d). Bei Abweichung bereitet der Schritt den gewählten Kandidaten nicht vor
   (`prepare` entfällt), rollt seine Transaktion zurück und beendet die Instanz im eigenen Commit mit
   `EVALUATION_ERROR` ohne Wiederholung in `FAILED` (der bestehende endgültige Fehlerweg des Kerns). Es entstehen
   kein Command-Eintrag, kein Wegwechsel, keine Folgeinstanz und kein `processSelection`: `SPEC-123` kennt
   `REJECTED` allein für `PROVENANCE_MISSING`, und eine andere Form bliebe nach slice-544 in der Kette stehen. Das Log
   nennt Code und Schritt ohne Werte. Die Spezifikation bleibt Zielbild und ändert sich nicht. Verworfen: (b) ist
   Option C der ADR (allein die Ereignisversion), dort verworfen, und ließe die überholte Wirkung aus §1
   festschreiben. (c) zieht `pathChanges`, `branchReturns` und die Wegwechselzahl in `commandId` nach, also den
   Gegenstand von slice-544; die Rückführung „zu groß“ aus §4 tritt nicht ein. Für die Tabelle: f) gilt hier allein
   bei der Wahl von O wegen einer betroffenen hinzugekommenen Identität; die Folgeinstanz beim bloßen Wegwechsel und
   h) erster Fall (K-1) bleiben bei slice-544. Im Beispiel aus §1 endet I1 mit diesem Ausgang: Die Wahl fällt
   wegen der hinzugekommenen Identität P2 auf O, und O führt nicht den auf `berichte` gelaufenen Weg. I2 endet mit
   `OWN_ADVANTAGE_REJECTED`; „keine Zuweisung an P2“ gilt unverändert. Korrigiert am 2026-12-18 nach dem Befund im
   Startabgleich; die Lesart des Codes ist bestätigt, Code und Fälle ändern sich nicht.
3. **Bindung an `StepInputs`: bestätigt, Satz in `SPEC-457` Nr. 5 c).** `StepInputs` behält Felder und
   Konstruktor; was die Kandidatenauswertung über `result` hinaus liefert, steht allein in `CandidateStepInputs`. Damit
   ändert sich keine Binärsignatur von `StepInputs`
   ([Review vom 2026-12-09](../../../reviews/2026-12-09-slice-057-code.md) F-1). Prüfform: Der Diff von
   `make port-signaturen-schreiben` ändert keine Zeile von `StepInputs`; das hält das Review.

Akzeptiertes Negativ: Bis slice-544 bewirkt eine Instanz, deren Weg am Befehl abweicht, nichts mehr, auch keine
Wirkung, die der gewählte Weg verlangte, und keine Folgeinstanz nach f) bei Wahl von O. Die Fremdänderung, die N
trägt, hat ihr eigenes `ObjectChanged.v2` und damit eine eigene Instanz, soweit der Auslöser sie trifft. Der Ausgang
steht als `FAILED` an der Instanz und im Log; ein Audit-Ereignis schreibt er nicht.

### Entscheidungen des Architects nach dem Review (2026-12-18)

Plan-Änderung nach dem [Code-Review](../../../reviews/2026-12-18-slice-543-code.md) und der
[Verifikation](../../../reviews/2026-12-18-slice-543-verifikation.md). Keine neue ADR: Nr. 1 schärft die
Spezifikation, Nr. 2 und Nr. 4 ändern den Plan, Nr. 3 bestätigt die Spezifikation.

1. **Sperrfolge der Zuweisungsschranke unter der Standwahl (F-6): Spezifikation geschärft.** Die vertauschte Folge
   ist nicht zulässig. `SPEC-386` Nr. 6 verlangt die Reihenfolge auch für die Sperren nach der Wahl untereinander,
   `SPEC-309` Nr. 3 a) die Serialisierung vor den Prüfungen. Eine Prüfung vor der Sperre läse gegen einen
   gleichzeitigen Schreiber an einer anderen Identität derselben Person einen überholten Stand. `SPEC-401` Nr. 3 b)
   („schreibt nichts“) ließ offen, wie das ohne Erhöhung geht; der Satz steht jetzt dort, mit der Operation `lock`
   nach `SPEC-341` Nr. 11 c). Folge: `prepare` nimmt die Sperren von `execute` in dessen Reihenfolge. Bei
   `ASSIGN_ROLE` sind das der Zähler der Zuordnungen, `lock` für Identität und Person wie `serialize`, danach die
   Prüfungen mit der Identitätszeile. Bei `END_ASSIGNMENT` sind es `openEnd`, `lock`, danach die Zuweisungszeile
   `EXCLUSIVE`. `apply` ruft `advance` vor dem Schreiben, beim vorbereiteten `NO_EFFECT` nicht. `lock` kommt in den
   Vertrag `AssignmentRevision` (`open-iam-api`); der Signaturstand zieht nach. Die Mutation „`prepare` von N
   schreibt“ bleibt rot, denn `lock` erhöht nicht. `lock` sperrt den Schlüssel auch ohne Datensatz und legt keinen
   an; das hält `AssignmentRevisionTest` (`make test`), die Fallback-Probe zeigt es nicht. Verworfen:
   `advance` in `prepare`, denn der verworfene Versuch von N änderte den Zählerstand gegen Nr. 4 h). Die
   vertauschte Folge mit `CONFLICT` als Ausweg ist ebenfalls verworfen: Der Satz zum Deadlock in Nr. 4 d) deckt die
   Wiederholung, nicht die Prüfung auf überholtem Stand.
2. **Tresorreferenzen der Fallback-Probe (V-2, F-3): Liefer-Punkt 3 eingeschränkt.** Kein gebauter Befehl mit
   `prepare` und `apply` schreibt Attributwerte; Tresorreferenzen entstehen erst mit einem Objektbefehl. Der Vergleich
   nach `SPEC-401` Nr. 4 h) letzter Satz umfasst hier Zählerstand und Wirkungs-Audit. Die Tresorreferenzen trägt
   [slice-528](../in-progress/slice-528-objektbefehle-eines-prozesses-anbinden.md) im Liefer-Punkt „Durchstich“.
3. **Aktivierung ohne Kandidaten-Handler (F-4): Spezifikation bestätigt, Bau in diesem Slice.** `SPEC-401` Nr. 3 b)
   legt fest: Für eine Befehlsart unter Nr. 4 ohne gebundenen `ProcessCandidateCommandHandler` ist die Aktivierung
   `PROCESS_DEFINITION_INVALID`. Ein Kern ohne `standwahl` kann Nr. 4 nicht ausführen; für ihn ist keine Befehlsart
   unter Nr. 4 gebunden. Folge: Lesen und Aktivieren einer Definition mit Auslöser `ObjectChanged.v2` weisen jeden
   `APPLY_COMMAND` ab, dessen Befehlsart keinen solchen Handler hat oder dessen Kern ohne `standwahl` läuft. Wie die
   Prüfung davon erfährt, wählt der Implementer; ändert das `blf-api`, zieht der Signaturstand nach. Erreicht ein
   solcher Schritt dennoch die Ausführung, endet er auf dem bestehenden Weg „kein Handler gebunden“, nie mit
   `execute`. Andere Auslöser und Activities behalten `execute`. `REQUEST_ASSIGNMENT` ist ohne Handler schon
   abgewiesen.
4. **Durchstich „Herkunft“ der Fitness Function von
   [ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) (F-11): in diesem Slice.** Kein
   anderer Slice trägt `SPEC-401` Nr. 4 g); slice-544 und slice-545 schließen es mit Verweis hierher aus. Ein Fall im
   Durchstich der Standwahl hält drei Ausgänge an PostgreSQL. Die dauerhafte Lücke, ein Beleg der Ereignisversion per
   SQL in der Fixture entfernt, endet in `FAILED` mit Audit `PROVENANCE_MISSING`. Die regulär gelöschte
   Ausgangsversion folgt `EVALUATION_ERROR`. Der über den vorhandenen Aufräumweg entfernte Outbox-Eintrag mit Beleg
   bleibt verarbeitbar. Akzeptiertes Negativ: die Lesestörung an PostgreSQL. Ohne Fehlerhaken im Hauptcode lässt
   sie sich dort nicht stellen. Über die Wiederholung entscheidet allein der Kern, und den Weg hält der Fall
   „vorübergehender Lesefehler“ in `make test`.

Nachtrag nach der Nacharbeit (Stand `e8de2c012`):

5. **„Ein Aufruf ohne Standwahl behält `execute`“: Satz geschärft.** Der Implementer las ihn für andere Auslöser.
   Das ist die Lesart; `SPEC-401` Nr. 3 b) sagt jetzt, dass `execute` allein außerhalb von Nr. 4 gilt (anderer
   Auslöser, Activity) und ein Kern ohne Standwahl keine Befehlsart unter Nr. 4 bindet. Eine Instanz unter
   `ObjectChanged.v2` ohne Ereignisgrundlage folgt beim frischen Befehl Nr. 4 g), wie es `SPEC-124` („Fehlende
   Ereignisgrundlage oder Herkunft folgt SPEC-401 Nr. 4 g)“) und
   [ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 7 verlangen (Nachschau N-6;
   die erste Fassung dieses Satzes ließ sie auf `execute` und widersprach beiden).
6. **Laufzeitwächter in `ProcessCommandStep.execute`: bleibt, mit Fall.** Der Kern liest jede Definition beim Start
   und beim Schritt mit seinen eigenen Deklarationen; weichen sie ab, ist der Stand schon beim Laden nicht ladbar.
   Der Wächter sichert den Befehlsschritt, falls ein Definitionsweg ihn mit fremden Deklarationen erreicht. Ohne ihn
   fiele ein solcher Schritt auf `execute` zurück, also auf den Befund F-4. `SPEC-401` Nr. 3 b) nennt jetzt seinen
   Ausgang. Fall in `ProcessCommandStepTest` am Befehlsschritt: ohne Standwahl, Paket mit Deklarationen
   `candidate = true` gelesen, endet am Befehl unter `ObjectChanged.v2` auf dem `EVALUATION_ERROR`-Pfad ohne Aufruf
   von `execute`. Er wird rot, wenn der Wächter entfällt. Eine Instanz unter `ObjectChanged.v2` ohne
   Ereignisgrundlage endet am frischen Befehl nach Nr. 4 g) in `FAILED` mit
   `PROVENANCE_MISSING`, ohne Versionsfelder, die nicht bekannt sind (`SPEC-123`), gleich ob der Kern Standwahl hat.
7. **Statische `PROZESS_DEKLARATIONEN` der Referenzanwendung: unterläuft `SPEC-401` Nr. 3 b) nicht, Kopplung mit
   Fall.** Katalog, Regelstände, Broker und Freigabe lesen mit einer festen Deklaration, in der jede Befehlsart
   `candidate` ist; der Kern entsteht später. In der Basiskomposition stimmt das, denn sie bindet die Standwahl und
   allein Kandidaten-Handler. Eine Abweichung endet beim Laden im Kern mit `RULE_SNAPSHOT_UNAVAILABLE`, zur Laufzeit
   statt bei der Aktivierung. Damit sie nicht entsteht, hält ein Fall in `BasiskompositionTest` (`make test`) die
   Befehle von `PROZESS_DEKLARATIONEN` gleich denen von `processes.declarations`, `candidate` eingeschlossen.
   Verworfen: die Deklarationen aus dem Kern lesen; der Kern entsteht nach dem Katalog, und die Umstellung der
   Reihenfolge wäre ein eigener Umbau der Komposition.

### Startabgleich vor dem Code (2026-12-18, Implementer)

Gemessen am Stand `0795ce554`:

- `blf-api` führt weder `ProcessCandidateEvaluation` noch `ProcessCandidateCommandHandler`; `StepInputs` hat drei
  Felder (`Process.kt`). Die Felder der Instanz nach `SPEC-124` (`trigger_object_version`, `trigger_causes`,
  `follow_up_of`, `results[].processBasis`) liest und schreibt `ProcessInstances.kt` seit slice-057.
- `AuditEventDraft` führt kein `processSelection`, `DecisionTrace` in `Runtime.kt` kein `processBasis`.
- `ObjectVersionProvenanceStore.read` liefert je Version Objektstand und Herkunft; eine fehlende Herkunft ist `null`,
  eine nicht mehr gespeicherte Version fehlt in der Liste.
- `ProcessStepEvaluation` liest das auslösende Objekt im Stand beim Schritt (`SPEC-462` Nr. 2 c)). Der gelaufene Weg
  entsteht damit am Stand des Regelschritts, nicht an der Ereignisversion.

**Befund zur Entscheidung, Punkt 1 und 2.** Die Folgerung „O führt den gelaufenen Weg“ gilt nur, solange vor dem
Regelschritt keine Fremdänderung liegt: Nach `SPEC-462` Nr. 2 c) liest `EVALUATE_RULE` den Stand beim Schritt. Im
Beispiel aus §1 lief I1 seinen Regelschritt auf `berichte`, O liest `vertrieb`. Ebenso kann der Fallback nach d) auf O
einen anderen Weg wählen. Der Code folgt dem Wortlaut von
[CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-47 („der nach c) und d) gewählte Kandidat
führt einen anderen Weg als den gelaufenen“). Der Vergleich gilt gegen den gelaufenen Weg, nicht gegen O. Im Beispiel
wählt I1 nach c) O, weil der N-Befehl P2 betrifft und P2 als Urheber der Fremdänderung hinzugekommen ist. O führt einen
anderen Weg, also endet I1 nach R-47 ohne Wirkung, und I2 endet mit `OWN_ADVANTAGE_REJECTED`.

### Zustands- und Satztabelle (2026-12-18, Implementer)

Die Tabelle gilt für den fälligen `APPLY_COMMAND` einer Instanz aus `ObjectChanged.v2` mit `triggerObjectVersion` und
einem gebundenen `ProcessCandidateCommandHandler`. Die Fälle stehen in `ProcessStandwahlTest` unter
`blf/core/blf-process/src/test/`, sofern die Zeile keinen anderen Ort nennt.

| Zelle | Erwartung (Stelle) | Fall | Mutation, die ihn rot macht |
|---|---|---|---|
| Weg und Felder gleich | O wirkt mit den Urhebern von O; `prepare` und `apply` mit O, kein `processSelection` (Nr. 4 c), d); `SPEC-123`) | „gleicher Weg und gleiche Felder wirken mit O“ | Wahl fällt immer auf N |
| Weg gleich, Felder verschieden | N wirkt mit den Urhebern des Ereignisses und der relevanten Fremdänderung (b), c)); `processSelection` `FOREIGN_CHANGE` | „verschiedene Felder wirken mit N“ | Urheber von N ohne Fremdherkunft |
| Gewählter Kandidat N, Weg weicht vom gelaufenen ab | R-47: kein `prepare`, Instanz `FAILED` mit `EVALUATION_ERROR` ohne Wiederholung, kein Ledger-Eintrag | „abweichender Weg endet ohne Wirkung“ | Vergleich gegen den gelaufenen Weg entfernt |
| Befehl allein in N, Weg wie gelaufen | N wirkt (c) „auch wenn nur ein Kandidat den Befehl enthält“) | „Befehl allein in N wirkt mit N“ | Wahl bei fehlendem O-Befehl auf O |
| N-Befehl betrifft hinzugekommene Identität | Wahl O ohne `prepare` von N (c)); `processSelection` `ADDED_IDENTITY` | „hinzugekommene Identität wählt O“ | Prüfung der hinzugekommenen Identität entfernt |
| O-Befehl betrifft hinzugekommene Identität | ebenso (c) „von O oder N“) | „hinzugekommene Identität im O-Befehl wählt O“ | Prüfung allein am N-Befehl |
| Wahl O wegen hinzugekommener Identität, Weg wie gelaufen | Folgeinstanz derselben Definition im selben Commit, `followUpOf`, Auslöser aus dem Herkunftsbeleg der gesperrten Version (f), `SPEC-124`) | „hinzugekommene Identität legt Folgeinstanz an“ | Anlage entfernt |
| Folgeinstanz zweimal | eindeutig je Elterninstanz und Schritt (f)) | „Folgeinstanz bleibt eindeutig“ | `start_key` ohne Schritt |
| `prepare` von N `OWN_ADVANTAGE_REJECTED`, O Weg wie gelaufen | Fallback: `prepare` und `apply` mit O und dessen Urhebern; der verworfene Versuch schreibt nichts; `OWN_ADVANTAGE_FALLBACK` (d)) | „Abweisung von N fällt auf O zurück“ | Fallback entfernt |
| Fallback auf O, O weicht vom gelaufenen Weg ab | R-47 | „Fallback mit abweichendem Weg endet ohne Wirkung“ | Vergleich allein für N |
| Fallback auf O, `prepare` von O weist ab | Nr. 3 e): `OWN_ADVANTAGE_REJECTED` endgültig `FAILED` (d) „endgültige Abweisung von O“) | „Abweisung von O ist endgültig“ | — (Bestand `FINAL_CODES`) |
| Fallback-Probe | N wäre ohne Eigengunstprüfung `NO_EFFECT`; die Prüfung weist N ab; der Commit gleicht der alleinigen Ausführung von O (h) letzter Satz) | „Abweisung von N fällt auf O zurück“ am Kern; „die Fallback-Probe gleicht der alleinigen Ausfuehrung von O“ in `ProzessStandwahlPostgresTest` am produktiven Schritt (Aufbau unter „Gebauter Stand“) | `prepare` von N schreibt |
| Herkunft der Ereignisversion fehlt | g): `FAILED` ohne Wiederholung, Anlass `PROVENANCE_MISSING`, keine Wirkung, kein Ledger | „fehlende Herkunft der Ereignisversion“ | Prüfung entfernt |
| Herkunft einer relevanten Zwischenversion fehlt | g) | „fehlende Herkunft einer Zwischenversion“ | Prüfung allein an der Ereignisversion |
| Zwischenversion aus dieser Instanz | g) (Entscheidung Punkt 1); mit Positionsbeleg slice-545 | „eigene Schreibung ohne Positionsbeleg“ | eigene Version als fremd gezählt |
| Ereignisversion regulär gelöscht | bisheriger `EVALUATION_ERROR`-Pfad nach `retryPolicy` (g)) | „gelöschte Ereignisversion“ | als `PROVENANCE_MISSING` behandelt |
| Lesefehler vorübergehend | Wiederholungsweg (g)) | „vorübergehender Lesefehler wiederholt“ | Fehler als endgültig |
| Replay der `commandId` | erstes `CommandResult`, keine Standwahl (d), Nr. 3 c)) | „Replay ohne Standwahl“ | Standwahl vor dem Ledger |
| Irrelevante Fremdänderung | ihre Urheber zählen für N nicht (b)) | „irrelevante Fremdänderung bleibt ohne Urheber“ | Relevanz über alle Positionen |
| Rangfolge Wahl vor Fallback | hinzugekommene Identität wählt O, bevor N vorbereitet wird | Fall der Zeile „hinzugekommene Identität wählt O“ (Zähler der `prepare`-Aufrufe) | `prepare` von N vor der Wahl |
| Sperrfolge | Objekt `EXCLUSIVE` vor der Versionslesung, Instanz `EXCLUSIVE` danach (`SPEC-386` Nr. 6, `SPEC-454` Nr. 11) | „Sperrfolge des Schritts“ | Reihenfolge vertauscht |
| Sperrfolge `ProcessDispatch` | Instanz `EXCLUSIVE` vor dem Schreiben | Fall in `ProcessDispatch`-Tests | Sperre auf `NONE` |
| Sperrfolge `AssignmentGate` beim Entzug | Rechtezähler vor `assignmentRevision` vor Objektzeilen (`SPEC-386` Nr. 6, R-16) | Fall in `open-iam-access` | Reihenfolge vertauscht |
| `AssignmentRevision.lock` | ausschließlich je Schlüssel, aufsteigend nach `identityId`, ohne Erhöhung und ohne Anlage, auch ohne Datensatz (`SPEC-341` Nr. 11 c)) | `AssignmentRevisionTest` (`make test`): „lock sperrt die Zaehler ausschliesslich und aufsteigend, ohne Erhoehung und ohne Anlage“ am aufzeichnenden Satzspeicher; die Schlüsselsperre ohne Datensatz an PostgreSQL hält `PostgresRecordLocksTest` (`SPEC-446` Nr. 3 d)) | `lock` mit `NONE`, absteigende Ordnung, `advance` statt `lock`, Anlage des Datensatzes |
| Sperrfolge `AssignmentGate` unter der Standwahl | `prepare` sperrt die `assignmentRevision` mit `lock` vor Identitäts- bzw. Zuweisungszeile, `apply` erhöht sie, `NO_EFFECT` nicht (`SPEC-401` Nr. 3 b), `SPEC-341` Nr. 11 c)) | Fälle in `AssignmentGateTest` | `lock` nach der Zeile oder `advance` in `prepare` |
| Aktivierung ohne Kandidaten-Handler | `PROCESS_DEFINITION_INVALID` bei einfachem Handler und bei Kern ohne `standwahl`; anderer Auslöser aktiviert (`SPEC-401` Nr. 3 b)) | `ProcessKernelTest`: „unter ObjectChanged laedt der Kern einen Befehl allein mit Standwahl und Kandidaten-Handler“, „unter einem anderen Ausloeser laedt und fuehrt der Kern einen Befehl ohne Standwahl mit execute aus“, „der Kern behaelt den Konstruktor der Form ohne Standwahl“; `RulePackageReaderTest`: „unter ObjectChanged verlangt ein Befehl eine Deklaration mit candidate“ | Prüfung beim Lesen entfernt; `candidate` ohne Standwahl gesetzt |
| Schritt unter Nr. 4 ohne Bindung zur Laufzeit | `EVALUATION_ERROR`-Pfad, nie `execute` (`SPEC-401` Nr. 3 b)) | `ProcessCommandStepTest`: „unter ObjectChanged endet ein Befehl ohne Standwahl mit Ereignisversion ohne execute“ (Entscheidung Nr. 6) | Wächter entfernt |
| Instanz unter `ObjectChanged.v2` ohne Ereignisversion | frischer Befehl nach Nr. 4 g): `FAILED`, `PROCESS_STEP_SELECTION` mit `REJECTED`, `EVALUATION_ERROR`, `PROVENANCE_MISSING`, ohne Versionen und Kandidaten; kein `execute`, kein Command-Eintrag, keine Folgeinstanz; Replay unverändert (`SPEC-401` Nr. 3 b), `SPEC-124`) | `ProcessStandwahlTest`: „Instanz ohne Ereignisversion ohne Standwahl“ (mit Standwahl); `ProcessCommandStepTest`: „ohne Ereignisversion endet ein Befehl unter ObjectChanged ohne Standwahl mit fehlender Herkunft“ | Instanz ohne Ereignisversion ruft `execute` |
| Fehlerweg über `execute` | Code aus `execute` und aus der Auswertung als Quelle des Schritts, Sperrwahl vor `execute` (`SPEC-401` Nr. 3 e), `SPEC-386` Nr. 6) | `ProcessCommandStepTest`: „unter einem anderen Ausloeser fuehren Code, Auswertungsfehler und Sperrwahl ueber execute“ | `stepSource` um Auswertung oder `execute` entfernt; `checkMode` vor `execute` entfernt |
| Fehlerweg über `prepare` | Code aus Wahl, Vorbereitung und Anwendung als Quelle des Schritts, Sperrwahl vor `prepare` (`SPEC-401` Nr. 3 e), `SPEC-386` Nr. 6) | `ProcessStandwahlTest`: „Code und Stand aus der Vorbereitung entscheiden den Schritt“, „Code aus Wahl und Anwendung entscheidet den Schritt“; `ProcessKernelTest`: „ein Befehl mit verlangtem ADVANCE beginnt erhoehend neu und laeuft einmal“ | `stepSource` um Wahl, Vorbereitung oder Anwendung entfernt; `checkMode` in `prepare` entfernt |
| Deklarationen der Referenzanwendung | `PROZESS_DEKLARATIONEN` gleich den Befehlen des Kerns, `candidate` eingeschlossen | `BasiskompositionTest`: „die Paketdeklarationen der Komposition sind die des Prozesskerns“ (Entscheidung Nr. 7) | ein Handler ohne Kandidatenform in der Komposition |
| JVM-Form `CommandDeclaration` | Konstruktor und Kopie der Form ohne `candidate` bleiben | `BisherigeJvmFormenTest`: „CommandDeclaration behaelt Konstruktor und Kopie der Form ohne candidate“ | Konstruktor entfernt |
| JVM-Form `StepResult` | Form mit der Grundlage dieses Pakets bleibt | `ProcessInstancesTest`: „StepResult behaelt die JVM-Form mit der Grundlage dieses Pakets“ | Getter der Paketform entfernt |
| Herkunft an PostgreSQL (`SPEC-401` Nr. 4 g)) | dauerhafte Lücke `FAILED` mit `PROVENANCE_MISSING`, gelöschte Quellversion `EVALUATION_ERROR`, entfernte Outbox verarbeitbar | `ProzessStandwahlPostgresTest`: „fehlender Beleg, geloeschte Quellversion und entfernte Outbox haben je ihren Ausgang“ (`make e2e-embedded` an der Closure) | Prüfung der Herkunft entfernt |

**Sätze ohne eigenen Fall:**

- Nr. 4 a) Eigenänderungen in O, h) zweiter Fall (K-2) — slice-545; die Menge ist im gebauten Stand leer
  (Entscheidung Punkt 1).
- Nr. 4 e), f) beim bloßen Wegwechsel, h) erster Fall (K-1) — slice-544; bis dahin R-47.
- Nr. 4 c) „gesperrte Wiederwahl“ und `RETURN_LIMIT` — slice-544, weil `branchReturns` leer bleibt.
- g) „Altinstanzen“ und „Wiederaufnahme nach dauerhaftem Herkunftsmangel“ — eine Instanz unter `ObjectChanged.v2`
  ohne `triggerObjectVersion` endet am frischen Befehl nach g) mit `PROVENANCE_MISSING` (Fall „Instanz ohne
  Ereignisversion …“, umzustellen nach den Entscheidungen nach dem Review Nr. 5); ein separat freigegebener Pfad
  der Wiederaufnahme ist nicht Gegenstand.
- Hinzugekommene Identität: Der Kern vergleicht `identityId` und `personId` der Urheber mit den Kennungen des Befehls.
  Die Zuordnung weiterer Identitäten einer Person nach `SPEC-348` liegt in IAM und ist Grenze im KDoc mit Träger
  slice-061.

### Gebauter Stand (2026-12-18, Implementer)

Die Datei-Tabelle oben ist der Plan; gebaut ist dieser Teil:

| Datei / Komponente | Stand |
|---|---|
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/ProcessCandidates.kt` | neu: Kandidatenauswertung, `PreparedProcessCommand`, `ProcessCandidateCommandHandler`; Signaturstand geschrieben, `StepInputs` unverändert |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ProcessStepEvaluation.kt` | update: Auswertung auf der Kandidatengrundlage mit Mandantenprüfung und direkten Positionen je Regel und Feld |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessStandwahl.kt` | neu: Objektsperre, Versionslesung, O und N, Wahl nach c), Folgegrundlage nach f), `PROVENANCE_MISSING` nach g) |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessKernel.kt` | update: Vorbereiten, Rückgriff nach d), R-47, Folgeinstanz, `processBasis` am Regelergebnis; Instanzsperre nach den Objektzeilen, auch im Fehlerweg |
| `iam/application/open-iam-access/src/main/kotlin/io/github/pt9912/openiam/iam/access/AssignmentGate.kt` | update: `ASSIGN_ROLE` mit `prepare` ohne Schreiben und `apply` mit `assignmentRevision` |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/Basiskomposition.kt` | update: Standwahl an Objektsperre und Versionsherkunft der Persistenz gebunden |
| `ProcessStandwahlTest`, `ProcessStepEvaluationTest` (`blf-testing`), `AssignmentGateTest` | Fälle der Tabelle oben, soweit gebaut |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/`: `AuditProcessSelection.kt`, `Audit.kt`, `ProcessCandidates.kt`, `Runtime.kt` | neu / update: `processSelection` an `AuditEventDraft` mit Prüfung der Form, `ProcessDecisionBasis` aus `blf-process` nach `blf-api`, `DecisionTrace.processBasis` mit JVM-Konstruktor der bisherigen Form; Signaturstand geschrieben |
| `blf/domain/blf-model/src/main/kotlin/io/github/pt9912/openiam/blf/model/AuditProcessSupplement.kt`, `AuditJson.kt`, `AuditStoredDraft.kt` | neu / update: `processSelection` in Kettenergänzung und gespeichertem Ereignis, nur wenn vorhanden |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessCommandStep.kt`, `ProcessKernel.kt`, `ProcessStandwahl.kt` | update: `PROCESS_STEP_SELECTION` mit `EXECUTED` im Commit der Wirkung (`FOREIGN_CHANGE`, `ADDED_IDENTITY` mit Kennung der hier angelegten Folgeinstanz, `OWN_ADVANTAGE_FALLBACK`), mit `REJECTED` im Commit von `FAILED` bei fehlender Herkunft |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessDispatch.kt` | update: Rechtezähler `SHARED`, dann Instanz `EXCLUSIVE` vor jedem Schreiben (Aufruf, Abschluss, Wiederherstellung) |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ObjectProcessRelationCommands.kt` | update: die drei Relationsbefehle mit `prepare` ohne Schreiben und `apply`; `execute` ist `apply` nach `prepare` |
| `iam/application/open-iam-access/src/main/kotlin/io/github/pt9912/openiam/iam/access/AssignmentGate.kt` | update: `END_ASSIGNMENT` mit `prepare` ohne Schreiben und `apply` mit `assignmentRevision`; `execute` behält Prüfung, `assignmentRevision`, Zuweisung |
| `blf/testing/blf-testing/`: `RuntimeScenarios.kt` (BLR-SC-03), `DrivingDefect.RT_TRACE_PROCESS_BASIS` | update: die Antwort von `evaluate` nennt kein `processBasis`; der Defekt macht BLR-SC-03 dauerhaft rot |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/ProzessStandwahlPostgresTest.kt`, `ProzessRechteFixture.kt` | neu / update: das Beispiel aus §1 in beiden Reihenfolgen und die Fallback-Probe am produktiven Schritt; die Fixture nimmt ein eigenes Paket und führt `x_delegate` (`UUID`) an Identitäten; läuft mit `make e2e-embedded` an der Closure |
| Integrationsvektor `processSelection` in `AuditSupplementVectors.kt` und `supplement-vectors.tsv` | update: läuft mit `make integration-test-blf-persistence-postgresql` |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Process.kt` | update: `CommandDeclaration.candidate` mit JVM-Form ohne das Feld; `ProcessDeclarations.of` setzt es je Kandidaten-Handler |
| `blf/domain/blf-model/src/main/kotlin/io/github/pt9912/openiam/blf/model/RulePackage.kt` | update: Lesen unter `ObjectChanged.v2` verlangt `candidate` (`SPEC-401` Nr. 3 b)) |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessKernel.kt`, `ProcessCommandStep.kt` | update: `candidate` allein mit Standwahl; Laufzeitwächter unter `ObjectChanged.v2`; zustandslose Helfer auf Dateiebene, damit die Klasse unter der Grenze `LargeClass` bleibt |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessDecisionBasis.kt`, `ProcessInstances.kt` | neu / update: frühere JVM-Form von `StepResult` mit der Grundlage in der Paketform; die Grundlage selbst steht in `blf-api` |
| `iam/ports/open-iam-api/.../AccessContracts.kt`, `iam/application/open-iam-identity/.../IdentityRevisions.kt`, `AssignmentGate.kt` | update: `AssignmentRevision.lock`; `prepare` sperrt vor den Prüfungen, `apply` erhöht |
| `tools/repo/ports/signaturstand.txt` | update: `candidate`, `lock`, Formen von `StepResult` |
| Fälle: `ProcessKernelTest`, `ProcessCommandStepTest`, `ProcessStandwahlTest`, `BasiskompositionTest`, `RulePackageReaderTest`, `BisherigeJvmFormenTest`, `ProcessInstancesTest`, `AssignmentRevisionTest`, `AssignmentGateTest`, `ObjectProcessRelationCommandsTest`, `JavaCallersTest` (`lock`), `ProzessStandwahlPostgresTest` | neu / update: Zeilen der Satztabelle |
| Fixturen: `ProcessKernelTest` und `ProcessWorld` (`blf-testing`) | update: Kandidaten-Handler und Ports der Standwahl. Die Bestandsfälle unter `ObjectChanged.v2` laufen über die Standwahl mit O = N; `assertCommandReplay` erwartet zwei Auswertungen (O und N) im ersten Lauf statt einer |
| `ProzessLadeauditDurchstichTest` (`loadWorker`), `ProzessRechteFixture` (`stepUntil`, `provenance`, `remove`) | update: Kern mit Standwahl wie die Basiskomposition; der Fall der gelöschten Quellversion steht vor dem Löschen auf `assign`. `remove` löscht die Identität samt Versionen im Speicher, weil die Basiskomposition keinen Löschbefehl für Identitäten führt (der Objektbefehl weist den Typ mit Pflichtteilnehmer mit `POLICY_UNAVAILABLE` ab) |
| `ProzessTest`: „nach einem Abbruch setzt die Instanz am offenen Schritt fort“ | update: belegt, dass ein einziger Schritt die Instanz abschließt, Schritt und Treffer des Regelergebnisses bleiben und dessen `decisionId` die der Zuweisung ist, mit `processBasis`; die Standwahl ersetzt das Regelergebnis durch das des gewählten Kandidaten (`SPEC-124`, `SPEC-456` Nr. 5 a)) |
| `ProcessCommandStep.kt` | update: frischer Befehl einer Instanz unter `ObjectChanged.v2` ohne Ereignisversion endet nach Nr. 4 g), mit und ohne Standwahl |
| Deklarationen in Bestandsfällen: `RulePackageCatalogTest`, `RuleCheckerTest`, `RuleActivationRejectionTest`, `RulePackageReaderTest` | update: `candidate = true`, weil die Pakete unter `ObjectChanged.v2` lesen |
| `MemoryRuntime.kt` (`blf-testing`), `AuditSourceAndTargetChangesTest` (`blf-api`) | update: Defekt `RT_TRACE_PROCESS_BASIS` mit der Grundlage aus `blf-api`; Feld `processSelection` in der Reflexionsprobe |

Den Befehlsschritt trägt `ProcessCommandStep.kt` neben dem Kern; der Kern ruft ihn aus `applyStep`.

Mutationen der Spalte „Mutation“, je einmal in einem Wegwerf-Arbeitsbaum gesehen (rot ist der genannte Fall):

| Mutation | roter Fall |
|---|---|
| gleicher Weg wählt N | „gleicher Weg und gleiche Felder wirken mit O“, „das Beispiel …“ |
| N ohne Urheber der Fremdänderung | „verschiedene Felder wirken mit N“, „Abweisung von N fällt auf O zurück“ |
| Prüfung der hinzugekommenen Identität entfernt | beide Fälle „hinzugekommene Identität …“, „das Beispiel …“ |
| Prüfung allein am N-Befehl | „hinzugekommene Identität im O-Befehl wählt O“ |
| Herkunft der Ereignisversion nicht geprüft | „fehlende Herkunft der Ereignisversion“ |
| eigene Schreibung als fremd gezählt | „eigene Schreibung ohne Positionsbeleg“ |
| Relevanz über alle Positionen | „irrelevante Fremdänderung bleibt ohne Urheber“ |
| Zwischenversion ohne Herkunft übergangen | „fehlende Herkunft einer Zwischenversion“ |
| gelöschte Ereignisversion als `PROVENANCE_MISSING` | „gelöschte Ereignisversion“ |
| Wegvergleich vor `prepare` entfernt | „abweichender Weg endet ohne Wirkung“, „das Beispiel …“ |
| Rückgriff entfernt | „Abweisung von N fällt auf O zurück“ |
| Wegvergleich nach dem Rückgriff entfernt | „Fallback mit abweichendem Weg endet ohne Wirkung“ |
| Anlage der Folgeinstanz entfernt | „hinzugekommene Identität wählt O und legt die Folgeinstanz an“ |
| Prüfung auf vorhandene Folgeinstanz entfernt | „Folgeinstanz bleibt eindeutig“ |
| Instanzsperre vor der Objektsperre | „Sperrfolge des Schritts“ |
| Standwahl beim Replay | „Replay ohne Standwahl“ |
| `processBasis` nicht gesetzt | „Abweisung von N …“, „gleicher Weg …“ u. a. |
| Mandantenprüfung des Kandidaten entfernt | „Kandidat eines anderen Mandanten ist ein Auswertungsfehler“ |
| Positionsversion übergangen | „Kandidat liest allein seine Grundlage …“ |
| `assignmentRevision` beim Anwenden entfernt | „Vorbereiten schreibt nichts, Anwenden erhöht assignmentRevision …“ |
| `assignmentRevision` beim Vorbereiten | „abgewiesene Vorbereitung schreibt nichts …“ |
| kein `PROCESS_STEP_SELECTION` beim Wirken | „verschiedene Felder wirken mit N“, „Abweisung von N fällt auf O zurück“, „hinzugekommene Identität wählt O und legt die Folgeinstanz an“, „Folgeinstanz bleibt eindeutig“ |
| Rückgriff ohne Grund `OWN_ADVANTAGE_FALLBACK` | „Abweisung von N fällt auf O zurück“ |
| Auswahl ohne Kennung der Folgeinstanz | „hinzugekommene Identität wählt O und legt die Folgeinstanz an“ |
| vorhandene Folgeinstanz als angelegt genannt | „Folgeinstanz bleibt eindeutig“ |
| fehlende Herkunft ohne Ereignis `REJECTED` | „fehlende Herkunft der Ereignisversion“ |
| Instanz im Prozess-Adapter ohne Sperre (`NONE`) | „der Adapteraufruf sperrt Rechtezähler, Mandant und Instanz …“, „die Vormerkung beim Start sperrt …“ |
| Rechtezähler nach der Instanz beim Abschluss | „der Adapteraufruf sperrt Rechtezähler, Mandant und Instanz …“ |
| `EXECUTED` ohne Kandidat zugelassen | „EXECUTED nennt beide Versionen und den Kandidaten“ (`AuditProcessSelectionTest`) |
| Ergänzung ohne `followUpInstanceId` | „eine bestätigte Auswahl nennt ihre belegten Felder und liest zurück“ (`AuditProcessSelectionSupplementTest`) |
| Relationsbefehl schreibt beim Vorbereiten | „Vorbereiten der Relationsbefehle schreibt nichts, Anwenden schreibt“, „CREATE_RELATION wirkt …“ |
| `assignmentRevision` beim Vorbereiten des Beendens | „Vorbereiten des Beendens schreibt nichts, Anwenden erhöht assignmentRevision und beendet“ |
| `assignmentRevision` vor der Prüfung beim Beenden (`execute`) | „Beenden mit Rechteprüfung öffnet sie vor assignmentRevision …“, „Beenden ohne Rechteprüfung sperrt die Zuordnungen …“ |
| `evaluate` nennt `processBasis` (`DrivingDefect.RT_TRACE_PROCESS_BASIS`, dauerhaft) | BLR-SC-03 in `DrivingViolationTest` |
| Wächter unter Nr. 4 ohne Bindung entfernt | „unter ObjectChanged endet ein Befehl ohne Standwahl mit Ereignisversion ohne execute“ |
| Instanz ohne Ereignisversion ruft `execute` | „Instanz ohne Ereignisversion ohne Standwahl“, „ohne Ereignisversion endet ein Befehl unter ObjectChanged ohne Standwahl mit fehlender Herkunft“ |
| `stepSource` um Auswertung, `checkMode` oder `stepSource` um `execute` entfernt (je einzeln) | „unter einem anderen Ausloeser fuehren Code, Auswertungsfehler und Sperrwahl ueber execute“ |
| `checkMode` in `prepare` entfernt | „ein Befehl mit verlangtem ADVANCE beginnt erhoehend neu und laeuft einmal“ |
| `stepSource` um die erste Vorbereitung entfernt | „Code und Stand aus der Vorbereitung entscheiden den Schritt“, „Abweisung von N fällt auf O zurück“ u. a. |
| `stepSource` um Wahl oder Anwendung entfernt (je einzeln) | „Code aus Wahl und Anwendung entscheidet den Schritt“ |
| Deklarationen der Komposition ohne `candidate`, Kern ohne Standwahl, Befehl nicht gebunden (je einzeln) | „die Paketdeklarationen der Komposition sind die des Prozesskerns“ |

Mutationen der Durchstich-Fälle, je in einer Wegwerfkopie von 708db75f5 gesehen, engster Lauf beider Klassen mit
`--tests` gegen PostgreSQL aus Compose:

| Mutation | roter Fall |
|---|---|
| Fehler der Wahl schließt den Schritt ohne Wirkung ab (`ProcessCommandStep.candidate`) | „fehlender Beleg, geloeschte Quellversion und entfernte Outbox …“ (Zweig `geloescht`) |
| fehlendes auslösendes Objekt mit endgültigem Code (`ProcessStandwahl.choose`, `CAUSES_MISSING`) | „fehlender Beleg, geloeschte Quellversion und entfernte Outbox …“ (Zweig `geloescht`) |
| Regelergebnis behält die alte `decisionId` (`ProcessCommandStep.candidate`, Ergebnisse der Instanz statt des Kandidaten) | „nach einem Abbruch setzt die Instanz am offenen Schritt fort“, „Anlage einer zutreffenden Identitaet …“ |
| Fortsetzung beginnt nach einem Abbruch beim ersten Schritt (`ProcessKernel`, Schritt aus `stepAttempts`) | „nach einem Abbruch setzt die Instanz am offenen Schritt fort“ und zwei Fälle zu Versuchen |

`EngineObjectWriter.kt` blieb unverändert: Die Versionsherkunft liest der Kern über `ObjectVersionProvenanceStore`.
`ProcessInstances.kt` ändert allein die JVM-Form von `StepResult` (Zeile oben); die Instanzfelder bestehen seit
slice-057.

Zu den Zeilen der Tabelle, die der erste Teil offen ließ:

- `processSelection` (`SPEC-123`): Die Fälle der Zeilen „Weg gleich, Felder verschieden“, „N-Befehl betrifft
  hinzugekommene Identität“ mit Folgeinstanz, „Folgeinstanz zweimal“, „Fallback“ und „Herkunft der Ereignisversion
  fehlt“ prüfen Ausgang, `objectRef`, Grund, Versionen, Kandidat und Kennung der Folgeinstanz; „Weg und Felder gleich“
  und „abweichender Weg“ prüfen, dass keines entsteht. Die Form prüfen `AuditProcessSelectionTest` (`blf-api`) und
  `AuditProcessSelectionSupplementTest` (`blf-model-tests`), die Kette `ChainedAuditWriterTest`, die Ablage ein
  Integrationsvektor.
- `processBasis` im Decision Trace (`SPEC-456` Nr. 5 a)): Das Feld steht an `DecisionTrace`; die Antwort von
  `evaluate` nennt keines (BLR-SC-03 mit dauerhaftem Defekt `RT_TRACE_PROCESS_BASIS`). Einen Trace des Prozessschritts
  baut der Kern nicht: `StepInputs` trägt keinen (`SPEC-457` Nr. 5 c)); `processBasis` steht am Regelergebnis der
  Instanz (`SPEC-124`).
- Relationsbefehle und `END_ASSIGNMENT` binden `prepare` und `apply`. `REQUEST_ASSIGNMENT` hat in keiner Komposition
  einen Handler (Tabelle in `docs/user/regelpakete.md`: „noch nicht verfügbar in der Referenzkomposition“); die
  Bindung entsteht mit dem Handler.
- Sperrfolge `ProcessDispatch`: Fälle „der Adapteraufruf sperrt Rechtezähler, Mandant und Instanz vor dem Schreiben“
  und „die Vormerkung beim Start sperrt Rechtezähler und Instanz vor dem Schreiben“ in `ProcessKernelGrundlageTest`.
- Sperrfolge `AssignmentGate` beim Entzug: `execute` öffnet die Prüfung (Zuordnungszähler), erhöht die
  `assignmentRevision` und liest dann die Zuweisung `EXCLUSIVE`; der Fall „Beenden mit Rechteprüfung öffnet sie vor
  assignmentRevision …“ hält die Folge. Den Rechtezähler davor nimmt der Kern als erste Anweisung des Schritts
  (`ADVANCE` für `END_ASSIGNMENT`). Unter der Standwahl gilt dieselbe Folge mit `lock` in `prepare` und `advance` in
  `apply` ([§3, Entscheidungen nach dem Review](#entscheidungen-des-architects-nach-dem-review-2026-12-18) Nr. 1).
- Beispiel aus §1 im Durchstich: `ProzessStandwahlPostgresTest` (beide Reihenfolgen, erzwungen über die Frist der
  zweiten Instanz). Kompiliert; der Lauf ist der E2E-Lauf an der Closure.
- Die Matrix aus `make spec-abdeckung` liegt mit dem letzten Commit des Zweigs vor.

**Fallback-Probe am produktiven Schritt (`SPEC-401` Nr. 4 h) letzter Satz).** Entscheidung des Koordinators vom
2026-12-18: Der Punkt steht in der DoD und bleibt im Slice. Die Prozesse des Referenzpakets bilden `identityId` aus
`$id`; O und N haben dort immer dieselben Felder, und c) wählt O ohne Rückgriff. Die Probe nutzt deshalb ein eigenes
Paket im Testquellsatz (`DELEGATION` in `ProzessStandwahlPostgresTest`): Regel `in_berichte` und Prozess
`rolle_an_delegat`, `ObjectChanged.v2` `UPDATED` an `identity`, Schritte `check` → `route` → `assign` mit `ASSIGN_ROLE`,
`identityId` aus dem Attribut `x_delegate` und `roleId` als Literal. `x_delegate` (`UUID`) steht im Typmodul
`ProzessRechteTypes` der Fixture; der Hauptcode der Referenzanwendung bleibt unverändert. Fall: „die Fallback-Probe
gleicht der alleinigen Ausfuehrung von O“.

Aufbau, Schritt für Schritt gegen `SPEC-401` Nr. 4 c), d) und h). P1 ist `otherContext` ohne Identität, P2 der
Principal `operator` mit der Identität `own`, S das Subjekt mit `x_department` `berichte`, D eine dritte Identität.
Beide Läufe teilen die Schritte 1 bis 3; der Probelauf hat Schritt 4, der Vergleichslauf nicht.

1. P2 legt S und D an. Kein Prozess startet, denn das Paket kennt allein `UPDATED`.
2. Vorlauf: P1 setzt `x_delegate` von S auf `own`. Instanz I0 mit Urhebern {P1}. Beim Schritt sind Ereignisversion und
   gesperrte Version gleich, O = N, c) wählt O. `prepare` mit {P1}: P1 hat keine Identität, also keine Abweisung nach
   `SPEC-309` Nr. 3 h). `apply` weist `own` die Rolle zu. Danach trägt `own` die Rolle (`ACTIVE`).
3. Ereignis: P2 setzt `x_delegate` von S auf D. Instanz I mit Urhebern {P2}. Ereignisversion v_E: `x_delegate` = D.
4. Nur im Probelauf, die Fremdänderung: P1 setzt `x_delegate` von S auf `own`. Gesperrte Version v_F: `x_delegate` =
   `own`. Instanz I' mit Urhebern {P1}; sie wird verschoben und läuft im Messfenster nicht.
5. Messfenster: Der Lauf liest die Stände, dann führt `drain` die Schritte von I aus. `check` liest den Stand beim
   Schritt (`berichte`), der gelaufene Weg ist `assign`.
   - Probelauf: O liest v_E: Weg `assign`, `identityId` D. N liest v_F: Weg `assign`, `identityId` `own`. Die Urheber
     von N sind {P2, P1} (b)), denn die Fremdänderung schreibt `x_delegate`, das Befehlsfeld liest. c): gleicher Weg,
     verschiedene Felder, also wirkt N, außer ein Befehl betrifft eine hinzugekommene Identität. Hinzugekommen ist
     allein P1 ohne Identität; `own` ist die Identität von P2, das schon beim Ereignis Urheber war. N wird gewählt.
     d): `prepare` von N mit {P2, P1}. `own` gehört zu P2, also `OWN_ADVANTAGE_REJECTED`. Diese Prüfung steht vor der
     bestehenden Zuweisung; ohne sie wäre N `NO_EFFECT`, weil `own` die Rolle aus Schritt 2 trägt (h)). Der Schritt
     verwendet O. Der Weg von O gleicht dem gelaufenen, also greift R-47 nicht. `prepare` von O mit {P2}: D gehört
     nicht zu P2. `apply` weist D die Rolle zu. `PROCESS_STEP_SELECTION` mit `EXECUTED` und `OWN_ADVANTAGE_FALLBACK`.
   - Vergleichslauf: v_E ist die gesperrte Version, O = N, c) wählt O. `prepare` und `apply` mit {P2} weisen D die
     Rolle zu. Kein `PROCESS_STEP_SELECTION`.
6. Orakel (h) letzter Satz): Der Unterschied der Stände über das Messfenster ist in beiden Läufen gleich. Verglichen
   werden neue Zuweisungen (D, `ACTIVE`, `RULE`), `ROLE_ASSIGNMENT_CHANGE` (`EXECUTED`, `CREATE`), die Zahl der
   `RoleAssignmentChanged.v1`, `assignmentRevision` je Identität, der Rechtezähler (`blf_policy_revision`), der Zähler
   der Principal-Zuordnungen (`iam_principal_state`) und der Zustand von I (`COMPLETED`). Allein der Probelauf hat
   `PROCESS_STEP_SELECTION`.

Grenze: Tresorreferenzen. Kein gebauter Befehl mit `prepare` und `apply` schreibt Attributwerte, also entstehen in
keinem Lauf welche, und der Fall vergleicht sie nicht. Träger ist
[slice-528](../in-progress/slice-528-objektbefehle-eines-prozesses-anbinden.md)
([§3, Entscheidungen nach dem Review](#entscheidungen-des-architects-nach-dem-review-2026-12-18) Nr. 2).

Mutationen, die den Fall rot machen müssen. Sie sind bisher nicht gesehen, denn der Fall läuft allein mit
`make e2e-embedded` an der Closure:

| Mutation | Erwartung |
|---|---|
| Rückgriff entfernt (`ProcessCommandStep.candidate`, `fallback` immer falsch) | I endet nach Nr. 3 e) in `FAILED` mit `OWN_ADVANTAGE_REJECTED`. Keine Zuweisung an D. Zuweisungen, Audit und Zustand weichen ab. |
| Prüfung auf eigene Vorteile nach der bestehenden Zuweisung (`AssignmentGate.checkedAssignment`, Zeilen getauscht) | `prepare` von N liefert `NO_EFFECT` ohne Abweisung, kein Rückgriff. Keine Zuweisung an D, kein `PROCESS_STEP_SELECTION`. |
| `prepare` von N schreibt (`AssignmentGate.AssignHandler.prepare` mit `serialize`) | Die `assignmentRevision` von `own` wächst im Probelauf, nicht im Vergleichslauf. |
| Rückgriff ohne Grund `OWN_ADVANTAGE_FALLBACK` | `fallback` ist falsch. |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-057](../done/slice-057-entscheiden-auf-dem-stand-des-ereignisses.md) liegt in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Zwischenausgang bei abweichendem Weg verlangt nach der
  Entscheidung in Liefer-Punkt 1 einen Teil des Wegwechsels; dieser Teil geht an slice-544.
- `in-progress` → `open` (blockiert — Carveout?): Der Architect verneint die Vereinbarkeit mit
  [ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 2; dann wartet der Slice auf die
  Folge-ADR.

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

- Die Sperre des Objekts beim Befehl erzeugt Konflikte mit Mutationen desselben Objekts unter Last — **Ausgang:** bei
  Closure, mit dem beobachteten Wert.
- Landet [slice-528](../in-progress/slice-528-objektbefehle-eines-prozesses-anbinden.md) vor slice-545, enden Profile,
  die eine Attributposition des auslösenden Objekts schreiben, bis dahin mit `PROVENANCE_MISSING` — **Ausgang:** bei
  Closure.
- Eine Sicherung hält im Code ohne Fall, der unter ihrem Bruch rot wird (`BEO-ALL/tragende-stelle-ohne-fall`) —
  **Ausgang:** bei Closure.
- Mit `prepare` und `apply` laufen in der Referenzkomposition auch `END_ASSIGNMENT` und die Relationsbefehle über die
  Standwahl; die Durchstiche des Entzugs (`ProzessRechtePostgresTest`) laufen erst an der Closure — **Ausgang:** bei
  Closure, mit dem E2E-Lauf.
- Beim Rückgriff ruft der Kern `prepare` zweimal in derselben Transaktion; die Handler öffnen die Rechteprüfung bzw.
  sperren die Zuordnungen dann zweimal. Am Kern und an den Handlern belegt, an PostgreSQL mit der Fallback-Probe im
  E2E-Lauf der Closure — **Ausgang:** bei Closure.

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

**Ergebnis.** Der fällige `APPLY_COMMAND` unter `ObjectChanged.v2` bildet unter der Objektsperre O auf der
Ereignisversion und N am gesperrten Stand, wählt nach `SPEC-401` Nr. 4 c), greift nach d) zurück und wirkt über
`prepare` und `apply`; fehlende Herkunft endet nach g) mit `PROVENANCE_MISSING`. Das Beispiel aus §1 endet an
PostgreSQL in beiden Reihenfolgen ohne Zuweisung an P2 und mit `OWN_ADVANTAGE_REJECTED` für I2. Schritt und
`ProcessDispatch` sperren die Instanz `EXCLUSIVE` nach den Objektzeilen.

**Belege.** Code-Review: [Report](../../../reviews/2026-12-18-slice-543-code.md) mit Nachschau in `25512350e`.
Verifikation: [Bericht](../../../reviews/2026-12-18-slice-543-verifikation.md) mit Nachverifikation in `735c3cea6`
und `b24a3d995`, Liefer-Punkte 1 und 2 erfüllt, 3 erfüllt bis auf den Lauf der Closure.

**DoD.** Die Liefer-Punkte 1 und 2 stützen sich auf die Verifikation, Liefer-Punkt 3 zusätzlich auf den E2E-Lauf
unten. `main` ist in `f9fe44ce1` in den Zweig gemerged; danach `make gates` Exit 0, `make stempel-check` ohne
Integrations- oder Generator-Einheit ohne gültigen Stempel
([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)), `make spec-abdeckung` Exit 0 ohne Befund.
Matrix und Stempel in `63e6c1a94`.

**E2E an der Closure** (`SPEC-542` Anm. 10 Nr. 7,
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)),
nacheinander auf `63e6c1a94`, dem Stand nach dem letzten Merge von `main`:

| Target | Exit | Fälle |
|---|---|---|
| `make e2e-embedded` | 0 | 179, keiner rot; darunter `ProzessStandwahlPostgresTest` 3, `ProzessRechtePostgresTest` 5, `ProzessTest` 17 |
| `make keycloak-e2e-embedded` | 0 | 12 im Lauf `keycloak`, 1 im Lauf `ganzer-weg`, keiner rot |

Der erste Closure-Anlauf auf `9877dafee` endete in `make e2e-embedded` mit Exit 2, 2 von 179 rot; der Slice ging an
den Implementer zurück:

- Rot 1, `ProzessStandwahlPostgresTest` „fehlender Beleg, geloeschte Quellversion und entfernte Outbox …“
  (`BlfException`): Die Korrektur von V-5 löschte die Identität über den Objektbefehl; die Basiskomposition führt
  keinen Löschbefehl für Identitäten. **Ausgang:** behoben in `ddb9b8748` (Löschung im Speicher, nachdem die Instanz auf
  `assign` steht); zwei Mutationen in `9ad1540d2` rot gesehen. Der Fall war vor der Closure nie gelaufen.
- Rot 2, `ProzessTest` „nach einem Abbruch setzt die Instanz am offenen Schritt fort“: Der Fall erwartete das
  Regelergebnis der Instanz; die Standwahl ersetzt es durch das des gewählten Kandidaten (`SPEC-124`, `SPEC-456`
  Nr. 5 a)). **Ausgang:** behoben in `ddb9b8748` und `cd06cf551`; zwei Mutationen in `9ad1540d2` rot gesehen.

**Befunde ohne Ausgang im Review.**

- N-1: behoben (`loadWorker` mit Standwahl, Zeile in §3 „Gebauter Stand“); der E2E-Lauf ist grün.
- N-2: behoben, Fälle am Weg über `execute`; Mutationen in §3 rot gesehen.
- N-3: behoben, Entscheidung Nr. 1 nennt `AssignmentRevisionTest` als Träger.
- N-4: behoben, der Tag steht nicht mehr in `BasiskompositionTest`.
- N-5: behoben, CO-008 R-47 nennt `ProcessKernel.kt` und `ProcessCommandStep.kt`.
- N-6: entschieden durch den Architect, §3 Entscheidung Nr. 5; die Instanz ohne Ereignisgrundlage folgt Nr. 4 g).
- V-5: behoben (Rot 1 oben ist die Nachkorrektur).
- V-6: behoben, Kopf mit `SPEC-341`, keine Zelle „zu bauen“.
- V-7: behoben, `docs/user/regelpakete.md` nennt die Abweisung ohne Kandidaten-Handler.
- V-8: ohne Handlung, wie S-4 im Code-Review: Signaturstand und `JavaCallersTest` führen `lock`, die Spezifikation legt
  es fest.

Die Mutationen der Fallback-Probe (Tabelle in §3 unter der Probe) sind an PostgreSQL nicht gesehen. Die vier
Eigenschaften halten Fälle in `make test` mit gesehener Mutation: „Abweisung von N fällt auf O zurück“ (Rückgriff,
Grund `OWN_ADVANTAGE_FALLBACK`), „abgewiesene Vorbereitung schreibt nichts …“ und „die Identitaet der Person eines
ausloesenden Urhebers erhaelt keine Rolle, auch bei bestehender Zuweisung“ (`AssignmentGateTest`).

**Risiken aus §6.**

1. Konflikte der Objektsperre unter Last: *weiter offen*, kein Wert beobachtet; die Durchstiche laufen ohne Last.
   Träger ist [slice-552](../open/slice-552-konflikte-der-objektsperre-am-prozessbefehl-messen.md) mit der Messung
   und der Entscheidung über eine Grenze.
2. `PROVENANCE_MISSING` für Profile mit Eigenänderungen, wenn slice-528 vor slice-545 landet: *weiter offen*, so
   geplant. [slice-528](../in-progress/slice-528-objektbefehle-eines-prozesses-anbinden.md) führt den Zwischenausgang in
   §1, [slice-545](../open/slice-545-eigenaenderungen-mit-positionsbelegen.md) löst ihn mit den Positionsbelegen.
3. Sicherung ohne Fall: *eingetreten* und im Slice geschlossen. Laufzeitwächter (F-4, Entscheidung Nr. 6) und
   Fehlerweg über `execute` (N-2) haben je einen Fall, der unter der Mutation rot wird.
4. Durchstiche des Entzugs erst an der Closure: *entfallen*, `ProzessRechtePostgresTest` ist im E2E-Lauf grün.
5. Doppeltes `prepare` beim Rückgriff: *entfallen*, die Fallback-Probe ist an PostgreSQL grün, F-10 im Code-Review.

**Lerneintrag.**

- *Wiederkehr, gezählt, Regel-Kandidat für die Closure von wave-004-kern:* Dreimal traf eine Änderung im Kern einen
  Fall im Quellsatz `durchstich`, den vor der Closure kein Lauf fuhr: `loadWorker` (N-1, im Review gefunden),
  `ProzessTest` (Rot 2) und der neue Fall selbst (Rot 1). Der Plan sagte „der Lauf ist der E2E-Lauf an der
  Closure“, und jede Rückgabe aus der Closure kostete einen weiteren Durchgang mit Review-Nachzug.
  `BEO-ALL/durchstich-fall-ausserhalb-des-schnitts-lehrt-alten-zustand` steht damit bei vier Belegen und ist offen.
  Vorschlag: Ein neuer oder geänderter Fall im Quellsatz `durchstich` und jeder Fall dort, der ein vom Diff
  geändertes Verhalten voraussetzt, läuft vor dem Review einmal im engsten Lauf seiner Klasse (`--tests`) gegen
  PostgreSQL aus Compose; das ersetzt den E2E-Lauf der Closure nicht.
- *Klasse von F-1, in beiden Richtungen:* Der Wechsel des Doubles nahm dem Weg über `execute` die Fehlerfälle (N-2);
  gezählt in `BEO-ALL/wechsel-des-doubles-nimmt-zweigen-den-fall`, offen.

**Beobachtungs-Register.** `evidence/slice-543.md` angelegt in:

- `BEO-ALL/durchstich-fall-ausserhalb-des-schnitts-lehrt-alten-zustand` (N-1, Rot 2), offen, 4 Belege;
- `BEO-ALL/korrektur-erzeugt-neue-luecke` (F-4 mit N-6, V-5 mit Rot 1), verkörpert;
- `BEO-ALL/test-belegt-nicht-was-sein-name-sagt` (V-5), verkörpert;
- `BEO-ALL/wechsel-des-doubles-nimmt-zweigen-den-fall` (N-2), offen, 2 Belege;
- `BEO-ALL/generierte-methoden-verlieren-binaersignatur` (F-5), offen, 2 Belege;
- `BEO-ALL/tragende-stelle-ohne-fall` (F-4, Entscheidung Nr. 6), verkörpert;
- `BEO-ALL/dod-sagt-ungebautes-zu` (F-3, V-2), verkörpert;
- `BEO-ALL/plan-tabelle-neben-dem-code` (V-4, V-6, N-5), verkörpert;
- `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` (N-4), verkörpert;
- `BEO-ALL/kotlin-zeile-ueber-120-zeichen` (F-7), verkörpert.

Es gibt keine neue Klasse, und kein Eintrag erreicht mit diesem Slice genau 3×.

**Folge-Slices.** [slice-552](../open/slice-552-konflikte-der-objektsperre-am-prozessbefehl-messen.md) (Risiko 1),
neu in `open/`. Die übrigen Träger bestehen: slice-544 (Wegwechsel, CO-008 R-47), slice-545, slice-528.

**Was ging anders als geplant:** Plan-Änderung nach dem Review: Liefer-Punkt 3 ohne Tresorreferenzen, mit dem
Durchstich „Herkunft“; Sperrfolge unter der Standwahl und Abweisung ohne Kandidaten-Handler
([§3, Entscheidungen nach dem Review](#entscheidungen-des-architects-nach-dem-review-2026-12-18)). Die Closure ging
einmal an den Implementer zurück (Rot 1 und Rot 2).

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` als Risiko in §6;
`BEO-ALL/urheberregeln-oeffnen-ketten` betrifft Relationspfade und bleibt bei slice-061.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

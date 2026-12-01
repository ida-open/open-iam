# Verifikation slice-042: Ein Prozess der Anwendung weist die Rolle zu und entzieht sie — 2026-12-01

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§3 samt
„benannt statt gebaut“) und die Spezifikation, nicht gegen den Diff; das hat das Review getan.

**Gegenstand:** die Commits mit `slice-042`: Bau `a6da646` bis `b5c7d7b`, Korrekturen nach dem Review `33aa9b9`
(F-2 bis F-4, fail-closed), `7c8e4ea` (F-5 in §3, F-1 in §6) und `037dd0c` (Stempel); Code-Stand `037dd0c`, geprüft auf
`origin/main` `037dd0c` im Arbeitsbaum `open-iam-verif-042`. Eine Implementer-Datei liegt nicht vor; die Behauptung
ist die DoD selbst, die Commit-Folge und die Stempel unter `stempel/`.

**Modell:** claude-opus-5-5 · **Datum:** 2026-12-01 · Rechner open-iam-w3. Implementer lief auf w1.

**Vorbehalt:** Review und Verifikation auf derselben Maschine w3, getrennte Kontexte. Der Review-Report
[2026-12-01-slice-042.md](2026-12-01-slice-042.md) entstand auf w3 in einem anderen Kontext; dieser Lauf übernimmt
keine seiner Proben, sondern fährt jede Mutation selbst. An Plan und Code von `slice-042` hat w3 keinen Anteil; w3 hat
`slice-041` verifiziert, dessen Schranken-Double hier Frage ist (V-6).

**Eingang:**

- Slice-Plan `docs/plan/planning/in-progress/slice-042-prozess-weist-rolle-zu-und-entzieht.md` (§1, §2, §3 mit „Wahlen“,
  „Benannt statt gebaut“, „Nach dem Review ergänzt“ und „Tests“, §6); Welle `wave-010-durchstich` (§1, §3, §6);
  `slice-044` §1 und §2
- Review-Report [2026-12-01-slice-042.md](2026-12-01-slice-042.md) (F-1 bis F-9)
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) b) und f)
- `SPEC-123` a), `SPEC-124`, `SPEC-186` Nr. 4, `SPEC-225` Nr. 7 a), `SPEC-249`, `SPEC-309` Nr. 1, 3 (a bis e), 4, 5,
  `SPEC-314` Nr. 4 a) und b), `SPEC-382` Nr. 5 f), `SPEC-401` Nr. 1 bis 3, `SPEC-451` Nr. 6, `SPEC-454` Nr. 3, 7, 11,
  `SPEC-462` Nr. 2 c), `SPEC-464`, `SPEC-465` Nr. 4
- Accepted: [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md),
  [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md); erprobt (Proposed):
  [ADR-0021](../plan/adr/0021-workflow-engine.md) Nr. 1,
  [ADR-0040](../plan/adr/0040-governance-rollen-anfragen-funktionstrennung.md),
  [ADR-0053](../plan/adr/0053-genehmigungsstufen-und-vertretung.md)
- `AGENTS.md` §3 (3.1 bis 3.8)

## Urteil

**Die drei Liefer-Punkte, `make gates` und das Review sind bestätigt.** Jede tragende Stelle der Liefer-Punkte wird
unter einer eigenen Mutation rot, aus dem behaupteten Grund: Auswertung `DECIDE` (M1), `BRANCH` (M2), Anlage der
Instanz mit der Mutation (M3, M3b), alles oder nichts im Schritt (M4), Meldung an `DesiredStateParticipant` (M5),
`END_ASSIGNMENT` mit `REVOKED` (M6), Herkunftsfilter (M7, M7a), Eindeutigkeit der Instanz (M8), Wiederholung ohne
Wirkung (M9), Fortsetzen am offenen Schritt (M10), `ROLE_APPROVAL_REQUIRED` auch fail-closed (M11), `FAILED` nach den
Versuchen (M12), Audit der Abweisung (M13). Die Korrekturen F-2, F-3, F-4 und fail-closed halten (G2, G3, M7, F4a,
M11).

**Kein Befund bricht die DoD oder eine Zusage (kein HIGH, kein MEDIUM).** Zwei LOW betreffen Prüfstellen der
Korrekturen, die richtig stehen, aber ohne Fall sind: `governance` im Hash der Audit-Kette (V-1; die eigene Probe P1
zeigt, dass die Kette mit und ohne `governance` prüfbar bleibt) und das Compare-and-Set in `write`, das die Übernahme
allein trägt (V-3). Zu Frage 3 des Auftrags: Fencing über `held` und die Form des `UUID`-Literals liegen in
`make test` und damit im Gate; Mandantentrennung, Genehmigung, Herkunftsfilter und Form des Audits allein in
`make durchstich`, das kein Gate ist (V-5). Zu F-8: Der ganze Weg Regel → Prozess → Schranke →
`DesiredStateParticipant` → Keycloak läuft nirgends durchgehend; das ist Gegenstand von `slice-044` und berührt die
DoD von `slice-042` nicht (V-6).

## DoD je Punkt

| DoD-Punkt | Urteil | Beleg |
|---|---|---|
| Anlage einer zutreffenden Identität legt im Commit eine Instanz an; der Worker führt `EVALUATE_RULE`, `BRANCH`, `ASSIGN_ROLE` aus; Zuweisung `RULE` mit Relation, Audit, Outbox und gerufenem `DesiredStateParticipant` in einer Transaktion; ein Fehler hinterlässt nichts; Nachweis über `make durchstich` | bestätigt | `ProzessTest` „Anlage einer zutreffenden Identitaet …“ (Instanz `RUNNING`/`check` direkt nach der Anlage, dann `ProcessWorker`) und „ein scheiternder Teilnehmer hinterlaesst …“ grün. Rot-Belege M1, M2, M3, M3b, M4, M5. Die Instanz im Commit hält zusätzlich die Sperre gegen verschachtelte Transaktionen (M3b), und eine scheiternde Anlage hinterlässt keine Instanz (P2) — ein Fall dafür fehlt (V-8) |
| Nach einer Änderung ohne Treffer beendet `END_ASSIGNMENT` mit `REVOKED`; doppelt zugestelltes Ereignis ohne zweite Instanz, wiederholter Schritt ohne Wirkung, Fortsetzen am offenen Schritt nach Abbruch; durch Tests belegt | bestätigt | Fälle „trifft die Regel … REVOKED“, „doppelt zugestelltes Ereignis …“, „wiederholter Schritt …“, „nach einem Abbruch …“ und „END_ASSIGNMENT beendet allein eine Zuweisung RULE desselben Pakets“ grün. Rot-Belege M6, M7, M7a, M8, M9, M10. M8 und M9 werden über die eindeutigen Indizes rot (`CONFLICT`), nicht über eine Zusicherung des Falls; die Eindeutigkeit ist damit doppelt gehalten. Das Fencing einer abgelaufenen Übernahme hält `ProcessKernelTest` im Gate (F4a) |
| Rolle mit Genehmigungskennzeichen: `ROLE_APPROVAL_REQUIRED`, auditiert, ohne Zuweisung, Instanz nach den Versuchen `FAILED`; durch Test belegt | bestätigt | Fälle „eine Rolle mit Genehmigungskennzeichen …“ (acht Ereignisse `REJECTED`, `objectRef` `OBJECT` der Identität, `governance` mit Identität und Rolle), „bricht der letzte Versuch ab …“ und „ohne gesetztes Genehmigungskennzeichen …“ grün. Rot-Belege M11 (fail-open), M12, M13, G2, G3. „Auditiert“ nennt seit F-2 den Gegenstand ([LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) b): Default gesetzt, fail-closed passend) |
| `make gates` grün | bestätigt | Exit 0 auf `037dd0c`; 22 von 24 Einheiten aus Stempeln übernommen. Der erzwungene Lauf der Einheiten dieses Slice (8 Einheiten, Tabelle Sensoren) ist `PASS` mit den Hashes der Stempel aus `037dd0c` |
| Review durchgeführt, Report liegt vor, kein Self-Review | bestätigt | Report (Stand `b5c7d7b`) auf w3, Implementer w1. Korrekturen ohne Nachschau, die Welle verlangt eine zweite Runde nur bei HIGH; dieser Lauf prüft F-2 bis F-5 selbst |
| Doku-Update, falls ein öffentlicher Vertrag berührt ist | bestätigt | `harness/README.md` Zeile `make durchstich` mit [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) und [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) |
| Closure-Notiz mit Lerneintrag | offen bis Closure | §7 „Offen.“ |
| Beobachtungs-Register fortgeschrieben oder „keine Beobachtung“ | offen bis Closure | vier `BEO-ALL/*` in §8 gesichtet |
| Jedes Risiko aus §6 mit Ausgang | offen bis Closure | fünf Risiken; das zweite „eingetreten (Review F-1)“, die übrigen „bei Closure“ (V-9) |
| Drei Paarungen | offen bis Closure der Welle | — |

## Rot-Belege (bewusstes Brechen)

Jede Mutation vorübergehend, danach mit `git checkout --` und `git clean` zurückgesetzt; `git status` war nach jeder
leer. „Durchstich“ heißt `make durchstich` (`ProzessTest` 11 Fälle), „Unit“ heißt `make test` (die mutierte Einheit
läuft auf beiden JDKs, ihr Hash passt zu keinem Stempel). Zeilen nennen die Fälle, die rot wurden.

| ID | Zusage | Mutation | Sensor | Ergebnis |
|---|---|---|---|---|
| M1 | `EVALUATE_RULE` wertet `when` der Regel `DECIDE` aus | `ProcessStepEvaluation`: `val matched = false` | Durchstich | Exit 2; 9 rot, darunter „Anlage einer zutreffenden Identitaet …“ und „trifft die Regel … REVOKED“ |
| M2 | `BRANCH` folgt dem Ergebnis | `settle`: `then` und `otherwise` vertauscht | Durchstich | Exit 2; 10 rot, darunter „Anlage …“ (keine Zuweisung) |
| M3 | Instanz mit der Mutation | `ObjectComponent`: `if (false) processes?.start(` | Durchstich | Exit 2; 10 rot, darunter „Instanz im Commit der Anlage“ |
| M3b | Instanz in der Transaktion der Mutation | `ProcessKernel.start`: Einfügen in eigener `unitOfWork.execute` | Durchstich | Exit 2; 11 rot, je „verschachtelte Transaktionen gibt es nicht (SPEC-441 Nr. 2 b))“ — rot durch die Sperre, nicht durch eine Zusicherung (V-8) |
| M4 | Schritt wirkt ganz oder gar nicht | `handler.execute` in `try`/`catch (IllegalStateException)` | Durchstich | Exit 2; 1 rot: „ein scheiternder Teilnehmer hinterlaesst …“ (Zuweisung blieb) |
| M5 | Meldung an `DesiredStateParticipant` in der Transaktion | `AssignmentGate.changed`: Aufruf von `desiredState.changed` entfernt | Durchstich | Exit 2; 4 rot, darunter „Anlage …“ (`orders` 0 statt 1) |
| M6 | `END_ASSIGNMENT` beendet mit `REVOKED` | `end`: sofort `NO_EFFECT` | Durchstich | Exit 2; 1 rot: „trifft die Regel … REVOKED“ (`[ACTIVE, null]`) |
| M7 | allein `RULE` (F-3, `SPEC-401` Nr. 1 b)) | beide `takeIf` in `end` entfernt | Durchstich | Exit 2; 1 rot: „END_ASSIGNMENT beendet allein …“ — „DIRECT null bleibt“ |
| M7a | allein dasselbe Paket | nur `takeIf` auf `origin_package_id` entfernt | Durchstich | Exit 2; 1 rot: „RULE zugang bleibt“ |
| M8 | je Ereignis eine Instanz | `instanceId` zufällig statt aus Mandant, Definition, Ereignis | Durchstich | Exit 2; 1 rot: „doppelt zugestelltes Ereignis …“ (`TransactionFailed: CONFLICT` am eindeutigen Index) |
| M9 | wiederholter Schritt ohne Wirkung | `assign`: Prüfung auf bestehende Zuweisung (`NO_EFFECT`) entfernt | Durchstich | Exit 2; 1 rot: „wiederholter Schritt …“ (`CONFLICT` an `live_key`) |
| M10 | Fortsetzen am offenen Schritt | `claim`: nach einem Versuch zurück auf den ersten Schritt | Durchstich | Exit 2; 3 rot, darunter „nach einem Abbruch …“ — „ohne erneute Auswertung“ |
| M11 | Genehmigungskennzeichen fail-closed | `!= Bool(false)` durch `== Bool(true)` | Durchstich | Exit 2; 1 rot: „ohne gesetztes Genehmigungskennzeichen weist die Schranke ab“ (im Review noch grün, F-6) |
| M12 | `FAILED` nach den Versuchen | `fail`: `exhausted = false` | Durchstich | Exit 2; 1 rot: „eine Rolle mit Genehmigungskennzeichen …“ (`RUNNING` statt `FAILED`) |
| M13 | Abweisung auditiert | `fail`: Ereignis der `CommandRejected` nicht angefügt | Durchstich | Exit 2; 3 rot (Zahl der `REJECTED` 0) |
| G1 | `governance` im Hash (F-2) | `ChainedAuditWriter.governance` liefert stets `emptyMap()` | Durchstich | **Exit 0, 11/11 grün** (V-1); die Probe P1 zeigt, dass die Ereignisse mit `governance` ohne das Feld nicht prüfbar sind |
| G2 | `governance` in `blf_audit` (F-2) | Spalte `governance` mit `null` geschrieben | Durchstich | Exit 2; 1 rot: „begünstigte Identität und Rolle“ |
| G3 | `objectRef` `OBJECT` der Identität (F-2, `SPEC-314` Nr. 4 a)) | zurück auf `ROLE_ASSIGNMENT` mit leerer Kennung | Durchstich | Exit 2; 1 rot: „begünstigte Identität und Rolle“ |
| F4a | Fencing über `leaseVersion` in `held` (F-4) | Vergleich der `leaseVersion` entfernt | Unit | Exit 2; `ProcessKernelTest` „eine abgelaufene Uebernahme fuehrt keinen Schritt aus …“ rot auf JDK 21 und 25 |
| F4b | Compare-and-Set in `write` | erwarteter Datensatz leer | Unit | **Exit 0**, `blf-process` beide JDKs `PASS` (V-3) |
| F4bd | dieselbe | wie F4b | Durchstich | **Exit 0, 11/11 grün** (V-3) |
| T1 | Mandantentrennung des Aufrufs | `runDue(Tenant)` läuft über alle Mandanten | Durchstich | Exit 2; 1 rot: „der Aufruf fuer einen Mandanten fuehrt keine Instanz eines anderen aus“ |
| U1 | Form eines `UUID`-Attributs beim Schreiben | `UUID_FORM` in `ObjectComponent` nicht geprüft | Unit | **Exit 0**, `blf-engine` und `blf-policy` `PASS` (V-4) |
| U2 | Form des `UUID`-Literals im Paket | Prüfung in `RulePackage` entfernt | Unit | Exit 2; `RulePackageReaderTest` „Verstoesse in einer Prozessdefinition tragen processDefinition“ rot auf JDK 21 und 25 |

Grün blieben G1, F4b, F4bd und U1; jede ist unten als Befund geführt.

## Eigene Proben

Probe-Fälle vorübergehend als `VerifProbeTest` im Quellsatz `durchstich` angelegt, mit `make durchstich` gefahren
(Ausgabe über `println`), danach gelöscht.

| Probe | Aufbau | Ergebnis auf `037dd0c` |
|---|---|---|
| P1 | Zwei Mandanten: Zuweisen und Entziehen; Abweisung `ROLE_APPROVAL_REQUIRED` in drei Versuchen. Kette aus `blf_audit` gelesen, `governance` aus der Spalte (`Schlüssel=Wert` je Zeile) zurückgebildet, jeden `eventHash` neu gerechnet | je 6 Ereignisse, 0 Abweichungen; mit `governance` 2 bzw. 3 Ereignisse. Ohne `governance` gerechnet weichen genau diese 2 bzw. 3 ab — das Feld geht ein. Die Ereignisse ohne `governance` (Paket, Objekt) rechnen gleich wie vor `33aa9b9`: `content` lässt den Schlüssel bei leerem Feld weg, und `DurchstichTest` und `NeuberechnungTest` prüfen ihre Ketten mit dem neuen Code grün |
| P2 | Anlage einer zutreffenden Identität mit einem `MutationParticipant`, der scheitert | `IllegalStateException`; 0 Instanzen, 0 Identitäten — die Instanz fällt mit der Mutation |

## Befunde

| ID | Schwere | Befund | Quelle | Pfad | Fehlerbild |
|---|---|---|---|---|---|
| V-1 | LOW | `governance` geht seit F-2 in den Hash der Audit-Kette ein, aber kein Fall prüft das: Ohne das Feld im Hash bleiben `make test` und `make durchstich` grün (G1). `SecurityTest` prüft den Hash allein für `rulePackageId`/`rulePackageVersion`, die Ketten-Leser von `DurchstichTest` und `NeuberechnungTest` lesen die Spalte nicht, und `ProzessTest` prüft keine Kette. Die Probe P1 zeigt, dass die Kette aus der Datenbank prüfbar bleibt und alte Ereignisse ohne `governance` unverändert rechnen. | `SPEC-123`, `SPEC-249`; `SPEC-314` Nr. 4 b) | `blf/core/blf-security/src/main/kotlin/io/github/pt9912/openiam/blf/security/ChainedAuditWriter.kt` · `if (draft.governance.isEmpty()) emptyMap() else mapOf("governance" to draft.governance)` (Z. 59) | Hash-relevantes Feld ohne Fall |
| V-2 | INFO | `blf_audit.governance` hält das Feld als Text `Schlüssel=Wert` je Zeile; zurückbilden lässt es sich nur für flache Werte ohne Zeilenumbruch und ohne `=` im Schlüssel. `SPEC-314` Nr. 4 b) führt geschachtelte Felder (`approver`, `before`, `after`); eine Prüfoperation (`SPEC-222`) gibt es noch nicht. Für den Weg (Kennungen) trägt die Form (P1). | `SPEC-314` Nr. 4 b) | `blf/adapters/driven/blf-persistence-postgresql/src/main/kotlin/io/github/pt9912/openiam/blf/persistence/postgresql/PostgresStores.kt` · `it.setString(20, draft.governance…` (Z. 242) | Speicherform trägt nur den Weg |
| V-3 | LOW | Das Compare-and-Set auf `leaseVersion` in `write` hat keinen Fall (F4b, F4bd grün). In Schritt und Fehlschlag hält `held` unter `EXCLUSIVE` dasselbe, und das ist geprüft (F4a); in `claim` ist es nach §3 („Die Übernahme liest … ohne `EXCLUSIVE`; das Compare-and-Set auf `leaseVersion` hält sie“) die einzige Sicherung. Fehlt es, übernehmen zwei Replikate dieselbe Instanz mit derselben `leaseVersion`; die Zeilensperre und das Neulesen von `current_step` verhindern eine doppelte Wirkung desselben Schritts, `stepAttempts` zählt aber einen Versuch zu wenig. Die Korrektur zu F-4 hält für `held`, nicht für die Übernahme. | `SPEC-454` Nr. 3 c) und Nr. 11; Plan §3 „Nach dem Review ergänzt“ | `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessKernel.kt` · `Record(mapOf("lease_version" to TypedValue.Integer(current.leaseVersion))),` (Z. 300) | Compare-and-Set ohne Negativtest (drittes Auftreten nach slice-041 F-4 und Review F-4) |
| V-4 | INFO | Die Form eines Attributs vom Typ `UUID` beim Schreiben (`UUID_FORM`) hat keinen Fall (U1 grün). Der Weg deklariert kein solches Attribut (`department` ist `TEXT`); die Form der Felder der Befehle hält das Literal im Paket (U2, Gate) und `$id`. | Plan §3 Tabelle `blf-api` (`AttributeType.UUID`) | `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ObjectComponent.kt` · `AttributeType.UUID -> value is TypedValue.Text && UUID_FORM.matches(value.value)` (Z. 204) | Formprüfung ohne Fall, ohne Nutzer auf dem Weg |
| V-5 | INFO | Antwort auf Frage 3 (F-6): Im Gate (`make test`) liegen das Fencing in `held` (F4a, `ProcessKernelTest`), die Form des `UUID`-Literals (U2), Lesen und Abweisen der Definitionen. Allein in `make durchstich` liegen Mandantentrennung des Aufrufs (T1), Genehmigung samt fail-closed (M11), Herkunftsfilter (M7, M7a), Form des Audits (G2, G3) und jeder Liefer-Punkt der DoD; `open-iam-access` hat keinen Unit-Test und keinen Stempel. Ohne Fall: `governance` im Hash (V-1), Compare-and-Set in `write` (V-3), `UUID`-Attribut (V-4). Die DoD verlangt für Punkt 1 ausdrücklich `make durchstich`, für 2 und 3 Tests; ein Gate verlangt sie nicht. | `harness/README.md` §Sensors; DoD §2 | `repo.mk` · `durchstich` (KEIN Gate) | Prüfling außerhalb der Gate-Kette (Stand, viertes Auftreten) |
| V-6 | INFO | Zu F-8: `make durchstich-keycloak` 5/5 grün. Der Weg Regel → Prozess → Schranke → `DesiredStateParticipant` → Keycloak läuft nirgends durchgehend: `ProzessTest` endet am Auftrag (gezählt, das Ziel `unused` wirft bei Aufruf), `KeycloakDurchstichTest` beginnt mit dem Double an `desiredState.changed`. Die Naht ist der Auftrag in `iam_provisioning_order`, beide Seiten prüfen ihn. Die DoD von `slice-042` verlangt allein den gerufenen Teilnehmer; den ganzen Weg trägt die DoD von `slice-044`. Hinweis dorthin: Das Double legt die Rolle ohne `approval_required` an; über die Schranke wiese sie fail-closed ab. | wave-010-durchstich §3; `slice-044` §2; `SPEC-309` Nr. 3 | `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/KeycloakDurchstichTest.kt` · `INSERT INTO obj_role (tenant_id, id, version, name)` (Z. 113) | Double überdauert den echten Weg (benannt, Folge-Slice vorhanden) |
| V-7 | INFO | Plan §3 nennt in der Tabelle des Laufs die Module der Korrektur `33aa9b9` nicht: `blf-security` (`governance` im Hash), `blf-persistence-postgresql` (Spalte `governance`) und den neuen `ProcessKernelTest`; §3 „Nach dem Review ergänzt“ nennt allein den Inhalt von `governance`. Die Tabelle des Planners nennt `tools/repo/durchstich.sh` als `update`; das Skript ist unverändert. | Plan §3 Tabellen | `docs/plan/planning/in-progress/slice-042-prozess-weist-rolle-zu-und-entzieht.md` · „Schema der Referenzanwendung, `tools/repo/durchstich.sh`“ | Plan-Tabelle hinter bzw. vor dem Code |
| V-8 | INFO | „Instanz im Commit der Anlage“ prüft der Fall allein darüber, dass die Instanz direkt nach der Anlage besteht; dass sie mit einer scheiternden Mutation fällt, prüft kein Fall. Gehalten ist es durch die Konstruktion (`start` nimmt die Transaktion der Mutation, eine eigene scheitert an der Sperre gegen verschachtelte Transaktionen, M3b) und belegt durch P2. | `SPEC-454` Nr. 7, `SPEC-492` Nr. 3 | `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/ProzessTest.kt` · `"Instanz im Commit der Anlage"` | Atomarität durch Konstruktion, ohne Fall |
| V-9 | INFO | F-1 (Zuweisung bleibt nach einem Fehlversuch, obwohl die Regel nicht mehr zutrifft) steht in §6 als eingetreten, „Folge entscheidet die Closure“; F-7 (Spezifikationslücken ohne Ort in `spec/`) ist offen. Beides bricht die DoD nicht: Punkt 2 sagt den Entzug nach einer Änderung zu, und der Fall belegt ihn. Den dritten Closure-Punkt der Welle berühren beide. Nicht selbst geprobt; das Review hat F-1 gegen PostgreSQL reproduziert. | wave-010-durchstich §1, §3; `SPEC-462` Nr. 2 c) | Plan §6, zweites Risiko | Benannte Spezifikationslücke, Ausgang offen |

Zu F-5 des Reviews: Die fünf Punkte (a) bis (e) stehen jetzt in §3 „Nach dem Review ergänzt“, zusätzlich `governance`
ohne `transition`. Die Gegenprobe gegen `SPEC-309` Nr. 3 und 5, `SPEC-382` Nr. 5 f), `SPEC-401` Nr. 1 bis 3,
`SPEC-124`, `SPEC-314` Nr. 4 und `SPEC-465` Nr. 4 fand keine weitere ungenannte Auslassung; neu ist allein die
Speicherform aus V-2, die die Spezifikation nicht festlegt.

## Plan gegen Code

| Plan §3 (Tabelle des Laufs) | Code | Stand |
|---|---|---|
| `blf-api`: `AttributeType.UUID`, `PROCESS_DEFINITION_INVALID`, `TriggerEvent`, `ProcessStarter`, `StepEvaluation`, `StepRef`, `StepInputs`, `ProcessCommandContext`, `ProcessCommandHandler`, `CommandResult`, `CommandRejected` | `Process.kt`, `Catalog.kt`, `Errors.kt`; dazu `AuditEventDraft.governance` in `Audit.kt` | konform; `CommandRejected` und `governance` in §3 benannt |
| `blf-model`: `DECIDE`, `$id`, Literal `UUID`, `processes` mit `EVALUATE_RULE`, `BRANCH`, `APPLY_COMMAND` | `RulePackage.kt` mit `COMMANDS`, `UUID_FORM`, Sprüngen nur vorwärts | konform; `COMMANDS` statt `fields[]` benannt |
| `blf-rules`, `blf-catalog`: Typprüfung, `PROCESS_DEFINITION_INVALID` | `RuleChecker.kt`, `RulePackageCatalog.kt` | konform |
| `blf-engine`: `StepEvaluation`, `ProcessStarter` nach der Outbox, Neuberechnung allein `SET_CALCULATED_ATTRIBUTE` | `ProcessStepEvaluation.kt`, `ObjectComponent.kt`, `RecalculationRunner.kt`, `RuleStands.kt`, `Evaluator.kt` (`$id`) | konform |
| `blf-process` neu: Anlage, `BackgroundWorkPort` `PROCESS_STEP` mit Lease, Versuchen, Backoff; Worker in `adapter.driving` | `ProcessKernel.kt`, `adapter/driving/ProcessWorker.kt`, `ProcessKernelTest.kt` | konform; eine Transaktion je Schritt, `BRANCH` in derselben, Kennungen wie gewählt (V-3) |
| `open-iam-access` neu: Schranke mit `ASSIGN_ROLE` und `END_ASSIGNMENT` | `AssignmentGate.kt`: Reihenfolge Identität, Rolle, Genehmigung, bestehende Zuweisung; Beenden allein `RULE` desselben Pakets | konform mit `SPEC-309` Nr. 3 b) bis e) und Nr. 5 im benannten Umfang |
| Referenzanwendung: Komposition, Paket 1.1.0, Schema, Test | `Basiskomposition.kt`, `anzeigename-1.1.0.json` (Muster `SPEC-464` mit Entzug), `durchstich.sql` (Tabellen, Indizes mit `tenant_id` vorn, Spalte `governance`), `ProzessTest.kt` | konform |
| `harness/README.md`: Bindung von `make durchstich` | Zeile mit [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) und [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog), weiter „kein Gate“ | konform |
| Benannt statt gebaut | keines der genannten Teile gebaut: kein `assignmentRevision`, `identityKinds`, `SCHEDULED`, `validTo`, Funktionstrennung, `MutationGuard`, `CommandLedger`, Warteschritte, Activities, `processAborts`, Audit bei `FAILED` | konform |

Gebaut und nicht in der Tabelle des Laufs: die Module aus `33aa9b9` (V-7). Weggelassen und nicht in §3: nichts
gefunden außer der Form aus V-2.

## Entscheidungs-Konformität

| Entscheidung bzw. Regel | Ergebnis |
|---|---|
| Accepted [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md) | gehalten: `ProcessStarter`, `StepEvaluation`, `ProcessCommandHandler`, `CommandRejected` im Port-Modul `blf-api`; `blf-process` hängt nicht von `blf-rules` oder `blf-engine` ab |
| Accepted [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) | gehalten: `architecture-check` in `make gates` `gesamt: 0 Befund(e)`, `architecture-fixtures` 19 Beispiele wie erwartet; neue Kanten allein in der Komposition |
| Accepted [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) | gehalten: Stempel in eigenem Commit `037dd0c` nach `make gates`; der erzwungene Lauf bestätigt die Hashes (Sensoren) |
| Proposed [ADR-0021](../plan/adr/0021-workflow-engine.md) Nr. 1 | erprobt: ohne Prozess-Adapter führt der Worker des Kerns die Instanzen aus, Anlage im Commit der Mutation (M3, M3b, P2); `blf-process` ohne Engine-Abhängigkeit |
| Proposed [ADR-0040](../plan/adr/0040-governance-rollen-anfragen-funktionstrennung.md), [ADR-0053](../plan/adr/0053-genehmigungsstufen-und-vertretung.md) | erprobt im Umfang der Schranke: Genehmigungskennzeichen gilt auch für `RULE` (`SPEC-309` Nr. 3 d)), fail-closed bei fehlendem Wert; Anfragen, Stufen und Funktionstrennung sind Out-of-Scope (§1) |
| `AGENTS.md` §3.1 gepinnte Werkzeuge | nicht berührt: kein Skript und kein Werkzeug neu; `environment-check` 5/5 und 27/27 grün |
| §3.2 Suppression | gehalten: kein `@Suppress`/`@SuppressWarnings` im Diff `188f98a..037dd0c` |
| §3.3 `git mv` | nicht berührt: kein Move |
| §3.4 Sicht, Decken-Regel | nicht berührt: `spec/` unverändert |
| §3.5 Accepted-ADRs | gehalten: `docs/plan/adr/` unverändert |
| §3.6 Gates | gehalten: keine Schwelle, keine Gate-Konfiguration geändert |
| §3.7 Kommentare | gehalten in den gelesenen Dateien, auch den Korrekturen: Zusage, Grenze und Kopplung im Indikativ |
| §3.8 Stempel | gehalten: 8 Einheiten des Slice erzwungen gelaufen, `PASS`, Hashes gleich den Stempeln aus `037dd0c` |
| Commit-Nachrichten | gehalten, von Hand geprüft: jeder der neun Commits nennt `slice-042` und eine `LH-*`- bzw. `ADR-*`-Kennung, keine `SPEC-*`/`ARC-*` |

## Sensoren

Alle Läufe im Arbeitsbaum `open-iam-verif-042` auf `037dd0c`, Docker lokal.

| Befehl | Exit | Maßgebliche Ausgabe |
|---|---|---|
| `make gates` (sauber) | 0 | `environment-check: grün` 5/5 und 27/27; `baseline-verify: v7.0.0 OK — 55 Dateien`; `d-check: 372 Datei(en) geprüft, 0 Befund(e)`; `stempel: 22 von 24 stempelbaren Einheiten uebernommen`, Stichprobe `test-blf-model-jdk21` und `test-blf-rules-jdk21` `PASS`; `compose-pin-check: 8 Image-Zeile(n)`; `gesamt: 0 Befund(e)`; `architecture-fixtures: 19 Beispiele …`; `stempel-check: Selbstprobe und Stempel gueltig` |
| `make durchstich` (sauber) | 0 | `DurchstichTest` 7/7, `NeuberechnungTest` 10/10, `ProvisionierungsspeicherTest` 3/3, `ProzessTest` 11/11 |
| `make durchstich-keycloak` (sauber) | 0 | Container `postgres` und `keycloak` `Healthy`; `KeycloakDurchstichTest` 5/5; kein `client_secret` im Log |
| `make test STICHPROBE=` 8 Einheiten (`blf-process` beide JDKs, `blf-security` beide, `blf-engine`, `blf-persistence-postgresql`, `blf-api` je JDK 21, `blf-rules` JDK 25) | 0 | alle 8 `stichprobe PASS`, Hashes gleich den Stempeln aus `037dd0c` |
| Mutationen M1 bis M13, M3b, M7a, G1 bis G3, F4a, F4b, F4bd, T1, U1, U2 | siehe Tabelle | Tabelle Rot-Belege |
| `make durchstich` mit Proben P1, P2 | 0 | Tabelle Eigene Proben |
| `make docs-check` mit diesem Bericht | 0 | `d-check: 373 Datei(en) geprüft, 0 Befund(e)` |
| `make gates` mit diesem Bericht, Mutationen und Proben zurückgesetzt | 0 | `d-check: 373 Datei(en) geprüft, 0 Befund(e)`; `stempel: 22 von 24 … uebernommen`, Stichprobe `PASS`; `stempel-check: Selbstprobe und Stempel gueltig`; `gesamt: 0 Befund(e)` |

## Nicht geprüft

- Zwei Worker bzw. Replikate gleichzeitig gegen dieselbe Datenbank; das Fencing ist mit abgelaufener Lease in einem
  Worker geprüft (F4a), die Übernahme ohne Compare-and-Set nur als Mutation ohne Fall (V-3).
- Die spiegelbildliche Form von F-1 (fehlende Zuweisung bei zutreffender Regel).
- `make durchstich` und `make durchstich-keycloak` auf JDK 25; beide Targets laufen allein auf der Standard-JDK.
- `make doc-commits`; die Kennungen der Commits sind von Hand geprüft.

## Übergabe

An den Planner: Kein Befund verlangt vor der Closure einen Ausgang nach der DoD. V-1 und V-3 sind Fälle, die die
Korrekturen F-2 und F-4 vervollständigen; ob sie in diesem Slice oder einem Folge-Slice entstehen, entscheidet die
Closure („Framework vor Perfektion“). V-3 ist das dritte Auftreten von „Compare-and-Set ohne Negativtest“, V-5 das
vierte von „Prüfling außerhalb der Gate-Kette“; beide gehören in den Steering-Loop der Closure-Notiz. V-6 geht als
Hinweis an `slice-044`, V-9 an den dritten Closure-Punkt der Welle. Die Closure-Pflichten in §2 sind offen bis
Closure.

**Nach dem Schreiben dieses Berichts:** `make docs-check` und `make gates` je Exit 0 auf `037dd0c` plus diesem
Bericht; Mutationen und Proben zurückgesetzt, `git status` zeigt allein diesen Bericht.

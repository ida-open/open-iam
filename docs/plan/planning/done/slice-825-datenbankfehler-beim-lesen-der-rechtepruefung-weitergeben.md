# Slice slice-825: Datenbankfehler beim Lesen der Rechteprüfung weitergeben

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md). Ihr Ziel in §1 nennt die ausgelieferte Policy als Teil des Kerns;
Wächter, Vorschau und Autorisierungsschritt entstanden dort. Die Welle ist offen und schließt mit einem gemeinsamen
Stand des Kerns, zu dem diese Korrektur gehört.

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[LH-QA-14](../../../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler)

**Berührte Spec-Stellen:** `SPEC-388` Nr. 1 a) und Nr. 7 e) · `SPEC-441` Nr. 2 a), d), e) und h) (5) ·
`SPEC-382` Nr. 1 b) · `SPEC-004` h) · `SPEC-401` Nr. 3 e) · `SPEC-461` Nr. 6 (geändert: `TransactionFailed` beim
Auflösen eines Pfads) · `SPEC-446` Nr. 5, `SPEC-301` Nr. 5 b), `SPEC-125` g) (8) und `SPEC-984` Nr. 1 a)
(klargestellt: Fehler der Datenhaltung am Modulverzeichnis). Die übrigen Texte baut der Slice und ändert sie nicht.

**Verantwortlich:** pt9912, Zweig `slice-825`.

**Autor:** Claude (Planner). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Scheitert ein Lesen der Rechteprüfung am Konflikt der Transaktion oder am Verlust der Verbindung, erreicht
das den Anwendungsfall als `TransactionFailed`. Er wiederholt beim Konflikt und endet sonst mit
`PERSISTENCE_UNAVAILABLE`, statt die Handlung mit `POLICY_UNAVAILABLE` abzuweisen.

**Ist, gelesen am 2027-01-01** (V-1 und V-2 im [Review zu slice-574](../../../reviews/2027-01-01-slice-574-review.md),
dort mit Proben; bestätigt in der [Verifikation](../../../reviews/2027-01-01-slice-574-verifikation.md)): Die Speicher
von `blf-persistence-postgresql` werfen den SQL-Fehler roh. Erst `PostgresUnitOfWork.execute` stuft ihn ein. Auf dem
Weg dorthin fängt ihn der Kern:

- **V-1:** `ModelRightsChangeGuard.check` macht daraus `Reject(POLICY_UNAVAILABLE)`, auch wenn er aus
  `RuleGraphCalculationPreview.preview` kommt. Die Vorschau meldet ihn nach der ersten Rechnung als
  `PreviewUnavailable`.
- **V-2:** `DefaultAuthorizationStep.authorize` macht daraus `POLICY_UNAVAILABLE`, beim Bilden der Sicht und in der
  Policy.

Beide Wege weisen ab; eine unzulässige Erlaubnis entsteht nicht. Abgewiesen wird eine zulässige Handlung, die eine
Wiederholung ausgeführt hätte.

**Ausdrücklich NICHT in diesem Slice:**

- Die Spezifikation außer `SPEC-461` Nr. 6 und der Klarstellung in `SPEC-446` Nr. 5, `SPEC-301` Nr. 5 b),
  `SPEC-125` g) (8) und `SPEC-984` Nr. 1 a) — sie legt die Ausgänge fest.
- `ModuleRegistry.register()` wiederholt bei `CONFLICT` nicht — der Start gehört
  [slice-835](../open/slice-835-uebernahmen-arbeitsfaeden-und-start-nach-jeder-ausnahme-beenden.md).
- Ausnahmen, die kein Fehler der Datenhaltung sind — `SPEC-388` Nr. 1 a) gibt ihnen einen anderen Ausgang.
- Ein Fehler der Datenhaltung in `withinPolicyBudget`, der weder Verbindung noch Transaktion betrifft, und der Ablauf
  der Frist (`57014`) — nach `SPEC-388` Nr. 7 e) richtig `POLICY_UNAVAILABLE`; RF-5 hält das fest.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Wächter und Vorschau (V-1):** Ein Fehler der Datenhaltung beim Lesen verlässt `check` und `preview` als
      `TransactionFailed` mit der Art nach `SPEC-441` Nr. 2 h) (5) (RF-1 bis RF-3).
- [x] **Entscheidung (V-2):** Dasselbe gilt für `authorize` beim Bilden der Sicht und in der Policy. In der Frist der
      Policy bleiben die übrigen Fehler der Datenhaltung `POLICY_UNAVAILABLE` (RF-4, RF-5).
- [x] **Wirkung am Anwendungsfall:** Nach einem Konflikt läuft die Transaktion neu und die Handlung gelingt einmal;
      nach der letzten Wiederholung und bei Verbindungsverlust endet sie mit `PERSISTENCE_UNAVAILABLE` ohne Wirkung
      (RF-6, RF-7). Neuberechnung und Prozessschritt folgen demselben Ausgang (RF-8). Objektbefehl und Vorschau enden
      ebenso, wenn die Auswertung den Pfad nicht liest (RF-9).

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 wird unter ihrer Mutation rot; die Satztabelle stimmt mit dem gebauten Stand überein.
- [x] §3 führt die Zuordnung je Aufrufstelle und Art der Ausnahme nach `implement-slice` Schritt 18.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make gates` grün.
- [x] Unabhängiges Review und unabhängige Verifikation mit Berichten unter `docs/reviews/`.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben, oder §7 nennt, dass keine Beobachtung anfiel.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

**Ort, vom Architect geprüft am 2027-01-01:** Der Adapter stuft an der lesenden Operation ein. Innerhalb von
`withinPolicyBudget` bleibt roh, was `PostgresPolicyBudget` als `POLICY_UNAVAILABLE` meldet; jeder andere Fehler wird
dort ebenso sofort `TransactionFailed`, auch beim Setzen des Sicherungspunkts und beim Zurücksetzen der Frist. Umfasst
sind die Lesungen, die Wächter, Vorschau und Entscheidung erreichen: Objekte und ihre Gleichheitsformen, Beziehungen,
Datensätze (`get`, `find`, `count`), Sperren der Zähler, offene Aufträge, Aktivierungen, Ursachen und Vermerke der
Neuberechnung. Schreibende Operationen bleiben unverändert. Die Fangstellen des Kerns bleiben;
`RelationExpressionReads` hält ein `TransactionFailed` des Speichers nicht mehr am Pfad fest, den `CONFLICT` einer
Relation ohne Ende weiterhin.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/adapters/driven/blf-persistence-postgresql/src/main/` (`PostgresUnitOfWork.kt` mit `JdbcTransaction`, `PostgresPolicyBudget.kt`, `ModuleOriginProof.kt`; die lesenden Operationen der Speicher für Objekte, Beziehungen, Datensätze, Zähler und Neuberechnung) | update | Einstufung an der Lesung; die Frist der Policy behält ihre Ausgänge |
| `blf/core/blf-policy/src/main/` (`ModelRightsChangeGuard.kt`), `blf/core/blf-engine/src/main/` (`RuleGraphCalculationPreview.kt`), `blf/core/blf-security/src/main/` (`DefaultAuthorizationStep.kt`) | read | Fangstellen |
| `blf/core/blf-engine/src/main/` (`RelationExpressionReads.kt`) | update | `TransactionFailed` des Speichers verlässt `resolve` sofort (`SPEC-461` Nr. 6) |
| `blf/core/blf-engine/src/main/` (`ModuleRegistry.kt`), `blf/testing/blf-testing/src/test/` (`ArchiveDeletionReplayTest`, `ModuleRegistryTest`) | update | RF-10: `requireReplayBinding` gibt `TransactionFailed` in der Transaktion des Eintrags weiter und wiederholt davor selbst |
| `PostgresInstallationManifestStore.kt`, `MemoryInstallationManifestStore.kt` | update | RF-10 a), b): `readComplete` gibt `TransactionFailed` weiter; PostgreSQL stuft auch die Prüfung der Tabellen an der Sperre ein |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/` (`ModulverzeichnisLesefehlerIntegrationTest`, `Lesefehlerquelle`) | create | RF-10 a) am Server |
| `blf/core/blf-engine/src/test/` (`ProcessCommandReadFailureTest.kt`), `iam/application/open-iam-access/src/test/` (`AssignmentGateTest`) | create, update | RF-8 an den ausgelieferten Befehlen des Prozesses (V-1) |
| `blf/core/blf-security/src/main/` (`PseudonymWriteForms.kt`) | update | Kommentar zum SQL-Fehler am `RecordStore` |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/` (`RechtepruefungLesefehlerIntegrationTest`), `src/test/` (`PostgresReadFailureTest`) | create | RF-1 bis RF-5 am Adapter |
| `blf/adapters/driven/blf-persistence-postgresql/src/test/` (`PostgresAbortedTransactionTest`, `PostgresPolicyBudgetTest`) | update | Ausgang der Frist ist `TransactionFailed`; Vorrang des ersten Fehlers beim Zurückrollen |
| `blf/core/blf-policy/src/test/` (`GuardReadFailureTest` neu, `PseudonymOwnAdvantageTest`), `blf/core/blf-security/src/test/` (`SecurityTest`), `blf/testing/blf-testing/src/test/` (`PendingValueRightsTest`) | update | RF-1 bis RF-4 am Kern, RF-9 b) |
| `blf/core/blf-engine/src/test/` (`UnreadPathFailureTest`) | create | RF-9 a) und c) am Objektport mit Validierungen |
| `blf/testing/blf-testing/src/test/` (`RightsReadFailureTest`, `RightsReadFailureWorld`) | create | RF-6 bis RF-8 mit ausgeliefertem Wächter, Vorschau und Autorisierungsschritt; `blf-engine` und `blf-process` binden `blf-policy` in Tests nicht |
| `spec/specification.md` | update | `SPEC-461` Nr. 6, mit diesem Planstand eingetragen; Klarstellung zum Modulverzeichnis in eigenem Commit; Historie |
| `harness/README.md`, `harness/sensors/` | update | Zeilen der geänderten Targets |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix neu erzeugt; Stempel, die die Läufe schreiben |

**Zustandsraum:** Ort der Lesung mal Art des Fehlers. Arten: Konflikt (`40P01`), Verbindungsverlust (`08006`), anderer
Fehler der Datenhaltung (`42883`), Ablauf der Frist (`57014`, allein in `withinPolicyBudget`). Jede Zelle hat zwei
Hälften: Integration belegt, womit die Lesung des Adapters endet, Unit, dass der Kern es weiterreicht.

| Zelle | Aufbau | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| RF-1 | Wächter, Lesung der Rollen und Sperre der Zähler; `40P01`, `08006`, `42883` | `TransactionFailed` mit `CONFLICT`, `UNAVAILABLE`, `UNAVAILABLE`; kein `Reject` | je Lesung: Einstufung an den Datensätzen bzw. an der Sperre der Zähler entfällt; `check` fängt `TransactionFailed` | Integration, Unit |
| RF-2 | Wächter, Lesung von Objekt, Gleichheitsformen und Beziehung über die Sicht; dieselben Arten | wie RF-1 | je Lesung: Einstufung an Objekt, Gleichheitsformen bzw. Beziehung entfällt | Integration, Unit |
| RF-3 | Vorschau, Fehler vor und nach der ersten Rechnung; dieselben Arten | wie RF-1, auch durch `check` hindurch; kein `PreviewUnavailable` | Die Vorschau meldet `TransactionFailed` nach der ersten Rechnung als `PreviewUnavailable` | Integration für die Lesungen der Neuberechnung, Unit |
| RF-4 | `authorize`, Fehler beim Bilden der Sicht und in der Policy; `40P01`, `08006` | wie RF-1; keine `BlfException` | Einstufung in der Frist der Policy entfällt; `policyAttempt` fängt `TransactionFailed` | Integration, Unit |
| RF-5 | Lesung in `withinPolicyBudget`; `57014` und `42883` | `POLICY_UNAVAILABLE`; die Transaktion liest danach weiter | Jeder Fehler der Datenhaltung in der Frist wird `TransactionFailed` | Integration |
| RF-6 | Objektbefehl; Konflikt an der Lesung des Wächters, der Vorschau und der Entscheidung, je einmal und bei jedem Versuch | einmal: zweiter Lauf gelingt, eine Version, ein Audit-Ereignis; immer: `PERSISTENCE_UNAVAILABLE` nach `TRANSACTION_MAX_ATTEMPTS` Läufen, nichts geschrieben | Konflikt als Abweisung; keine Wiederholung | Unit |
| RF-7 | Objektbefehl; Verbindungsverlust an denselben drei Stellen | `PERSISTENCE_UNAVAILABLE` nach einem Lauf, nichts geschrieben | Verbindungsverlust als `POLICY_UNAVAILABLE`; Wiederholung wie beim Konflikt | Unit |
| RF-8 | Neuberechnung und Prozessschritt; Lesung des Wächters endet mit Konflikt (einmal, immer) oder Verbindungsverlust | Konflikt einmal: Wirkung genau einmal, kein Versuch über die Übernahme hinaus; Konflikt immer und Verbindungsverlust: ein gezählter Versuch mit Backoff, keine Wirkung | Ausgang `POLICY_UNAVAILABLE` ohne Versuch; erster Konflikt zählt einen Versuch | Unit |
| RF-8, Befehle des Prozesses | Anlegen, Ersetzen und Entfernen einer Relation, Anlegen und Ändern eines Objekts, Beenden einer Zuweisung; `check` des Wächters endet mit `CONFLICT` bzw. `UNAVAILABLE` | `prepare` und `execute` enden mit derselben Ausnahme, in der Transaktion des Schritts ist nichts geschrieben | je Handler: der Lesefehler wird `POLICY_UNAVAILABLE` | Unit |
| RF-9 | Ausdruck mit zwei Pfaden, der zweite wird nicht gelesen; seine Lesung endet mit `CONFLICT` bzw. `UNAVAILABLE`; a) Objektbefehl; b) Vorschau eines Objekts mit offenem Auftrag der Neuberechnung; c) Relation ohne Ende am nicht gelesenen Pfad im Objektbefehl | a) `PERSISTENCE_UNAVAILABLE`, bei `CONFLICT` nach `TRANSACTION_MAX_ATTEMPTS` Läufen, nichts geschrieben; b) `TransactionFailed` mit der Art; c) der Befehl endet im ersten Lauf mit dem Code des gelesenen Pfads | Fehler am Pfad festgehalten (a, b); Relation ohne Ende endet sofort (c) | Unit |
| RF-10 | Wiederanwendung archivierter Löschungen; das Modulverzeichnis endet in der Transaktion des Eintrags mit `CONFLICT` (einmal, immer), mit `UNAVAILABLE` oder ist nicht lesbar (`ManifestUnreadable`) | `CONFLICT` einmal: zweiter Lauf wendet den Eintrag einmal an; immer: `PERSISTENCE_UNAVAILABLE` nach `TRANSACTION_MAX_ATTEMPTS` Läufen; `UNAVAILABLE`: derselbe Code nach einem Lauf; nicht lesbar: `PORT_NOT_CONFIGURED` nach einem Lauf; in den letzten drei Fällen nichts geschrieben | `TransactionFailed` gilt als nicht lesbares Verzeichnis; `ManifestUnreadable` geht unverändert weiter | Unit |
| RF-10 a) | `read` und `write` am Modulverzeichnis in PostgreSQL; `55P03` und `08006` an der Prüfung der Tabellen, an der Sperrtabelle, an der Zählung und an der Seite der Einträge | an jeder Stelle `TransactionFailed` mit `CONFLICT` bzw. `UNAVAILABLE` schon an der Lesung | `readComplete` meldet jede Ausnahme als `ManifestUnreadable`; Einstufung an der Prüfung der Tabellen, an der Sperrtabelle bzw. an der Zählung entfällt | Integration |
| RF-10 b) | Verzeichnis im Speicher, die Lesung der Einträge endet mit beiden Arten | dieselbe Ausnahme | `readComplete` meldet jede Ausnahme als `ManifestUnreadable` | Unit |
| RF-10 c) | `requireReplayBinding(tenantId)` vor dem ersten Eintrag; `CONFLICT` (einmal, immer), `UNAVAILABLE`, `OUTCOME_UNKNOWN`, `ManifestUnreadable` | einmal: gelingt im zweiten Lauf; immer: `PERSISTENCE_UNAVAILABLE` nach `TRANSACTION_MAX_ATTEMPTS` Läufen; die beiden anderen Arten: derselbe Code nach einem Lauf; nicht lesbar: `PORT_NOT_CONFIGURED` nach einem Lauf; je mit Ursache, nie etwas geschrieben | keine Wiederholung; Wiederholung bei jeder Art; ein Lauf zu viel | Unit |
| RF-10 d) | `deregister` und `deletionBinding()`, das Verzeichnis endet mit `CONFLICT` bzw. `UNAVAILABLE` | `IN_USE`, der Eintrag bleibt; `Unreadable` mit der Ausnahme als Ursache; je ein Lauf | `TransactionFailed` verlässt `deregister` bzw. `deletionBinding()` | Unit |

**Zuordnung je Aufrufstelle und Art der Ausnahme** (gebauter Stand). „Einstufung“ heißt `CONFLICT` bei `40001`,
`40P01` und `55P03`, sonst `UNAVAILABLE` (`SPEC-441` Nr. 2 h) (5)); der SQL-Fehler ist die Ursache, und die Transaktion
ist abgebrochen. Jede Zeile der ersten Gruppe liest über `Transaction.reading` (`PostgresUnitOfWork.kt`).

| Aufrufstelle | Art | Satz | Ausgang | Fall |
|---|---|---|---|---|
| `PostgresCounterStore.lock`, Sperre und Lesen | `SQLException` | `SPEC-388` Nr. 1 a), Nr. 7 e) | Einstufung | RF-1 |
| `PostgresRecordStore.get`, `find`, `count` | `SQLException` | wie zuvor | Einstufung | RF-1 |
| `PostgresRegisteredObjectStore.typeOf`, `find`, `page`, `pageByValue`, `equalityForms`, `valueEqualityForms` | `SQLException` | wie zuvor | Einstufung | RF-2 |
| `PostgresObjectStore.typeOf`, `find`, `page` | `SQLException` | wie zuvor | Einstufung | RF-2 |
| `PostgresRelationStore.find`, `count`, `between`, `bySource`, `byTarget` | `SQLException` | wie zuvor | Einstufung | RF-2 |
| `PostgresRecalculationStore.unfinished`, `openActivations`, `openCauses`, `findBlock`, `blocksOf` samt den Formen `portable…` | `SQLException` | wie zuvor | Einstufung | RF-3 |
| jede dieser Lesungen in `withinPolicyBudget` | `57014`, Zustand außerhalb `08`, `25`, `2D`, `3B`, `40`, `57`, kein `CONFLICT` | `SPEC-388` Nr. 7 e) | bleibt roh; die Frist meldet `POLICY_UNAVAILABLE`, die Transaktion läuft weiter | RF-5 |
| dieselbe Lesung in `withinPolicyBudget` | jeder andere Zustand | `SPEC-388` Nr. 7 e), `SPEC-382` Nr. 1 b) | Einstufung | RF-4 |
| `JdbcTransaction.withinPolicyBudget`, Sicherungspunkt und Statement-Limit | `SQLException` vor und nach dem Lesen | `SPEC-388` Nr. 7 e) | Einstufung; `57014` auch hier `POLICY_UNAVAILABLE` | RF-4 |
| `PostgresPolicyBudget.recover`, Zurückrollen scheitert | `SQLException` nach `SQLException` oder `TransactionFailed` | `SPEC-382` Nr. 1 b) | der erste Fehler gilt, das Zurückrollen ist unterdrückte Ausnahme | RF-4 |
| `PostgresPolicyBudget.recover`, Zurückrollen scheitert | `SQLException` nach jeder anderen Ausnahme | `SPEC-382` Nr. 1 b) | Einstufung des Zurückrollens | Bestand: `PostgresPolicyBudgetTest` |
| `ModuleOriginProof.publish`, Lesen des Modulverzeichnisses auf der Verbindung des Bereitstellungsschritts | `TransactionFailed` der eingestuften Lesung | keine; ohne `execute` und ohne Rechteprüfung | `SQLException` wie bisher | Bestand: `ModuleWriteIntegrationTest` |
| `ModelRightsChangeGuard.open`, `check` | `TransactionFailed` | `SPEC-388` Nr. 1 a) | unverändert | RF-1, RF-2 |
| `RuleGraphCalculationPreview.preview` | `TransactionFailed` | `SPEC-388` Nr. 1 a) | unverändert, auch nach der ersten Rechnung | RF-3 |
| `DefaultAuthorizationStep.authorize` | `TransactionFailed` | `SPEC-382` Nr. 1 b) | unverändert | RF-4 |
| `RelationExpressionReads.resolve` | `TransactionFailed` einer Lesung | `SPEC-461` Nr. 6 | verlässt `resolve` sofort | RF-9 a), b) |
| `RelationExpressionReads.resolve` | Ziel einer Relation fehlt | `SPEC-461` Nr. 6, `SPEC-441` Nr. 1 b) | `CONFLICT` am Pfad, wirkt beim Lesen des Pfads | RF-9 c) |
| `ModuleRegistry.requireReplayBinding` in der Transaktion des Eintrags | `TransactionFailed` | `SPEC-441` Nr. 2 e) | unverändert; `ArchivedObjectDeletion` wiederholt bei `CONFLICT`, sonst und am Ende `PERSISTENCE_UNAVAILABLE` | RF-10 |
| dieselbe Stelle | jede andere Ausnahme, auch `ManifestUnreadable` | `SPEC-125` g) (8) | `PORT_NOT_CONFIGURED` | RF-10 |
| `PostgresInstallationManifestStore`, Prüfung der Tabellen, Sperre und Einträge | `SQLException` | `SPEC-446` Nr. 5 | Einstufung | RF-10 a) |
| `readComplete` beider Speicher des Verzeichnisses | `TransactionFailed` | `SPEC-446` Nr. 5 | unverändert | RF-10 a), b) |
| dieselbe Stelle | jede andere Ausnahme | `SPEC-446` Nr. 5 | `ManifestUnreadable` | Bestand: `InstallationManifestContract` |
| `ModuleRegistry.requireReplayBinding` vor dem ersten Eintrag | `TransactionFailed` | `SPEC-125` g) (8), `SPEC-441` Nr. 2 e) | Wiederholung bei `CONFLICT`, sonst und am Ende `PERSISTENCE_UNAVAILABLE` | RF-10 c) |
| dieselbe Stelle | `ManifestUnreadable` | `SPEC-125` g) (8) | `PORT_NOT_CONFIGURED` | RF-10 c) |
| `ModuleRegistry.deletionBinding` | `TransactionFailed` | `SPEC-301` Nr. 5 b) | `Unreadable` mit der Ursache, kein Lauf | RF-10 d) |
| `ModuleRegistry.deregister`, Lesen | `TransactionFailed` | `SPEC-428` Nr. 8 b) | `IN_USE` | RF-10 d) |
| `ObjectProcessRelationCommands`, `ObjectProcessObjectCommands`, `AssignmentGate` | `TransactionFailed` des Wächters | `SPEC-401` Nr. 3 e) | unverändert | RF-8, Befehle des Prozesses |
| `ObjectTransactions` | `TransactionFailed` | `SPEC-441` Nr. 2 e) | Wiederholung bei `CONFLICT`, sonst und am Ende `PERSISTENCE_UNAVAILABLE` | RF-6, RF-7 |
| `RecalculationRunner.process` | `TransactionFailed` | `SPEC-004` h) | Wiederholung bei `CONFLICT`, sonst und am Ende ein gezählter Versuch | RF-8 |
| `ProcessKernel.advance` | `TransactionFailed` | `SPEC-401` Nr. 3 e) | wie zuvor | RF-8 |

Am Modulverzeichnis trennt `SPEC-125` g) (8) zwei Ausgänge. Ein Fehler der Datenhaltung bleibt an beiden reservierten
Tabellen `TransactionFailed`; er endet mit `PERSISTENCE_UNAVAILABLE`, bei `CONFLICT` nach der Wiederholung.
`PORT_NOT_CONFIGURED` gilt für ein fehlendes Modul und für ein nicht lesbares Verzeichnis (`ManifestUnreadable`).

Der Löschlauf selbst (`SPEC-301` Nr. 5) ist noch nicht gebaut; `deletionBinding()` hat im Hauptquellsatz keinen
Aufrufer. RF-10 d) belegt deshalb die Freigabe; den ausbleibenden Lauf, den Logeintrag und den Zustand des Mandanten
belegt der Slice, der den Löschlauf baut
([slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md)).

**Fangstellen von `RuntimeException` und `Exception`**, die eine eingestufte Lesung innerhalb ihrer Transaktion
erreichen, auch hinter Hilfsfunktionen, im Hauptquellsatz gelesen: Allein `requireReplayBinding` änderte den Ausgang.
`readComplete` beider Verzeichnisspeicher fing den Fehler schon vorher und gibt ihn jetzt weiter (RF-10 a), b)).
`inspect` meldet ihn als `ManifestUnreadable`; beim Austragen ist beides `IN_USE`. Die übrigen geben
`TransactionFailed` weiter oder lesen nichts aus einem eingestuften Speicher.

Lesungen, die allein schreibende oder verwaltende Wege erreichen, stuft weiter `PostgresUnitOfWork.execute` ein. Start
und Verdrahtung der Anwendung ändern sich nicht.

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-388` Nr. 1 a): `TransactionFailed` erreicht den Aufrufer nach `SPEC-441` Nr. 2 | RF-1 bis RF-3 |
| `SPEC-388` Nr. 1 a): andere Ausnahme beim Lesen ist `Reject(POLICY_UNAVAILABLE)` | Ausnahme: nicht Gegenstand (§1) |
| `SPEC-388` Nr. 7 e): Fehler außerhalb von `withinPolicyBudget` | RF-1 bis RF-3 |
| `SPEC-388` Nr. 7 e): Fehler in der Frist, Verbindung und Konflikt ausgenommen | RF-5; Ausnahme: RF-4 |
| `SPEC-382` Nr. 1 b): `TransactionFailed` auch während des Lesens | RF-4 |
| `SPEC-441` Nr. 2 d), h) (5): Einstufung | RF-1 bis RF-4 |
| `SPEC-441` Nr. 2 e): Wiederholung und Ende | RF-6, RF-7, RF-10 |
| `SPEC-125` g) (7): Wiederholung des Eintrags | RF-10 |
| `SPEC-125` g) (8), `SPEC-984` Nr. 1 a): `TransactionFailed` und nicht lesbares Verzeichnis, vor dem ersten Eintrag und in der Transaktion eines Eintrags | RF-10, RF-10 c) |
| `SPEC-446` Nr. 5: Fehler der Datenhaltung bleibt `TransactionFailed`, an beiden Tabellen, auch an der Sperre | RF-10 a), b) |
| `SPEC-446` Nr. 5: fehlende oder nicht vorgesehene Tabelle ist `ManifestUnreadable` | Bestand: `ModuleWriteIntegrationTest` |
| `SPEC-301` Nr. 5 b): kein Löschlauf nach einem `TransactionFailed` der Lesung | RF-10 d) für die Freigabe; Ausnahme: der Lauf ist nicht gebaut (slice-510) |
| `SPEC-461` Nr. 6: `TransactionFailed` beim Auflösen; Relation ohne Ende | RF-9 |
| `SPEC-004` h), `SPEC-401` Nr. 3 e): gezählter Versuch | RF-8 |
| `SPEC-401` Nr. 3 e): `TransactionFailed` eines Befehls geht unverändert weiter | RF-8, Befehle des Prozesses |
| `SPEC-441` Nr. 2 a): abgebrochene Transaktion | Bestand: `PostgresAbortedTransactionTest`; Fortsetzung nach der Frist: RF-5 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Freigabe:** Der Nutzer hat den Bau am 2027-01-01 erlaubt.

**Start** (`next` → `in-progress`), alle Bedingungen:

- [slice-568](../done/slice-568-rechte-und-pruefreaktionen-der-objektpfade-der-engine-bauen.md) (erfüllt) und
  [slice-642](../done/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md) (erfüllt)
  liegen in `done/`. Beide bauen in `blf-engine`.
- Der Architect hat den Ort der Einstufung geprüft; sein Ergebnis steht in §3 (erfüllt).
- Der Satz zu `SPEC-461` Nr. 6 ist gegengelesen und liegt auf `main` (erfüllt).
- Kein Slice in `in-progress/` nennt in §3 eine der hier geänderten Dateien.

**Bindung nach außen:** Auf diesen Slice folgt
[slice-833](../in-progress/slice-833-ausnahmen-an-den-ports-des-kerns-vollstaendig-einordnen.md), danach
[slice-774](../open/slice-774-letzten-ausgang-am-neuberechnungsauftrag-speichern.md),
[slice-837](../open/slice-837-pruefung-nach-dem-letzten-versuch.md) und
[slice-569](../open/slice-569-auswertung-tresor-und-pseudonyme-der-objektpfade-der-engine-bauen.md) in dieser
Reihenfolge. [slice-835](../open/slice-835-uebernahmen-arbeitsfaeden-und-start-nach-jeder-ausnahme-beenden.md) folgt
auf slice-833. Maßgeblich ist die [Roadmap](../in-progress/roadmap.md).

**Rückführungen:**

- `in-progress` → `next`: Die Einstufung verlangt mehr als die lesenden Operationen, etwa einen Umbau der Schreibwege
  oder einen neuen Typ an einem Port.
- `in-progress` → `open`: Der Bau zeigt, dass zwei der genannten Spec-Stellen für dieselbe Lesung Verschiedenes
  verlangen; der Architect entscheidet.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist grün, Review und Verifikation liegen vor, und die Closure-Notiz nennt
den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Einstufung an der Lesung verdeckt `PostgresPolicyBudget` den SQL-Zustand; Fehler, die `POLICY_UNAVAILABLE`
  bleiben, brächen dann die Transaktion ab. RF-5 prüft es. — **Ausgang:** entfallen; der Adapter lässt diese Fehler
  in der Frist roh, und `nach POLICY_UNAVAILABLE liest die Transaktion dieselbe Stelle` liest danach
  weiter.
- Ein Ausfall der Datenhaltung am Wächter zählt jetzt Versuche und kann einen Auftrag nach `QUARANTINED` bringen, wie
  jeder andere Ausfall der Datenhaltung (`SPEC-004` h)). — **Ausgang:** eingetreten, wie
  `SPEC-004` h) es festlegt; RF-8 hält den gezählten Versuch und den Backoff.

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

**2027-01-01** · Alle drei Liefer-Punkte sind gebaut und belegt.

Die [Verifikation](../../../reviews/2027-01-01-slice-825-verifikation.md) nennt zwei MEDIUM und ein LOW. V-1 schließen
die Fälle zu den Befehlen des Prozesses, V-3 die Korrektur zu RF-10, V-2 die Dateitabelle. Die
[Nachschau](../../../reviews/2027-01-01-slice-825-verifikation-r2.md) am Stand `8c9ffe37b` ist bestanden; ihr LOW (N-1)
ist in der Satztabelle berichtigt.

**RF-9 c):** Der Planner bestätigt den Wortlaut. Er passt zu `SPEC-461` Nr. 6: Ein nicht gelesener Pfad bleibt ohne
Wirkung, ein gelesener endet mit dem Code seines Fehlers. Er passt auch zu `SPEC-441` Nr. 1 b): Wiederholt wird erst,
wenn die Auswertung den Pfad ohne Ende liest. `UnreadPathFailureTest` belegt es mit `EVALUATION_ERROR` und genau einem
Aufruf des Prüfers.

Das [Review](../../../reviews/2027-01-01-slice-825-review.md) nennt ein MEDIUM, zwei LOW und ein INFO; MEDIUM und LOW
sind behoben, die [Nachschau](../../../reviews/2027-01-01-slice-825-review-r2.md) ist ohne Befund.

### Geliefert

- Der PostgreSQL-Adapter stuft einen Fehler der Datenhaltung an der Lesung als `TransactionFailed` ein. Wächter,
  Vorschau und Autorisierungsschritt geben ihn unverändert weiter (V-1, V-2).
- Der Objektbefehl wiederholt bei Konflikt und endet sonst mit `PERSISTENCE_UNAVAILABLE`. Neuberechnung und
  Prozessschritt wiederholen ebenso und buchen danach einen Versuch.
- In der Frist der Policy bleiben der Ablauf und jeder Fehler, der Verbindung und Transaktion nicht betrifft,
  `POLICY_UNAVAILABLE`; die Transaktion läuft weiter.
- Ein Fehler der Datenhaltung an einem Pfad, den die Auswertung nicht liest, beendet die Auflösung (`SPEC-461` Nr. 6).

### Belege

- **Gates:** `make gates` Exit 0 auf `13aabc0a5`, dem Stand mit `main` bis `6c10d2f2c` und slice-829. Danach ändern sich
  allein Stempel, Matrix und Dokumentation.
- **Verträge und Integration:** `make contract-test`, `make integration-test`, `make spec-abdeckung` und
  `make stempel-check` je Exit 0 auf demselben Stand. In der Integration sind fünf Einheiten `PASS`, drei gefahren und
  zwei übernommen. `make stempel-check` nennt keine Einheit ohne gültigen Stempel.
- **Prozessnachweis:** `make process-proof-check` Exit 0 auf `13aabc0a5` ohne Befund; `soll.tsv` bleibt unverändert.
- **Mutationen:** 38 auf `0cf775e67`, vier zu RF-10 auf `f44d03da0` und 15 auf `9704e67af` (zwölf zu RF-10 a) bis d),
  drei zu den Befehlen des Prozesses), alle rot.
- **E2E:** nicht nötig; der Diff gegen `main` enthält keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7.

### Verlauf und Lerneintrag

- **Was hat funktioniert:** Die Zuordnung je Aufrufstelle stand vor dem Code; die Fangstellen von Wächter, Vorschau und
  Entscheidung blieben unverändert.
- **Was ging anders als geplant:** Zwei Stellen außerhalb der Rechteprüfung lesen über dieselben Speicher und sahen nun
  eine andere Ausnahme. `ModuleOriginProof` fand der erste Lauf von `make integration-test`,
  `ModuleRegistry.requireReplayBinding` erst das Review (F-1).
- **Lerneintrag, neuer Sensor:** `PostgresReadFailureTest`, `GuardReadFailureTest`, `UnreadPathFailureTest` und
  `RightsReadFailureTest` halten in `make test` den Ausgang eines Lesefehlers vom Adapter bis zum Anwendungsfall;
  liegt in: `harness/sensors/test.md` `§Vertrag` · seit slice-825
- **Gelernt:** Wird eine Ausnahme früher zu einer `RuntimeException`, ändert sich jeder Fang von `RuntimeException`
  innerhalb der Transaktion. Die Suche danach umfasst alle Aufrufer der umgestellten Lesungen, nicht nur den Weg, um den
  es geht.

**Beobachtungs-Register:** wieder aufgetreten, je mit Beleg: `BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung`
(F-1) und `BEO-ALL/kommentar-beschreibt-nicht-den-code` (F-2). Beide sind verkörpert.

**Modulverzeichnis geklärt:** `SPEC-125` g) (8) und `SPEC-441` Nr. 2 e) passten beide auf einen Fehler der Datenhaltung
am Verzeichnis. Die Spezifikation trennt die Ausgänge jetzt, und RF-10 a) bis d) halten sie.

**Folge-Slice:** `ModuleRegistry.register()` wiederholt bei `CONFLICT` nicht. Träger ist
[slice-835](../open/slice-835-uebernahmen-arbeitsfaeden-und-start-nach-jeder-ausnahme-beenden.md) mit AE-33. Den
Ausgang des Löschlaufs nach `SPEC-301` Nr. 5 b) trägt
[slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md).

**Paarungen:** Der Zielort trägt `seit slice-825`, beide Kennungen des Registers haben ihren Beleg, und die genannten
Folge-Slices liegen in `open/`. Das Kästchen in §2 setzt die Closure der Welle.

**Übernahme:** ohne Rebase und ohne Squash, damit die genannten Commits auf `main` liegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)); der Slice ändert den
Adapter der Persistenz, `blf-engine`, einen Kommentar in `blf-security` und Tests darin.

**Vorgelagert — offene Beobachtungen sichten:** Der Anlass ist
`BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung`
([Beleg](../observations/BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung/evidence/slice-574.md)). Die übrigen
Einträge sichtet der Übergang nach `next/`.

Alle berührten Sub-Areas GF.

# Verifikations-Report: slice-447 — 2026-12-14

**Art:** Verifikation nach Modul 11 — Konformität gegen DoD (§2), Plan (§1 bis §3, §6),
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5,
[ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
[ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
[ADR-0109](../plan/adr/0109-umzugsbilanz-als-gate.md) und die Hard Rules (`AGENTS.md` §3.7, §3.8). Gefragt ist „Bauen
wir es richtig?“, nicht „das Richtige?“ (Validator) und nicht der Diff-Review (Reviewer, Report
`2026-12-14-slice-447-review.md`). Es folgt keine weitere Nachschau; dies ist die letzte Prüfung vor der Closure.

**Gegenstand:** slice-447, Zweig `slice-447`, Kopf `a377ab8f3`, Basis und `main` `f28487483` (Merge von `main` ist
`d27beb53e`; `main` hat sich seither nicht bewegt). Die Nacharbeit zum Review (F-1 bis F-7) liegt in `061d5f8b7`
(Tags und KDoc), `0b2ae0f72` (Messung §3), `a60e0a43d` (Matrix) und `a377ab8f3` (Stempel); den Ausgang je Befund habe
ich am Diff `3da5443d4..HEAD` gelesen, nicht aus einem Bericht des Implementers (es liegt keiner vor).

**Rolle:** Verifier, frischer Kontext. **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-14

**Eingang:** Plan, Review, Diff. Die Läufe unten habe ich selbst gefahren. Kein `make gates`, kein E2E-Target, kein
Docker, kein Push (Auftrag).

> **Zitier-Form.** Dieser Report friert ein. Kennung statt Adresse, `make <target>` statt Link auf die
> Sensor-Datei, Baseline-Stellen als Tag und Pfad in Inline-Code.

---

## Läufe (selbst gefahren, im Arbeitsbaum von `slice-447` auf `a377ab8f3`, unter `systemd-run --scope` mit
`MemoryMax` und `timeout`; vorher `free -g` und `pgrep -ax make`: 21 GB verfügbar, kein `make` aktiv)

| Lauf | Ergebnis |
|---|---|
| Quellen ohne Kommentare und Leerraum, Basis gegen Kopf (eigenes Wegwerfskript: Zeichenketten mit maskierten Anführungszeichen, Raw-Strings, `${}`-Vorlagen, Zeichenliterale, geschachtelte Blockkommentare) | alle 15 Quelldateien des Diffs (`git diff --name-only f28487483..HEAD -- '*.kt'`) gleich; `git diff --name-status`: nur `M`, keine Datei hinzugefügt, gelöscht, umbenannt |
| Gegenprobe des Vergleichs | in `AuditDrivingViolationTest.kt` (`${}`-Vorlage, Literale): Zeichen in der `${}`-Vorlage geändert erkannt; Literal `"IKR-SC-02"` zu `-03` erkannt; Code (`violation` zu `v`) erkannt; `//` in einem Literal erkannt; ausgetauschter Kommentar `SAME` |
| Diff ohne Testquellen, Matrix, Plan, Review, Stempel | leer: kein Hauptcode, nichts unter `tools/repo/solid/`, `spec/`, `referenzanwendung/`, `tools/repo/durchstich*`, `Makefile`, `repo.mk`; kein E2E-Auslöser nach `SPEC-542` Anm. 10 Nr. 7 |
| `make umzugsbilanz` | PASS; Basis `f284874837a4`; Fälle der Basis 2309, des Arbeitsbaums 2309; bilanzpflichtig 0, Befunde 0 |
| `make solid-check` | Exit 0, 1 Befund, 0 FAIL (`SOLID-ZEIT-01` `TenantModelPolicyTest`, PASS einer Ausnahme, nicht im Diff) |
| `make spec-abdeckung` (fuhr `make test`) | Exit 0; 1111 Fälle mit Kennung, 563 Festlegungen ohne Nachweis, 0 Befunde; ein Hinweis (Verbraucher-Projekt `Vertragsprobe.kt`, nicht im Diff); `git status` danach ohne geänderte Datei, die Matrix ist byte-gleich zum Commit; aber `test-blf-persistence-postgresql-jdk25` und `test-open-iam-testing-jdk25` waren **gelaufen** (nicht übernommen) und liegen als neue Dateien vor, siehe V-1 |
| `make stempel-check` (zweimal) | Exit 0, „Selbstprobe und Stempel gueltig“; 44 von 48 stempelbaren Einheiten übernommen (zwei Stichprobe `test-blf-persistence-postgresql-jdk21`, `test-blf-security-jdk21`, zwei fehlende, V-1); die drei Integrationseinheiten tragen einen gültigen Stempel (nichts als ungültig genannt): `make integration-test` ist nicht nötig |
| `git merge-tree --write-tree HEAD main` | konfliktfrei (`main` ist die Basis); zu slice-445 siehe „Rückführung“ |
| `make docs-check-host` (mit diesem Report, vor dem Commit) | siehe Commit; Ergebnis im Abschluss |

---

## DoD je Punkt

| # | Punkt (Kurzform) | Stand | Beleg |
|---|---|---|---|
| 1 | Zuordnen: jeder der 67 Fälle trägt einen `@spec` mit der Nummer des Wortlauts oder steht in §7 mit Grund; Kandidaten abgearbeitet | **am Code erfüllt, §7 offen (Closure)** | 46 Fälle tragen einen neuen Tag, 21 stehen ohne Tag mit Grund (Liste unten), 4 sind für slice-446 benannt: 46 + 21 = 67. §7 trägt noch die Vorlage |
| 2 | Matrix: `make spec-abdeckung` Exit 0 ohne Befund; Matrix mit Commit, nach dem letzten Merge von `main` | erfüllt | Exit 0, 0 Befunde, Matrix byte-gleich; Merge `d27beb53e` vor dem Matrix-Commit `a60e0a43d`, `main` unverändert |
| 3 | `make gates` grün; Stempel der berührten Einheiten committet; `make stempel-check` ohne Einheit ohne gültigen Stempel; `make umzugsbilanz` ohne Wegfall | **teilweise: Stempel offen (V-1)** | `make umzugsbilanz`, `make stempel-check`, `make solid-check` selbst gefahren, grün. Im Kopf fehlen zwei Stempel (`test-open-iam-testing-jdk25`, `test-blf-persistence-postgresql-jdk25`): der Commit `a377ab8f3` löscht sie. `make gates` nicht gefahren (Auftrag) |
| 4 | Review durchgeführt, Report liegt vor | erfüllt | `docs/reviews/2026-12-14-slice-447-review.md`; F-1 bis F-7 geprüft, siehe unten |
| 5 | Doku-Update bei Änderung eines öffentlichen Vertrags | entfällt | Der Diff ändert nur Testkommentare, die Matrix, Stempel, Plan und Review-Report |
| 6 | Closure-Notiz mit Steering-Loop-Lerneintrag | offen (Closure) | §7 leer |
| 7 | Beobachtungs-Register fortgeschrieben; §7 nennt Beleg oder Ausgang | offen (Closure) | nichts im Diff unter `docs/plan/planning/observations/` |
| 8 | Jedes Risiko aus §6 trägt einen Ausgang | offen (Closure) | Vorschläge unten „Risiken aus §6“ |
| 9 | Drei Paarungen von der Wellen-Closure geprüft | offen (Wellen-Closure) | nicht Gegenstand dieses Laufs |

**Prüfung der DoD gegen „Ausdrücklich NICHT“ (§1) und die Vorgänger-Grenzen:** Keine DoD-Zeile sagt zu, was §1
ausschließt. Punkt 1 verlangt keinen Tag für einen Fall, den kein Satz trägt (zweiter Ausschluss: Fall steht mit Grund
in §7), keinen für die Selbstprüfungen der Verletzungstests (vierter) und keine neuen Sätze der Spezifikation (dritter,
`spec/` ist unberührt); Punkt 2 und 3 verlangen keinen strengen Modus und keine Formprüfung in `make gates` (fünfter);
kein Fall ist umbenannt (sechster; `make umzugsbilanz` und der Vergleich ohne Kommentare). Das Verbraucher-Projekt unter
`blf/testing/blf-testing/verbraucher` (slice-442) taucht in `faelle.tsv` nicht auf und ist unberührt. Die Grenzen von
slice-446 (vier Fälle) sind eingehalten.

---

## Zahlen und Abgrenzung

Messbefehl des Auftrags gegen `build/spec-abdeckung/faelle.tsv` (frisch von `make spec-abdeckung` am Kopf): **237**
Fälle mit Tag in `blf-testing` (`src/test` und `verbraucher`; das Verbraucher-Projekt trägt keinen Fall mit Tag).
Zählung gegen die Quellen (`@Test`/`@TestFactory` in `src/test`, eigenes Skript, einschließlich des Falls mit
`@org.junit.jupiter.api.Test` in `AuditDrivingViolationTest`): 262 Fälle; mit Tag im KDoc des Falls 226 (Kopf) gegen
180 (Basis), also **46 neu getaggte Fälle**; die 11 Fälle, die nur der Klassen-Tag trägt, kommen hinzu: 191 vorher,
237 nachher. Ohne Tag 25 = 21 mit Grund + 4 für slice-446.

| Zahl | Plan / Review | gemessen | Urteil |
|---|---|---|---|
| Bestandsfälle | 262 | 262 | gleich |
| ohne Tag im Umfang | 67 (48 in 12 Dateien, 19 in Dateien mit Kennung) | 67 = 46 + 21 | gleich |
| mit Tag vorher | 191 | 191 (237 − 46) | gleich |
| mit Tag nachher | ≈ 238 (Review: 238) | **237** | weicht um 1 ab: die Nacharbeit nahm zwei Tags zurück (F-1, F-2) und setzte einen (F-4), 47 − 1 = 46 |
| ohne Tag nachher | 24 (20 + 4) | **25 (21 + 4)** | gleich nach der Nacharbeit: die Portkataloge sind getaggt, die doppelte Modulvertragskennung und die historische Tokenreferenz sind hinzugekommen |

Die 21 Fälle ohne Tag (Liste für §7): 13 Selbstprüfungen der Verletzungstests (`AuditViolationTest`,
`ContractViolationTest`, `DrivingViolationTest` 2, `EngineContractViolationTest`, `EntryViolationTest` 2,
`ObjectPortViolationTest` 2, `PolicyQueryAnswerViolationTest`, `PolicyQueryViolationTest`, `PolicyViolationTest`,
`PseudonymViolationTest`); `AuditDrivingViolationTest` „genau einmal im Katalog“; `KennungOrderTest` Kontrollfall;
`EngineContractsTest` „kein Faden zurück“ (Fadenhygiene; die Suche nach Faden, Fäden, Thread findet keinen Satz);
`RelationPathRecalculationTest` „Endobjekt nach der Vorbereitung“; `ObjectPortMutationBoundaryTest` „pflichtiger
Modulteilnehmer“ und „historische Tokenreferenz“; `ContractGateTest` „doppelte Modulvertragskennung“;
`BrokerMessageIntakeTest` „gleichzeitige Brokerprüfungen“. Die vier für slice-446 sind ebenfalls ungetaggt und benannt.

Das Plan-§3 stimmt mit dem Bestand: `ObjectPortMutationBoundaryTest` 16 = 14 getaggt + 2 ohne Tag;
`ContractGateTest` 2 von 3; `EngineContractsTest` 8 = 7 + 1.

---

## Ausgang je Befund des Reviews (am Diff `3da5443d4..HEAD`)

| Befund | Ausgang | Beleg |
|---|---|---|
| F-1 (MEDIUM) Tag `SPEC-240`/`SPEC-236` auf „historische Tokenreferenz“ | **behoben** | der Fall trägt keinen Tag; sein KDoc nennt, was der Fall prüft (`PSEUDONYMIZATION_UNAVAILABLE`, Historie unverändert), was `SPEC-240` Nr. 1 verlangt (`release` je Token, Erfolgsweg ungeprüft) und was `SPEC-236` Nr. 5 nennt (fehlgeschlagener Aufruf, nicht der ungebundene Tresor); „sie steht offen“. Wortlaut der beiden Stellen gelesen: stimmt. Siehe V-3 zu einer näheren Stelle |
| F-2 (MEDIUM) Tag `SPEC-299` Nr. 2 auf „doppelte Modulvertragskennung“ | **behoben** | kein Tag; KDoc: Fall prüft `registerModules` der Testquelle (`IllegalStateException`), den Prüfaufbau-Fehler mit Exit 2 hält `make contract-test` |
| F-3 (LOW) vier Abweichungen ohne Ort | **im KDoc behoben, §7 und Träger offen** | alle vier stehen im KDoc als Ist, ohne Entscheidung und ohne Träger-Nummer (Tresor, `participantRequired`/`POLICY_UNAVAILABLE`, „held == 0“, `MSG-CT-15` ohne Teil-Vermerk); Wortlaute geprüft: `SPEC-440` Nr. 6 i), `SPEC-253` Nr. 12 d), `SPEC-455` Nr. 7, `SPEC-429` Nr. 11 i), `SPEC-299` Nr. 2 c) stimmen. §7 leer; `slice-446` führt die vier Stellen noch nicht (V-4) |
| F-4 (LOW) Portkataloge ohne Tag | **behoben, mit V-2** | `ContractGateTest` „die beobachteten Portkataloge …“ trägt `SPEC-299` Nr. 1 b), Nr. 2 b), Nr. 2 d) und ein KDoc, das sagt, was der Fall prüft |
| F-5 (LOW) `MSG-CT-15` Teil-Vermerk | **behoben** | KDoc: der Tag trägt Nr. 11 i); „kein Teil-Vermerk“ nennt kein Satz (Abweichung 4) |
| F-6 (INFO) gleichzeitige Brokerprüfungen | **behoben** | Nr. 9 e) von `SPEC-429` gelesen (nur „nach `VERIFIED` nicht erneut“); KDoc nennt das und die fehlende Gleichzeitigkeit; Fall bleibt ohne Tag mit Grund |
| F-7 (INFO) zwei Tags nur zum Teil | **behoben** | KDoc „Der Tag trägt die fehlende Löschsicht (`SPEC-440` Nr. 6 i)); den Objektbezug … trägt dieser Tag nicht“ und „Der Tag trägt den Satz zu den Attributwerten in wartenden Aufträgen (`SPEC-125` d)); … das nennt der Satz nicht“ |
| F-8 (INFO) §7 | offen (Closure) | siehe V-4 |

Die drei Klassen aus slice-420 und dem Review (Tag nennt mehr als der Fall prüft · Ist-Hinweis ohne Träger · vergessene
Zuordnung · Tag deckt nur Teil) habe ich über alle 46 neuen Tags und alle 21 + 4 ungetaggten Fälle noch einmal gelesen,
nicht nur über die Stellen des Reviews; Ergebnis: ein Fund der Klasse „Tag nennt mehr“ (V-2), ein Fund zu „Spec
schweigt“ (V-3). Kein Tag ersetzt einen bestehenden (keine Löschung im Diff der Testquellen, 154 Einfügungen).

---

## Stichprobe Fall gegen Wortlaut (35 Fälle; Stelle in `spec/specification.md` geöffnet und gelesen)

20 zufällig aus den 46 neu getaggten (`random.seed(447)`, sortiert nach Datei und Fallname); 15 gezielt (Nacharbeit
F-1 bis F-7, Fälle mit mehreren Tags). Mehrfach-Tags: 19 der 46 neuen Fälle.

| Fall | Tag(s) | Gelesen | Urteil |
|---|---|---|---|
| `ObjectCommandBoundaryTest` Text in Codepunkten, einzelnes Surrogat | `SPEC-460` Nr. 8, `SPEC-254` Nr. 5, `SPEC-443` Nr. 3 | Nr. 8 „Zeichen ist ein Codepunkt“, Nr. 5 „einzelne UTF-16-Surrogate sind ungültig“, `SPEC-443` Nr. 3 kanonische Form | trägt |
| `ObjectCommandBoundaryTest` verwalteter Typ, Berechtigung vor Version und Schema | `SPEC-440` Nr. 5 e) bis h) | e) Berechtigung, f) verwaltet, g) Version, h) Schema: Reihenfolge | trägt |
| `ObjectPortMutationBoundaryTest` Berechtigung vor Sperre vor Version | Nr. 5 e) bis g) | e), f) (Sperre `MANAGED_TYPE_WRITE_REJECTED`), g) | trägt |
| dito verwaltete Relation | Nr. 5 f) | „verwalteter Typ bzw. verwaltete Relation“ | trägt |
| dito aktiver Modellstand | `SPEC-386` Nr. 5 | „nicht auswertbares Modell ist `POLICY_UNAVAILABLE`, weist die ganze Änderung ab“; Rumpf: Modell `{}`, drei Befehle abgewiesen | trägt |
| dito belegte leere Rückwärtssicht | Nr. 6 i) | „leere `incoming`-Liste bezeichnet einen registrierten Typ ohne eingehende Deklarationen“ | trägt |
| dito fehlende Löschsicht (Nacharbeit F-7) | Nr. 6 i) | „fehlt sie …, `PORT_NOT_CONFIGURED`“; KDoc grenzt den Objektbezug ab | trägt, Teil benannt |
| dito wertfreier Auftrag (F-7) | `SPEC-125` d) | „Attributwerte in wartenden Aufträgen“; KDoc benennt den Unterschied | trägt, Teil benannt |
| dito eigene offene Urheber | `SPEC-388` Nr. 5 | „Vermerke und offene Urheber … entfallen mit dem Objekt (`SPEC-125` d))“ | trägt |
| dito Vermerk mit Basiswert | `SPEC-125` d), `SPEC-388` Nr. 5 | „entfernt seine Vermerke der Neuberechnung“, `baseline` | trägt |
| dito falsche Relationsversion vor falschem Attributwert | Nr. 5 g) bis h) | g) Version, h) Schema/Kardinalität | trägt |
| dito entgegengesetzte Relationsbefehle sperren in einer Ordnung | `SPEC-441` Nr. 4 b), `SPEC-386` Nr. 6 | 4 b) „aufsteigend nach `typeId` und Kennung“; Nr. 6 Sperrreihenfolge „Objektzeilen (aufsteigend …)“ | trägt |
| dito mit dem Ziel zu entfernende Relation | `SPEC-125` b) | „dieselbe Transaktion entfernt sie mit Audit-Ereignis und `RelationChanged.v2`“ | trägt |
| dito Replay prüft Lesbarkeit des Ziels | `SPEC-443` Nr. 4, `SPEC-440` Nr. 5 e) | „Berechtigung … mit dem Stand der Wiederholung“; e) Lesbarkeit des Ziels | trägt |
| dito Abschlussaudit rollt zurück | Nr. 5 n), `SPEC-441` Nr. 2 e) | „Audit als letzter Schritt, Commit; eine Abweisung rollt alles zurück“; „Ereignis folgt nie aus einem nicht bestätigten Commit“ | trägt |
| dito Löschen protokolliert genau einmal | `SPEC-440` Nr. 2 f), `SPEC-443` Nr. 4 | f) „ausgehende Relationen … je mit Audit und `RelationChanged.v2`“; Wiederholung ohne Audit | trägt |
| dito historische Tokenreferenz (F-1) | kein Tag | `SPEC-236` Nr. 5, `SPEC-240` Nr. 1, `SPEC-120`-Zeile gelesen | KDoc stimmt; V-3 |
| dito pflichtiger Modulteilnehmer (Abweichung 2) | kein Tag | `participantRequired` nur als Markierung (Nr. 6 i), `SPEC-253` Nr. 12 d)); „Löschbindung“, „Modulteilnehmer“ gesucht | KDoc stimmt |
| `ObjectPortDeletionReplayTest` Rollback hält alten Digest | `SPEC-441` Nr. 2 a), `SPEC-443` Nr. 7 | „wirft work, wird alles zurückgerollt“; „Löschen entfernt den Digest“ | trägt |
| `MemoryDoublesTest` belegter Schlüssel | `SPEC-441` Nr. 4 c) | „verletzte Eindeutigkeit `UNIQUENESS_VIOLATED`“ | trägt |
| `MemoryDoublesTest` jede Operation weist B ab | Nr. 2 g), `SPEC-446` Nr. 3 a) | „Mandant, der nicht zum scope passt, ist ein Fehler“; RecordStore-Tabelle | trägt |
| `MemoryDoublesTest` Meldung nennt keinen Mandanten | Nr. 2 g) | unter g) (2) „Meldung und Ausnahme nennen keine Kennung eines Mandanten“ | trägt |
| `MemoryDoublesTest` Installation prüft nicht | Nr. 2 g) | „im Geltungsraum `INSTALLATION` schränkt der Speicher den Mandanten nicht ein“ | trägt |
| `TypedOnlyStoreContractTest` | `SPEC-441` Nr. 6 i), Nr. 9 | i) „für Adapter, die allein `TypedValue`-Vermerke führen, ist die Erweiterung optional“; Nr. 9 Fixtures | trägt |
| `NumericRecalculationTest` Ausdruck speichert typisierte Ergebnisse | `SPEC-460` Nr. 6, 7, 10, Verfeinerung `.a` von [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) Wiederholung | Signaturen; exakte Zahlen, Rundung; fehlende Werte (`empty_minimum`); „Wiederholung ist idempotent“ | trägt |
| `NumericRecalculationTest` Rechenfehler | `SPEC-460` Nr. 7, 10, `SPEC-004` j) | `EVALUATION_ERROR`-Fälle; j) „Ein Fehler setzt den Auftrag … zurück“ (Rumpf: `RETRY`, `PENDING`) | trägt |
| `NumericRecalculationTest` Schrittfehler | `SPEC-460` Nr. 7 | a) `EVALUATION_ERROR` | trägt |
| `RelationPathRecalculationTest` skalare Schritte | `SPEC-460` Nr. 3, 10 | Nr. 3 c) Pfad, Nr. 10 fehlender Schritt | trägt |
| `LocalRelationSchedulingTest` | Verfeinerung `.a` von [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) Nr. 1 bis 3 | Ursache, betroffene Objekte, Weg ohne Messaging (Rumpf: Commit, Aufträge, `causeVersion`) | trägt |
| `ManualContractClockTest` fünf Fälle | `SPEC-087` | Uhr der Fälle, Wandzeit-Schranke mit `ERROR`, „keine eigene Schranke“ für gestartete Fäden | trägt, je Fall |
| `EngineContractsTest` Bericht je Port, drei Tags (F-4-Schwester) | `SPEC-454` Nr. 12, `SPEC-429` Nr. 11 g), `SPEC-455` Nr. 7 | Tabellen `PRC-CT-01..06`, `MSG-CT` g), `OBS-CT-01..04`; `expectedFixtures` führt 6, 14, 4 Kennungen | trägt |
| `EngineContractsTest` doppelter Aufruf / Abonnement je Ziel / Broker ohne Dauerhaftigkeit | `SPEC-454` Nr. 12 b), `SPEC-429` Nr. 11 h), j), Nr. 14 b), `SPEC-299` Nr. 2 c) | b) „Aufrufe zählen nach unten“; h) Untergrenze; j) „Abonnement je Ziel“; 14 b) `verify` scheitert mit `REQUIRED`, `teil` | trägt |
| `EngineContractsTest` voller Puffer (Abweichung 3) | `SPEC-299` Nr. 2 c), `SPEC-455` Nr. 7 | `OBS-CT-03` „keine Ausnahme, keine Blockade“; KDoc: `held == 0` trägt der Tag nicht | KDoc stimmt |
| `EngineContractsTest` `MSG-CT-15` (F-5, Abweichung 4) | `SPEC-429` Nr. 11 i) | „nicht ausführbar … gilt im Bericht nicht als bestanden“ | KDoc stimmt |
| `ContractGateTest` Portkataloge (F-4) | `SPEC-299` Nr. 1 b), Nr. 2 b), Nr. 2 d) | siehe V-2 | LOW |
| `ModuleScopeViolationTest`, `ObjectPortKernelContractTest`, `AuditDrivingViolationTest` zwei Fälle, `ContractGateTest` Adapter mit Prüfung des Geltungsraums | `SPEC-299` Nr. 2 b), c), `SPEC-304` Nr. 1 | b) Driving-Szenarien; c) „besteht bei Erfüllung, schlägt bei Verletzung fehl“; `SPEC-304` Nr. 1 Isolationsfälle | trägt |

Gelesene Sätze in `spec/specification.md`: `SPEC-004` j); `SPEC-087`; `SPEC-120` (Zeile `PSEUDONYMIZATION_UNAVAILABLE`);
`SPEC-125` b), d); `SPEC-235` Nr. 4; `SPEC-236` Nr. 5; `SPEC-240` Nr. 1; `SPEC-253` Nr. 12 d); `SPEC-254` Nr. 5;
`SPEC-299` Nr. 1 b), Nr. 2 b) bis d); `SPEC-304` Nr. 1; `SPEC-386` Nr. 5, Nr. 6; `SPEC-388` Nr. 5; `SPEC-429` Nr. 9,
Nr. 11 g) bis j), Nr. 14 b); `SPEC-440` Nr. 2 f), Nr. 5 e) bis h), n), Nr. 6 i); `SPEC-441` Nr. 2 a), e), g), Nr. 4 b),
c), Nr. 6 i), Nr. 9; `SPEC-443` Nr. 3, 4, 7; `SPEC-446` Nr. 3 a); `SPEC-454` Nr. 12; `SPEC-455` Nr. 7; `SPEC-460`
Nr. 3, 6, 7, 8, 10; Verfeinerung `.a` von
[LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung). Keine
Stellennummer ist falsch; kein Tag steht auf der falschen Ebene (Nr. gegen Buchstabe).

---

## Findings

| ID | Kategorie | Befund | Pfad | Belegt durch |
|---|---|---|---|---|
| V-1 | MEDIUM | Im Kopf `a377ab8f3` fehlen zwei Stempel, die die Basis hat: `stempel/test-open-iam-testing-jdk25` (der Hash ändert sich mit den Kommentaren von `blf-testing`, also berührte Einheit) und `stempel/test-blf-persistence-postgresql-jdk25` (der Commit löscht ihn; sein Hash ist gegenüber der Basis unverändert). DoD Punkt 3 („Stempel der berührten Einheiten committet“) ist damit nicht erfüllt, obwohl der Commit-Text „Ergebnis von make test, make gates und make integration-test“ nennt. `make stempel-check` endet mit Exit 0, weil es die beiden Einheiten fährt und die Stempel selbst schreibt (Ausgabe „gelaufen PASS“, 44 von 48 übernommen). Ein reiner Vergleich der eingecheckten Stempel gegen die Einheiten sähe zwei fehlen; wo der Lauf abgebrochen wurde, ist an den Dateien nicht ablesbar | `stempel/` | `git ls-tree HEAD stempel` ohne beide jdk25-Dateien; `git show --stat a377ab8f3` (zwei Löschungen); `git show f28487483:stempel/…` (beide da); Lauf von `make spec-abdeckung`/`make stempel-check` schrieb sie neu (untracked im Arbeitsbaum, Inhalt `ergebnis PASS`; Hash von `test-blf-persistence-postgresql-jdk25` gleich dem der Basis `f3e00d31…`, Hash von `test-open-iam-testing-jdk25` jetzt `321cfba4…`) |
| V-2 | LOW | `ContractGateTest` „die beobachteten Portkataloge behalten ihre Fixture-Kennungen“ trägt `SPEC-299` Nr. 1 b) und Nr. 2 d) mit dem Zusatz „je Port dieselbe Menge Fälle; ein Port ohne Fall ist ein Fehler des Prüfaufbaus“ bzw. „ein Driven Port der Liste ohne `portId` oder ohne Fall … ist ein Fehler“. Der Rumpf überspringt (`continue`) jeden Port ohne genau einen Katalog oder ohne Eintrag in `expected`; ein Port ohne Katalog fällt dort nicht auf, geprüft sind nur gleiche Kennungsfolgen für beobachtete Ports und die Fälle der Driving Ports (`drivingIds`). Der Satz zu „Port ohne Fall“ ist damit durch diesen Fall nicht belegt; die Matrix zählt ihn für Nr. 1 b) und Nr. 2 d). Klasse „Tag nennt mehr, als der Fall prüft“ (wie F-1/F-2 des Reviews). Bessere Form: Tag auf Nr. 2 b) und die Kennungsfolge je Port begrenzen und im KDoc benennen, was der Fall nicht prüft (Port ohne Katalog), oder die Tags Nr. 1 b)/Nr. 2 d) mit einem Freitext versehen, der den Teil nennt | `ContractGateTest.kt` · Fall „die beobachteten Portkataloge behalten ihre Fixture-Kennungen“ | Lesen: Rumpf (`entries.singleOrNull() ?: continue`, `expected[id] ?: continue`) gegen `SPEC-299` Nr. 1 b) und Nr. 2 d) |
| V-3 | INFO | Zu „historische Tokenreferenz“: das KDoc sagt „Ob ein ungebundener Tresor als ausgefallen gilt, nennt kein Satz“. Die Fehlercode-Zeile `PSEUDONYMIZATION_UNAVAILABLE` in `SPEC-120` führt als Anlass „Schlüssel oder Tresor nicht verfügbar“ und `SPEC-235` Nr. 4 „Ist die Pseudonymisierung nicht möglich, scheitert die Mutation …“. Beide nennen den ungebundenen Tresor nicht, stehen aber näher als `SPEC-236` Nr. 5 und gehören in die Lesarten der Abweichung 1, wenn der Planner sie trägt. Keine Auflage | `ObjectPortMutationBoundaryTest.kt` KDoc des Falls | `SPEC-120`, `SPEC-235` Nr. 4 gelesen |
| V-4 | INFO | §7 ist leer und trägt noch nicht: die 21 Gründe (Liste oben), die Abweichungen 1 bis 4 mit ihren Lesarten und die Zahlen nach der Nacharbeit (237 getaggt, 46 neu, 21 + 4 ohne Tag; die Zahlen des Reviews 238 und 24 gelten nicht mehr). `slice-446` führt weiterhin allein seine vier Stellen; für die Abweichungen 1 bis 4 gibt es keinen Träger, und die KDocs nennen keine Nummer (richtig: keine erfunden). Der Planner legt einen Träger an oder erweitert `slice-446`; die Nummer gehört dann in die Freitexte der vier KDocs. Die Entscheidung der Lesarten liegt beim Architect, nicht hier | Plan §7; `slice-446` | Plan gelesen; `grep` in `slice-446` ohne Treffer auf Tresor, `participantRequired`, `held`, `MSG-CT-15` |
| V-5 | INFO | Die `make test`-Läufe dieser Verifikation haben die beiden Stempel aus V-1 als untracked Dateien im Arbeitsbaum von `slice-447` hinterlassen (Inhalt ein echter Lauf am Kopf, `ergebnis PASS`). Ich habe sie nicht committet (`AGENTS.md` §3.8: ihre Einheit schreibt sie; der Commit gehört dem Lauf der Closure). Der Implementer fährt `make test` (oder `make gates`) selbst und committet, was der Lauf schreibt; die Dateien sind dann identisch oder werden überschrieben | Arbeitsbaum | `git status --short` |

## Risiken aus §6 (Vorschläge für die Ausgänge in §7)

| Risiko | Ausgang | Beleg |
|---|---|---|
| Tag zählt eine Festlegung, die der Rumpf nicht prüft | **eingetreten** (F-1, F-2 des Reviews; V-2), behoben bzw. mit Auflage | siehe oben |
| Der Slice ändert den Eingang vieler Einheiten | **eingetreten, bewältigt, mit V-1** | 17 Stempel-Dateien gegenüber der Basis geändert, zwei gelöscht, Rest Auflage 1 |
| Matrix nach einem Merge von `main` veraltet | **entfallen** für diesen Stand; wiederkehrend, wenn slice-445 nach `main` geht | Matrix byte-gleich; siehe „Rückführung“ |

## Kosten (Punkt 7)

Gelaufene Einheiten: Alle Test-Einheiten, deren Eingang `blf-testing` enthält (`blf-testing`, `open-iam-testing`,
`open-iam-access`, `open-iam-identity`, `open-iam-connector-keycloak`, je jdk21/jdk25 mit `.abdeckung` für jdk21)
und die drei Integrationseinheiten (`blf-archive-postgresql`, `blf-persistence-postgresql`,
`open-iam-connector-keycloak`):
Der Commit `a377ab8f3` berührt 19 Stempel-Dateien (17 geändert, 2 gelöscht, V-1), `90af75672` 18. Kein E2E-Auslöser
im Diff; weder `make e2e-embedded` noch `make keycloak-e2e-embedded` sind nötig oder gefahren. `make
integration-test` ist nach dem Zustand im Kopf nicht nötig (kein Integrationsstempel ungültig); es wird nötig,
wenn die Closure Kommentare von `blf-testing` noch einmal ändert, weil V-2 den Eingang ändert.

## Rückführung

`git merge-tree --write-tree HEAD main`: konfliktfrei (`main` steht auf `f28487483`, der Basis). Zu erwarten, wenn
slice-445 zuerst nach `main` geht: Konflikt in `docs/developer/spec-abdeckung.md` (die Matrix wird nie von Hand gelöst,
sondern nach dem Merge mit `make spec-abdeckung` neu erzeugt) und Konflikte in `stempel/` bei Einheiten, die beide
Slices berühren (der Treiber `make stempel-treiber` behält die eigene Seite; jede Auflösung ist sicher). Nach dem Merge
sind die Stempel aller Einheiten ungültig, deren Eingang `blf-testing` oder ein von slice-445 geändertes Modul enthält;
`make test` schreibt sie neu, `make stempel-check` ist die Probe. Die Closure fährt `make spec-abdeckung` nach dem
letzten Merge.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Nur Kommentare (15 Dateien, String- und Vorlagen-bewusst, mit Gegenprobe) | geprüft, ohne Befund |
| Hauptcode, `tools/repo/solid/`, `spec/`, Makefile, `repo.mk`, E2E-Auslöser | geprüft, ohne Befund |
| Zweit-Tag ersetzt statt ergänzt | geprüft, ohne Befund: 154 Einfügungen, keine Löschung in den Testquellen |
| Klassen-Tag über gemischte Fälle; Satz quantifiziert weiter als sein Träger | geprüft, ohne Befund (kein Klassen-Tag im Diff) |
| Falsche oder unvollständige Stellennummer | geprüft, ohne Befund (alle gelesenen Stellen siehe oben) |
| KDoc nach `AGENTS.md` §3.7 (Konjunktiv, abwesender Text, Slice-Nummern im KDoc) | geprüft, ohne Befund: Indikativ, keine Slice- oder Befundnummer, keine Träger-Nummer erfunden |
| Fall schreibt Ist fest, wo die Spec schweigt (Regel 9) | geprüft: Tresor (V-3), `participantRequired` (`SPEC-253` Nr. 12 d), `SPEC-440` Nr. 6 i), `SPEC-341`, `SPEC-125` i) gelesen), `held == 0` (`SPEC-455` Nr. 7), `MSG-CT-15` (`SPEC-429` Nr. 11 i), `SPEC-299` Nr. 2 c)), Fadenhygiene (Suche nach Faden, Fäden, Thread: kein Satz), Gleichzeitigkeit (`SPEC-429` Nr. 9 e) gelesen) |
| Vergessene Zuordnung in getaggten Dateien | geprüft: Fall „genau einmal im Katalog“, `KennungOrderTest`, „Endobjekt nach der Vorbereitung“ (`SPEC-004` j) nennt die Abschlusstransaktion, nicht das Lesen der Eingaben): kein tragender Satz gefunden |
| Verbraucher-Projekt (slice-442), vier Fälle für slice-446 | geprüft, ohne Befund: unberührt |
| `make stempel-check` ohne Integrations- oder Generator-Einheit ohne Stempel ([ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)) | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 1 |
| INFO | 3 |

**Befund-Klassen dieses Laufs:** Stempel fehlt im Kopf (V-1) · Tag nennt mehr, als der Fall prüft (V-2; die Klasse des
Reviews F-1/F-2, hier an einem Fall, den die Nacharbeit selbst neu getaggt hat) · Spec schweigt, wo eine nähere Stelle
besteht (V-3) · §7 und Träger offen (V-4).

**Gleiche Klasse wie in der Vorrunde:** „Tag nennt mehr, als der Fall prüft“ stand im Review (F-1, F-2) und kehrt mit
V-2 an einem neuen Tag der Nacharbeit wieder. Der Fund ist ein Tag an einem Fall, den der Review als Lücke (F-4) nannte;
ich habe alle 46 neuen Tags gegen den Rumpf gelesen (Tabelle), V-2 ist der einzige. Damit ist die Klasse in diesem Slice
abgedeckt; eine dritte Nachrunde entfällt.

## Verdikt

**Konform mit Auflagen.** Der Diff ist, was der Plan sagt: 154 Zeilen nur Kommentare und Tags in 15 Testdateien von
`blf-testing` (Nur-Kommentare-Vergleich mit Gegenprobe), Matrix, Stempel, Plan und Review; kein Hauptcode, keine
Spezifikation, kein E2E-Auslöser. `make umzugsbilanz`, `make stempel-check`, `make solid-check` und `make
spec-abdeckung` sind grün, die Matrix ist byte-gleich zum Commit. F-1 bis F-7 des Reviews sind behoben (F-3 im KDoc, mit
offenem Träger). Die Zahlen stimmen (262; 67 = 46 + 21; 191 vorher; 237 nachher, nicht 238).

**Auflagen vor der Closure (der Implementer schließt, kein Planner-Urteil nötig):**

1. V-1: `make test` (oder `make gates`) fahren und die Stempel committieren, die der Lauf schreibt, darunter
   `test-open-iam-testing-jdk25` und `test-blf-persistence-postgresql-jdk25`; danach `make stempel-check`.
2. V-2: die Tags von „die beobachteten Portkataloge …“ begrenzen oder ihren Teil im KDoc benennen. Ändert das den
   Eingang der Einheiten, ist es Teil von 1; die Matrix nur mit `make spec-abdeckung` neu erzeugen, wenn ein Tag fällt.
3. §7 der Closure-Notiz führt die 21 Gründe, die Abweichungen 1 bis 4 und die Zahlen nach der Nacharbeit (V-4); das
   Beobachtungs-Register wird fortgeschrieben.

**Träger für den Planner** (keine Auflage): die Abweichungen 1 bis 4 (Tresor in `SPEC-236` Nr. 5 mit der Zeile in
`SPEC-120`; `participantRequired`; „held == 0“; `MSG-CT-15` ohne Teil-Vermerk) brauchen einen Träger; `slice-446` ist
der nächstliegende Ort. Keine weitere Nachschau nach diesem Report.

# Verifikations-Report: slice-420 — 2026-12-13

**Art:** Verifikation nach Modul 11 — Konformität gegen DoD (§2), Plan (§1 bis §3, §6),
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5,
[ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
[ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) und die Hard Rules (`AGENTS.md` §3.7, §3.8).
Gefragt ist „Bauen wir es richtig?“, nicht „das Richtige?“ (Validator) und nicht der Diff-Review (Reviewer, Report
`2026-12-13-slice-420-review.md`). Es folgt keine weitere Nachschau; dies ist die letzte Prüfung vor der Closure.

**Gegenstand:** slice-420, Zweig `slice-420`, Kopf `18dd67f27`, Basis `fbd559d84` (Anspruchs-Commit).

**Rolle:** Verifier, frischer Kontext. **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-13

**Eingang:** DoD-Bestätigung und Sensor-Belege des Implementers (laut Auftrag), Plan, Review mit der Nacharbeit zu F-1
bis F-6 und F-8. Die Belege habe ich nicht übernommen, sondern die Läufe unten selbst gefahren. Kein `make gates`,
kein E2E-Target, kein Push (Auftrag).

> **Zitier-Form.** Dieser Report friert ein. Kennung statt Adresse, `make <target>` statt Link auf die
> Sensor-Datei, Baseline-Stellen als Tag und Pfad in Inline-Code.

---

## Läufe (selbst gefahren, in einem Wegwerf-Arbeitsbaum auf `18dd67f27`, unter `systemd-run --scope` mit `MemoryMax`
und `timeout`; vor jedem schweren Lauf `free -g` und `pgrep -ax make`: 19 GB verfügbar, höchstens ein fremdes `make`)

| Lauf | Ergebnis |
|---|---|
| Quellen ohne Kommentare und Leerraum, Basis gegen Kopf (eigenes Wegwerfskript, rekursiv über Zeichenketten, Raw-Strings, `${…}`-Vorlagen mit geschachtelten Anführungszeichen, Zeichenliterale, geschachtelte Blockkommentare; an Einfügungen in Code und in Literalen mutationsgeprüft, beide erkannt) | alle 40 geänderten Quelldateien `SAME`, auch `TenantAllowlistCatalogTest.kt` (drei Zeichenketten mit `//`, bleiben im Vergleich erhalten); `git diff --name-status`: 40 `M` unter `blf/testing/blf-testing/src/test`, `docs/developer/spec-abdeckung.md` `M`, 18 Stempel `M`, das Review `A`; keine Datei umbenannt oder gelöscht |
| `make umzugsbilanz` | PASS; Fälle der Basis 2309, des Arbeitsbaums 2309; bilanzpflichtig 0, Befunde 0 |
| `make stempel-check` | Exit 0, „Selbstprobe und Stempel gueltig“; 46 von 48 stempelbaren Einheiten übernommen, die Stichprobe fuhr `test-blf-model-tests-jdk21` und `test-open-iam-access-jdk25` (die zweite gehört zu den berührten Einheiten) und bestand; keine Integrations- oder Generator-Einheit ohne gültigen Stempel ([ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)) |
| `make solid-check` | Exit 0, 0 FAIL; der eine Befund (`SOLID-ZEIT-01`, `TenantModelPolicyTest`) ist PASS einer Ausnahme und liegt nicht im Diff |
| `make spec-abdeckung` (fährt `make test`, 8G) | Exit 0; 817 Fälle mit Kennung, 589 Festlegungen ohne Nachweis, 0 Befunde; ein Hinweis (Verbraucher-Projekt unter `iam/`, nicht aus diesem Slice); `git status` danach leer, die Matrix ist byte-gleich zum Commit |
| `make docs-check-host` (mit diesem Report, vor dem Commit) | Exit 0, 0 Befunde |
| `git merge-tree --write-tree HEAD main` | konfliktfrei, siehe „Rückführung“ |

---

## DoD je Punkt

| # | Punkt (Kurzform) | Stand | Beleg |
|---|---|---|---|
| 1 | Umformen: keine Kennung allein im Kommentar, wo der Fall sie prüft; jede Ausnahme mit Datei in §7 | **offen** | Nur Kommentare (40 von 40). Kein Tag mit nicht auflösbarer Stelle (alle 101 verschiedenen Tags gegen `spec/specification.md` geöffnet; die Stellen von `SPEC-193`, `SPEC-207`, `SPEC-244`, `SPEC-445` liegen in der Tabelle der Defaults). Offen: §7 trägt noch die Vorlage, und es bleiben Tags, die ihren Fall nicht oder nur zum Teil tragen (V-1 bis V-4) und Fälle ohne Tag, die dieselbe Form wie getaggte tragen (V-5) |
| 2 | Matrix: `make spec-abdeckung` Exit 0 ohne Befund der Form; Matrix mit Commit, nach dem letzten Merge von `main` erzeugt | erfüllt, mit Vorbehalt | Exit 0, 0 Befunde, Matrix byte-gleich. `main` (`e48b8c729`) änderte seit der Basis keine Testquelle, keinen Stempel und keine Matrix; ein späterer Merge von slice-418 macht die Matrix veraltet (V-9) |
| 3 | `make gates` grün; Stempel committet; `make stempel-check` ohne Einheit ohne Stempel; `make umzugsbilanz` ohne Wegfall | teilweise belegt | `make stempel-check` Exit 0 und `make umzugsbilanz` 0 Befunde (beides selbst). `make gates` nicht gefahren (Auftrag, Closure-Lauf). `PASS` der drei Integrationseinheiten ohne Docker nicht nachgefahren; ihr Hash ist gegen den Eingang gültig (V-8) |
| 4 | Review durchgeführt, Report liegt vor | erfüllt | `docs/reviews/2026-12-13-slice-420-review.md`; F-1 bis F-6, F-8 im Kopf bearbeitet (Prüfung unten); F-7, F-9, F-10 gehören der Closure |
| 5 | Doku-Update bei Änderung eines öffentlichen Vertrags | entfällt | Der Diff ändert nur Testkommentare, die Matrix, Stempel und den Review-Report |
| 6 | Closure-Notiz mit Steering-Loop-Lerneintrag | offen (Closure) | §7 leer |
| 7 | Beobachtungs-Register fortgeschrieben, §7 nennt Beleg oder Ausgang | offen (Closure) | nichts im Diff unter `docs/plan/planning/observations/` |
| 8 | Jedes Risiko aus §6 trägt einen Ausgang | offen (Closure) | Vorschläge unten „Risiken aus §6“ |
| 9 | Drei Paarungen von der Wellen-Closure geprüft | offen (Wellen-Closure) | nicht Gegenstand dieses Slice-Laufs |

**Prüfung der DoD gegen „Ausdrücklich NICHT“ (§1) und die Vorgänger-Grenzen:** Keine DoD-Zeile sagt zu, was §1
ausschließt. Punkt 1 verlangt keine Zuordnung für Fälle ohne Kennung (dritter Ausschluss: die Ausnahmen nur zu nennen);
Punkt 2 und 3 verlangen keinen strengen Modus und keine Formprüfung in `make gates` (vierter Ausschluss); kein Fall
wurde umbenannt (fünfter Ausschluss, belegt durch `make umzugsbilanz` und den Vergleich ohne Kommentare); kein anderes
Modul und kein Quellsatz `integration` oder `durchstich` berührt (sechster Ausschluss). Die Fälle, die der Plan
ausschließt (Kommentar ohne Kennung), trägt der Diff nicht nach, soweit ich sie las; was Befund V-5 nennt, ist die
Randlage „die Stelle nennt den Fall“, die Regel 5 der Welle nicht ausschließt. Ein Befund an der DoD selbst: keiner.

**Risiken aus §6** (Ausgang vorgeschlagen, setzt die Closure): (1) Klassen-Tag über Fälle mit verschiedenen
Festlegungen: eingetreten in zwei Klassen (V-1, V-2); die Tags der Fälle sitzen sonst am Fall. (2) Eingang vieler
Einheiten: eingetreten, 5 Test-Einheiten je JDK 21 und 25 (`blf-testing`, `open-iam-access`,
`open-iam-connector-keycloak`, `open-iam-identity`, `open-iam-testing`) und drei Integrationseinheiten; siehe „Kosten“.
(3) Matrix nach Merge veraltet: noch offen, tritt mit dem Merge von slice-418 ein (V-9).

---

## Nur Kommentare (Plan §1, erster Ausschluss;
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5)

Verglichen: je Datei der Quelltext ohne Zeilen- und Blockkommentare und ohne Leerraum außerhalb von Literalen,
`fbd559d84` gegen `18dd67f27`. Ergebnis: 40 von 40 gleich. Damit ist kein Fall umbenannt, keine Assertion, Annotation
oder Literal geändert. Der Implementer fuhr nach der Nacharbeit nur `git diff -U0`; sein Skript scheiterte an
`TenantAllowlistCatalogTest.kt`. Mein Skript verarbeitet diese Datei (Zeichenketten mit `//`, Vorlagen mit
Anführungszeichen) und erkennt eine eingefügte Zeile Code und ein geändertes Zeichen in einer Zeichenkette dieser Datei.
Dateien des Diffs außerhalb von `src/test`, `stempel/` und `docs/`: keine; nichts unter `spec/`, `harness/`,
`tools/repo/solid/`, kein Hauptcode. Kein neues `@Suppress`/`@SuppressWarnings`; keine `slice-`, `ADR-` oder
Befund-Kennung in den neuen Testkommentaren.

## Zahlen des Plans gegen die Basis

`git ls-files` am Basis-Stand: 52 Testdateien mit 261 Fällen unter `blf/testing/blf-testing/src/test`, dazu die
`Vertragsprobe.kt` unter `…/verbraucher` mit einem Fall (53 Dateien, 262 Fälle); keine `.java`-Datei. Gestimmt:
2 Dateien mit 19 Fällen mit `@spec`, 261 gesamt. **Nicht gestimmt:** Der Plan nennt 42 Dateien mit 215 Fällen mit
Kennung im Kommentar und 8 mit 27 ohne; am Basis-Stand sind es **38 Dateien mit 195 Fällen** mit Kennung und **12
Dateien mit 47 Fällen** ohne. Die zweite Zahl hat der Review (F-7) genannt, die erste nicht. Der Plan ist nicht
berichtigt; §7 braucht beide Zahlen nach der Basis.

Fälle ohne Tag im Kopf: 72 (zählbar aus `build/spec-abdeckung/faelle.tsv` und aus den Tags der Klassen): 47 in den 12
Dateien ohne Kennung (`ObjectPortMutationBoundaryTest` 16, `EngineContractsTest` 8, `ManualContractClockTest` 5,
`MemoryDoublesTest` 5, `NumericRecalculationTest` 3, `AuditDrivingViolationTest` 2, `ObjectCommandBoundaryTest` 2,
`RelationPathRecalculationTest` 2 und fünf Dateien mit je einem), 25 in 16 Dateien mit Kennung. Die Aufstellung des
Implementers stimmt in der Zahl; die 25 nannte er „nach Lesung“, ich zähle sie hier auf: `ContractGateTest` 4,
`ObjectPortViolationTest` 3, `DrivingViolationTest` 2, `EntryViolationTest` 2, `ObjectPortDeletionReplayTest` 2,
`TenantAllowlistCatalogTest` 2 (beide Abweichung 3) und je einer in `AuditViolationTest`, `BrokerMessageIntakeTest`,
`ContractReportTest`, `ContractViolationTest`, `EngineContractViolationTest`, `KennungOrderTest`,
`PolicyQueryAnswerViolationTest`, `PolicyQueryViolationTest`, `PolicyViolationTest`, `PseudonymViolationTest`.

Entfallene Kennungen (am Basis-Stand im Text, im Kopf nirgends mehr in der Datei): `ContractGateTest` `SPEC-304`,
`SPEC-441` Nr. 9, `SPEC-500`; `ProcessWorkTest` `SPEC-457`; `RecalculationBlockBaselineTest` `SPEC-001`; als Tag mit
Stelle entfallen außerdem `SPEC-440` Nr. 5 k) (`EmbeddedRelationCommandTest`, ersetzt durch l) und m)), `SPEC-041` g)
(4)
(`ModellKatalogTest`, ersetzt durch `SPEC-384`). Das deckt sich mit dem Review.

## Kosten der Stempel ([ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md), Plan §3)

Der Diff ändert 18 Stempeldateien: 5 Test-Einheiten (`blf-testing`, `open-iam-access`,
`open-iam-connector-keycloak`, `open-iam-identity`, `open-iam-testing`) je `-jdk21`, `-jdk21.abdeckung` und `-jdk25`
(15) und die Integrationseinheiten `integration-blf-archive-postgresql-jdk21`,
`integration-blf-persistence-postgresql-jdk21`, `integration-open-iam-connector-keycloak-jdk21` (3). Das stimmt mit
der Aussage des Implementers und des Reviews überein. Im Wegwerf-Arbeitsbaum ist jeder andere Stempel gegen den Eingang
gültig (46 von 48 übernommen, 2 gefahren), also fehlt keiner, den ein Kommentar in `blf-testing` hätte ändern müssen.
Ob die Stempel aus einem Lauf stammen (`gelaufen` gegen `uebernommen`), steht im Stempel nicht (vier Zeilen); die
Herkunft liegt im Bericht des Laufs und nicht im Diff. Den Beleg `PASS` hält die Stichprobe von `make stempel-check`
für `test-open-iam-access-jdk25`; die übrigen habe ich nicht neu gefahren. `make integration-test` ist nicht Teil
dieser Verifikation (Docker, Auftrag).

## E2E-Auslöser (`SPEC-542` Anm. 10 Nr. 7)

`git diff --name-only fbd559d84 18dd67f27` nennt allein `blf/testing/blf-testing/src/test`, `stempel/`, die Matrix und
den Review. Nr. 7 nennt `referenzanwendung/`, den Rahmen, die Skripte der E2E-Targets; „auch nicht `src/test/` eines
Moduls“. Bestätigt: kein Auslöser, kein E2E-Lauf nötig.

## Nacharbeit der Review-Befunde (geprüft im Kopf)

| Befund | Stand im Kopf |
|---|---|
| F-1 (`SPEC-443` Nr. 7, Altbestand) | behoben: Tag entfernt, KDoc nennt Festlegung und Ist-Stand (`SPEC-443` Nr. 7 verlangt den Entzug für „Werte des Objekts“, der Fall hält den Entzug nach `subjects` fest). Ohne Träger-Nummer, weil keiner besteht |
| F-2 (`SPEC-357` Nr. 2, Quellprofil) | Tag am Fall entfernt, KDoc korrigiert; **aber** das Klassen-Tag `SPEC-357` gilt weiter für diesen Fall (V-1) |
| F-3 (Zahl der Lesungen) | behoben: beide Sätze nennen `SPEC-336` Nr. 4 und „keine Zahl der Lesungen“; der Tag am Fall entfällt, der Fall zählt nicht für `SPEC-336` Nr. 4 |
| F-4 (`SPEC-041` g) (4)) | ersetzt durch `SPEC-384` Nr. 6 c); trägt nur zum Teil (V-3) |
| F-5 (`SPEC-480` Nr. 6 f) (1)) | behoben: zwei Tags, KDoc nennt, was (1) nicht nennt. Die Vertragsfälle `IKR-SC-01/02` stehen am Ende von f), nicht in (1) (INFO in V-6) |
| F-6 (fünf Zuordnungen) | vier nachgetragen (`ContractGateTest` drei Fälle plus Teil-Fall mit `SPEC-081`, `ContractReportTest` ERROR-Fall mit `SPEC-087`, `PolicyViolationTest` ISO-01); der FAIL-Fall von `ContractReportTest` blieb ohne Tag (V-5). Zusätzlich zwei Tags am Verletzungstest, die der Review nicht nannte (`ContractViolationTest` „langsame Verbindung“, `PseudonymViolationTest` „Wiederholung erneuert … nicht“), beide tragen |
| F-8 (`SPEC-440` Nr. 5 k)) | behoben: `l)` und `m)` stimmen mit dem Wortlaut (Schreiben von Objekt, Relationen, Aufträgen, Ereignis; Aufzeichnung der `commandId`); der Rumpf prüft beides |

## Tags gegen Wortlaut (Stichprobe)

**Gelesen (Name, KDoc, Rumpf gegen den Wortlaut): 20 zufällige Fälle (`random.seed(420)` über die 172 am Fall
getaggten) und 20 gezielte (Nacharbeit, die drei schwächsten Zuordnungen, Katalog-Kennung, Fälle mit mehreren Tags,
Klassen-Tags). Dazu rund 30 weitere nach `random.seed(421)` und `422` in den Dateien mit den meisten Tags, in denen ich
Tag, KDoc und Stelle las, den Rumpf nur überflog. Die Stellennummer jedes gelesenen Tags habe ich in
`spec/specification.md` geöffnet.** Daneben habe ich alle
101 verschiedenen Tags der Dateien mechanisch gegen die Spezifikation aufgelöst: alle lösen auf (Absatz, Buchstabe,
Klammer; vier Tags auf eine Zeile der Tabelle der Defaults, zwei auf
[LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) b) und `POL-E2E-019`).
Ergebnis: **von den 40 gelesenen tragen mindestens 33 ohne Vorbehalt, die übrigen tragen knapp oder nur zum Teil
(V-1, V-3, V-6); von den überflogenen fielen V-2 und V-4 auf; 0 widersprechen der Festlegung.**

| Gruppe | Fälle | Festlegung (Wortlaut gelesen) | Urteil |
|---|---|---|---|
| 20 zufällige (`AuditPruefoperationTest` 66, 97, 600; `OperatorBindingOperationsTest` 60, 78, 426, 452; `PseudonymSchluesselstandTest` 38, 220; `PseudonymSiegelTest` 404; `TenantAllowlistCatalogTest` 155, 218, 252; `BrokerMessageIntakeTest` 152; `PolicyQueryViolationTest` 122; `RecalculationAuthorsTest` 24; `AuditIssuerKeyRecordTest` 158; `StoredAuditVerifierTest` 184; `ContractGateTest` 164; `RecalculationBlockBaselineTest` 121) | 20 | `SPEC-222` Nr. 3, Nr. 4 b), e), f), g), h), Nr. 5; `SPEC-357` Nr. 2, 3, 5, 6, 7 c); `SPEC-366` Nr. 3 b); `SPEC-236` Nr. 4 b), d), Nr. 7 d); `SPEC-441` Nr. 2 g); [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) b); `SPEC-336` Nr. 1, 4, 5; `SPEC-429` Nr. 9 c); `SPEC-299` Nr. 2 c); `SPEC-386` Nr. 8 b), Nr. 9 a) (2); `SPEC-445`; `SPEC-081` | tragen, 20; knapp: `SPEC-357` Nr. 2 am Zugangsfall (Nr. 2 nennt „je `targetId` höchstens eine Bindung“ und den `adapterType`, nicht den Zugang) |
| Nacharbeit F-1 bis F-8 | `ObjectPortDeletionReplayTest` (2 Fälle), `OperatorBindingAdoptionTest` (Quellprofil), `TenantAllowlistCatalogTest` 312, 344, `ModellKatalogTest` (`SPEC-384` Nr. 6 c), Nr. 4 e), Nr. 3), `AuditIssuerKeyRecordTest` Fall 1, `EmbeddedRelationCommandTest`, `ContractGateTest` (vier), `ContractReportTest` (zwei), `PolicyViolationTest` ISO-01, `ContractViolationTest`, `PseudonymViolationTest` | `SPEC-443` Nr. 7, `SPEC-357`, `SPEC-336` Nr. 4, `SPEC-384` Nr. 3, 4 e) (4), 6 c), `SPEC-480` Nr. 6 f), `SPEC-440` Nr. 5 l), m), `SPEC-299` Nr. 2 c), `SPEC-081`, `SPEC-087` | tragen; knapp bzw. nur zum Teil: `SPEC-384` Nr. 6 c) (V-3), Klassen-Tag `SPEC-357` (V-1) |
| die drei schwächsten Zuordnungen unter `SPEC-299` Nr. 2 c) | „Rückführung mit bisheriger Fixture“, „Laufzeit prüft Existenzaussagen“, „Verwahrung ohne Bestätigung besteht die Fälle“ | `SPEC-299` Nr. 2 c) („Prüft ein Fall nur einen Teil seiner Zeile … nennt der Bericht den Teil … als `teil`“) | die ersten beiden tragen (beide prüfen den `teil`-Vermerk im Bericht, einmal mit und einmal ohne die Beobachtung); der dritte trägt nur mittelbar, die Festlegung liegt in `SPEC-236` Nr. 1 b) (V-6) |
| Klassen-Tags (acht Dateien) | `BackgroundWorkOwnershipTest` (4), `EmbeddedRelationCommandTest` (1), `HelpersVisibilityTest` (1), `ModelRecalculationTest` (4), `ObjectPortBlockDeletionTest` (2), `OperatorBindingAdoptionTest` (3), `ProcessInstanceQueriesTest` (1), `RestoreNoticeTest` (2) | `SPEC-486` Nr. 4, `SPEC-440` Nr. 5 l), m), `SPEC-299` Nr. 2 e), `SPEC-386` Nr. 4 e), `SPEC-441` Nr. 6 i), `SPEC-357`, `SPEC-491`, `SPEC-428` Nr. 6 | sechs Dateien tragen für jeden Fall; zwei nicht ganz (V-1, V-2) |
| weitere rund 30, überflogen (seed 421/422 und `BrokerMessageIntakeTest`, `RecalculationCatchupTest`, `RecordProbeTest`, `RulePackageRejectionTest`, `RuleActivationRejectionTest`, `ProcessWorkTest`, `PseudonymKeyStoreTest`, `PseudonymTypesTest`, `KennungOrderTest`, `StoredAuditVerifierTest` 155, 349, `PseudonymSiegelTest` 133, 158) | rund 30 | `SPEC-402` Nr. 3 c), e), g), h), `SPEC-429` Nr. 6, `SPEC-454` Nr. 4, 7, `SPEC-486` Nr. 1, `SPEC-462` Nr. 6 e), `SPEC-441` Nr. 9, `SPEC-446` Nr. 2, `SPEC-236` Nr. 3, 5, 7 a), b), `SPEC-484` Nr. 3, `SPEC-222` Nr. 4 b) | tragen, bis auf eine: `StoredAuditVerifierTest` „Governance-Rohformen … Projektionsbytes“ (V-4) |

## Die drei Abweichungen und die Fälle ohne Tag

**Abweichungen (Kommentar nennt Festlegung und Ist-Stand, kein Tag):** `SPEC-443` Nr. 7
(`ObjectPortDeletionReplayTest`, Altbestand), `SPEC-357` Nr. 2 (`OperatorBindingAdoptionTest`, Quellprofil `ghost`),
`SPEC-336` Nr. 4 (`TenantAllowlistCatalogTest`, zwei Fälle). Ich habe jede gegen den Wortlaut gelesen: Nr. 7 nennt
„Werte des Objekts“ und keinen Altbestand ohne Werte; Nr. 2 nennt den Programmfehler bei `csv`, `successfactors` oder
einer Kennung, die nichts nennt, und weder den Code `OPERATOR_BINDING_INVALID` noch den Fall einer Quellbindung mit
unbekanntem `adapterType`; Nr. 4 nennt die Schlüsselhistorie und keine Zahl der Lesungen. Die Aufstellung stimmt. Die
Kommentare schreiben die Festlegung ohne Träger-Nummer; einen Träger gibt es nicht (Review), das ist kein Befund.

**Die 72 Fälle ohne Tag:** 47 in zwölf Dateien ohne Kennung (der Plan schließt sie aus), 25 in Dateien mit Kennung
(Aufzählung oben). Von den 25 sind 13 Selbstprüfungen der Verletzungstests („jede eingespielte Verletzung ist
verbaut“, „der Port einer Verletzung folgt dem Präfix“) ohne Aussage der Spezifikation; drei sind die Abweichungen 1
und 3; vier stehen in `ContractGateTest` (Portkataloge, Modulvertragsfälle, doppelte Kennung, Adapter mit Prüfung des
Geltungsraums); einer ist der FAIL-Fall von `ContractReportTest`, einer die „Fehlersteuerung“ von
`ObjectPortViolationTest` (beide V-5); einer der Kontrollfall von `KennungOrderTest`; einer
der Rollback-Fall von `ObjectPortDeletionReplayTest` (Nr. 7 nennt das Löschen mit Erfolg; „Eine Abweisung rollt alles
zurück“ steht in `SPEC-440` Nr. 5, ohne Kennung im Basistext); einer der Fall `BrokerMessageIntakeTest`
„gleichzeitige Brokerprüfungen“. **Verpasste Zuordnungen, die der Plan nicht ausschließt, stehen in V-5.**

## Rückführung von `main` (`git merge-tree --write-tree HEAD main`)

Gegen `main` (`e48b8c729`): konfliktfrei. `main` hat seit der Basis allein
`docs/plan/planning/done/wave-011-testabdeckung.md`,
einen Slice in `open/` und `.claude/commands/implement-slice.md` geändert (nicht dieser Slice); keine Testquelle, kein
Stempel, keine Matrix. Die Stempel bleiben nach dem Merge gültig. Simuliert gegen den Zweig `slice-418`
(`git merge-tree --write-tree --name-only HEAD slice-418`): **ein Konflikt in `docs/developer/spec-abdeckung.md`**
(beide
Seiten schreiben die Matrix; wird neu erzeugt, nie von Hand). `wave-011-testabdeckung.md` mischt ohne Konflikt. Beide
Zweige ändern die Stempel `test-blf-testing-jdk21`, `test-blf-testing-jdk21.abdeckung` und `test-blf-testing-jdk25`;
`git merge-tree` mischt sie ohne Konflikt, der Merge-Treiber behält die eigene Seite, die Stempel sind danach ungültig
und werden von `make test` neu geschrieben. Ob die vier weiteren berührten Einheiten (`open-iam-access`,
`-connector-keycloak`, `-identity`, `-testing`) ungültig werden, hängt davon ab, ob ihr Klassenpfad die Testquellen von
`blf-catalog`, `blf-process` oder `blf-security` nennt; das habe ich nicht gerechnet. Zweige zu slice-423, slice-334 und
slice-424 gibt es in diesem Repository nicht, ich konnte sie nicht simulieren.

---

## Befunde

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Das Klassen-Tag `@spec SPEC-357` von `OperatorBindingAdoptionTest` gilt für jeden Fall der Klasse ([ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 e)), auch für „unbekannte Quellprofile werden abgewiesen, bevor sie einen Wert belegen“. Dessen KDoc sagt jetzt zu Recht, `SPEC-357` Nr. 2 kenne „weder diesen Fall noch den Code“; die Matrix zählt den Fall trotzdem als Nachweis für `SPEC-357` (25 Fälle). F-2 des Reviews ist am Fall behoben, am Klassen-Tag nicht | Review F-2; [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 e), Gegenseite „ein Tag an der Klasse behauptet für jeden Fall“ | `OperatorBindingAdoptionTest.kt` · Klassen-KDoc `@spec SPEC-357`; Fall `unbekannte Quellprofile werden abgewiesen bevor sie einen Wert belegen` | ja — `build/spec-abdeckung/faelle.tsv` nennt den Fall mit `SPEC-357` | Klassen-Tag über gemischte Fälle (Fall ohne Festlegung unter dem Tag) |
| V-2 | LOW | Das Klassen-Tag `@spec SPEC-386 Nr. 4 e)` von `ModelRecalculationTest` gilt für alle vier Fälle. Zwei davon („ein Vermerk des Attributs weist die Erstbestimmung ab“, mit und ohne portablen Zugang) prüfen den Nachweis der Erstbestimmung gegen einen Vermerk; Nr. 4 e) nennt den Vermerk nicht, die Stelle steht in `SPEC-441` Nr. 6 i) („Nachweis der Erstbestimmung“ liest Vermerke über den portablen Zugang, ohne ihn nur `TypedValue`). Der Basistext nannte nur Nr. 4 e) | [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 e); Regel 3 der Welle | `ModelRecalculationTest.kt` · Klassen-KDoc; Fälle 2 und 3 | ja — Lesen von `SPEC-386` Nr. 4 e) und `SPEC-441` Nr. 6 i) gegen die Fälle | Klassen-Tag über gemischte Fälle |
| V-3 | LOW | `ModellKatalogTest` „Aktivierungsform wird erst nach Mandant, Identität und regulärer Erlaubnis offengelegt“ trägt `SPEC-384 Nr. 6 c)`. c) deckt die Abweisung bei zugeordneter, nicht vorhandener Identität (Schritt 2 des Falls); der Teil „Recht vor den Feldern“ (`ACCESS_DENIED` vor `SCHEMA_VALIDATION_FAILED`) steht in `SPEC-041` g) (4) („geprüft vor den Inhalten“). Die Nacharbeit zu F-4 ersetzte den Tag, statt ihn zu ergänzen | Review F-4 | `ModellKatalogTest.kt` · `@spec SPEC-384 Nr. 6 c)` | ja — Lesen von `SPEC-384` Nr. 6 c) und `SPEC-041` g) (4) | Tag trägt nur einen Teil des Falls |
| V-4 | LOW | `StoredAuditVerifierTest` „beide gespeicherten Governance-Rohformen führen zu festen Projektionsbytes“ trägt `SPEC-222 Nr. 4 b)` (verifiziert die Kette, `OK`). Die Festlegung der Projektion („Hashprojektion von `governance.before` und `after`“, leere Listen und Objekte fehlen) steht in `SPEC-314` Nr. 4 c) (Verweis auf `SPEC-123`); der Fall hält die Bytes fest. Tag stammt aus dem Basistext (Nr. 4 b)); trägt nur den Verifikationsteil | [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5 | `StoredAuditVerifierTest.kt` · `@spec SPEC-222 Nr. 4 b)` am Fall | ja | falsche Stellennummer (Randlage) |
| V-5 | LOW | Fälle derselben Form wie getaggte, ohne Tag und im Review (F-6) benannt oder in der Matrix leicht zu erkennen: (a) `ContractReportTest` „ein Fall mit Ausnahme des Adapters ist FAIL mit dem Namen der Ausnahme“, F-6 nannte beide Fälle, getaggt ist nur der ERROR-Fall (`SPEC-087`: „Eine verletzte Testaussage bleibt FAIL“); (b) `ObjectPortViolationTest` „fehlende Fehlersteuerung steht bei genau den abhängigen Szenarien“ prüft die `teil`-Vermerke wie „Rückführung“, „Laufzeit“ und ISO-01, die `SPEC-299` Nr. 2 c) tragen; (c) `ContractGateTest` „die Modulvertragsfälle tragen keinen Teil-Vermerk“ (c) nennt den `teil`-Vermerk). Zu (a) liefert die Nacharbeit keinen Grund für das Auslassen; zu (b), (c) gilt der dritte Ausschluss des Plans nur, wenn der Basistext keine Kennung nennt, und die Review-Regel 5 nennt „die Stelle nennt den Fall“ | Welle-011 §5 Regel 5; Review F-6 | `ContractReportTest.kt`, `ObjectPortViolationTest.kt`, `ContractGateTest.kt` · Fallnamen wie genannt | ja — `build/spec-abdeckung/faelle.tsv` zeigt sie ohne Kennung | vergessene Zuordnung |
| V-6 | INFO | (a) „eine Verwahrung ohne Bestätigung der Vernichtung besteht die Fälle von `PseudonymKeyProvider`“ trägt `SPEC-299` Nr. 2 c) („Ein Fall besteht bei Erfüllung des Vertrags“); die Festlegung, die der Fall hält, steht in `SPEC-236` Nr. 1 b) (`PENDING` allein bei einer Umsetzung, die den Betreiber vernichten lässt; `PKP-CT-04`). Trägt nur mittelbar. (b) Der Tag `@spec SPEC-480 Nr. 6 f) (1) Vertragsfälle IKR-SC-01 und IKR-SC-02` in `AuditIssuerKeyRecordTest` Fall 1: Die Szenarien stehen am Ende von f), nach (5), nicht in (1) | [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5, Grenze 1 | `PseudonymViolationTest.kt`, `AuditIssuerKeyRecordTest.kt` | ja | Tag trägt nur mittelbar |
| V-7 | LOW | Plan §1 nennt 42 Dateien mit 215 Fällen mit Kennung im Kommentar und 8 Dateien mit 27 Fällen ohne Kennung; am Basis-Stand sind es 38 mit 195 und 12 mit 47 (Summe 261 stimmt). Der Review (F-7) nannte die zweite Hälfte, der Plan ist nicht berichtigt, §7 trägt die Vorlage. §7 braucht je Datei den Grund für die 47 und die Aufstellung der 25 (Auflage an die Closure; Aufstellung oben) | Welle-011 §5 Regel 6; Plan §1, §7 | `docs/plan/planning/in-progress/slice-420-…md` · §1 und §7 | ja — Zählung der Basis (`git ls-files`, `git grep`) | Zahl im Plan gegen den Bestand falsch (offen) |
| V-8 | LOW | `make gates` und `make integration-test` sind weder im Plan noch im Review belegt und nicht Teil dieser Verifikation (Auftrag). Gefahren und grün sind die Gates, die ein Kommentar berühren kann. Die Herkunft der Stempel (`gelaufen`, `uebernommen`) steht nicht im Stempel; die Stichprobe von `make stempel-check` fuhr `test-open-iam-access-jdk25` und bestand. Dass die Stempel der drei Integrationseinheiten aus einem Lauf stammen (`AGENTS.md` §3.8), belegt allein `make integration-test` mit Docker, das die Closure fährt | Plan §2 Punkt 3; `AGENTS.md` §3.8 | `stempel/integration-*` | nein — `make gates` und `make integration-test` auf dem Stand, der nach `main` geht | Gate-Beleg steht aus (an der Closure) |
| V-9 | INFO | Rückführung (siehe oben): gegen `main` konfliktfrei; nach slice-418 Konflikt in der Matrix (neu erzeugen) und ungültige Stempel `test-blf-testing-jdk21`, `….abdeckung`, `-jdk25` (und möglicherweise weitere); danach `make spec-abdeckung`, `make test` und `make gates`. Punkt 2 der DoD („nach dem letzten Merge von `main`“) gilt erst danach | Plan §2 Punkt 2, §6 dritter Punkt | `docs/developer/spec-abdeckung.md`, `stempel/` | ja — `git merge-tree` | Rückführung nach Basiswechsel |
| V-10 | INFO | §7 muss die Ausnahmen mit Datei nennen (DoD Punkt 1): die entfallenen Kennungen (`ContractGateTest` `SPEC-304`, `SPEC-441` Nr. 9, `SPEC-500`; `ProcessWorkTest` `SPEC-457`; `RecalculationBlockBaselineTest` `SPEC-001`), die Tags, die nicht mehr stehen (`SPEC-440` Nr. 5 k), `SPEC-041` g) (4)), die drei Abweichungen, die 72 Fälle ohne Tag und die Ausnahmen aus V-1 bis V-5, wenn der Planner sie nicht im Slice schließt | DoD Punkt 1 | Plan §7 | ja | DoD-Ausnahme ohne Eintrag (Auflage an die Closure) |

Keine Befunde der Klassen „Kommentar widerspricht der Festlegung“ und „Stelle nicht auflösbar“ in den gelesenen und
überflogenen Fällen und in den 101 Tags. **Klasse, die wiederkehrt:** „Klassen-Tag über gemischte Fälle“ und „Tag
trägt nur einen
Teil“ (Review F-2, F-4, F-5, F-8; hier V-1 bis V-4): Die Nacharbeit hat die Tags an den Fällen korrigiert, die der
Review nannte, nicht die Klassen-Tags der Dateien mit mehreren Klassen von Fällen. **Vorschlag zur Abdeckung statt
Einzelkorrektur** (der Implementer schließt es vor der Closure): alle acht Klassen-Tags (Liste oben) gegen jeden
ihrer Fälle noch einmal lesen und den Tag an den Fall setzen, der ihn trägt; V-1 und V-2 sind die zwei Dateien, in
denen das nicht gilt.

**Offene Punkte aus dem Review (nennen, nicht lösen):** F-7 (jetzt V-7), F-9 (der Hinweis zum Verbraucher-Projekt
betrifft `iam/testing/open-iam-testing/verbraucher/…/Vertragsprobe.kt`, nicht den Fall unter `blf/`), F-10 (Kosmetik
zu `PseudonymSchluesselstandTest` und `ModellKatalogTest`). Die Träger der drei Abweichungen legt der Planner an.

**Vorschläge für den Lerneintrag der Closure-Notiz (nicht gesetzt):** (1) Ein Klassen-Tag ist die billigste Form und
die unschärfste: Wer einen Fall im KDoc aus der Festlegung nimmt, muss den Klassen-Tag mitlesen (V-1). (2) Die Zahlen
in §1 haben den Bestand an einer Stelle nicht gehalten (V-7); die Messung am Start trägt die Zeile „Dateien ohne
Kennung“, nicht „Dateien mit Kennung“. (3) Der Vergleich ohne Kommentare gehört in ein Skript, das Zeichenketten mit
Vorlagen verarbeitet; `git diff -U0` allein belegt nicht, dass nur Kommentare geändert sind.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 (V-1) |
| LOW | 6 (V-2, V-3, V-4, V-5, V-7, V-8) |
| INFO | 3 (V-6, V-9, V-10) |

## Verdikt

**Konform mit Auflagen.** Der Diff tut, was der Plan nennt, und nicht mehr: Nur Kommentare (40 von 40 Dateien gleich
ohne Kommentare, auch die Datei, an der das Skript des Implementers scheiterte; 2309 gegen 2309 Fälle, `make
umzugsbilanz` 0 Befunde), `make spec-abdeckung` Exit 0 ohne Befund und mit unveränderter Matrix, `make stempel-check`
und
`make solid-check` grün, kein E2E-Auslöser, keine Datei außerhalb von `src/test`, `stempel/` und `docs/`. Die Nacharbeit
zu F-1 bis F-6 und F-8 ist im Kopf umgesetzt und widerspricht der Festlegung nicht mehr. Von 40 gelesenen Fällen trägt
keiner nicht; sieben tragen knapp oder nur zum Teil. Offen sind die Punkte, die an der Closure entstehen (§7,
Notiz, Register, `make gates`, Integrationslauf) und die Tags aus V-1 bis V-5, die der Implementer vor der Closure
schließt (Regel des Nutzers ab 2026-12-13).

Auflagen (in dieser Reihenfolge, vor dem Merge nach `main`): (1) V-1 bis V-5 am Tag oder KDoc schließen, mit Blick auf
alle acht Klassen-Tags, ein Kommentar, kein Code; dann Matrix und Stempel nicht von Hand neu erzeugen (`make
spec-abdeckung`, `make test`); (2) §1 auf 38/195 und 12/47 berichtigen, §7 mit den Ausnahmen aus V-10 und den Zahlen
je Datei füllen, Closure-Notiz und Register; (3) `make gates` und `make integration-test` auf dem Stand, der nach
`main` geht; nach dem Merge von slice-418 die Matrix neu erzeugen und die Stempel von `blf-testing` neu schreiben
lassen (V-9).

Der Report ist ein Lauf-Beleg (dieser Diff, dieser Stand, dieses Modell, dieses Verdikt) und ersetzt weder die
Validierung gegen den Bedarf noch den Review. Es folgt keine Nachschau dieses Verifiers.

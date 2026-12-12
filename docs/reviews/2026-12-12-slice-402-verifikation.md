# Verifikation: slice-402 — 2026-12-12

**Gegenstand:** slice-402, Zweig `slice-402`, Stand `987908a20` (Basis `6094ebf52`). `987908a20` ändert gegenüber
`a7f9dab24` allein drei Stempel der Referenzanwendung. Die Nacharbeit des Reviews steckt in `1cb08335a` und
`a7f9dab24`.

**Prüfgrundlage:** DoD, §1 und §3 des Plans, der Nachtrag in §3 von slice-395,
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
[ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md) Nr. 2,
[ADR-0109](../plan/adr/0109-umzugsbilanz-als-gate.md), `SPEC-542` Anm. 10 Nr. 1 a), `SPEC-544` Anm. 11 und das Review
von slice-402 (F-1 bis F-4, I-1 bis I-6).

**Modell:** claude-opus-5-5 · **Rolle:** Verifier

## Läufe (selbst gefahren)

Alle Läufe mit `systemd-run --user --scope -q -p MemoryMax=…` und `timeout`. Kein `make gates`, kein `make test`,
keine Durchstiche.

- `bash tools/repo/umzugsbilanz.sh` auf `987908a20`: Exit 0. Referenz `main`, Basis `6094ebf52`, Fälle der Basis
  1975, des Arbeitsbaums 1979, bilanzpflichtig 14, Befunde 0, Befunde des Aufbaus 0, Hinweise 0.
- `make stempel-check` auf `987908a20`, ohne Docker: Exit 0, „Selbstprobe und Stempel gueltig“. Es nennt drei
  Integrationseinheiten mit ungültigem Stempel: `integration-blf-archive-postgresql-jdk21`,
  `integration-blf-persistence-postgresql-jdk21` und `integration-open-iam-connector-keycloak-jdk21` (V-1).
- `:blf-testing:test --rerun` mit den fünf neuen Testklassen, ohne `openiam.stempel.lauf`. So schreibt der Lauf keinen
  Stempel. Ergebnis: Exit 0, `OperatorBindingAdoptionTest` 3, `PseudonymKeyStoreTest` 2, `RulePackageRejectionTest` 2,
  `TenantAllowlistCatalogTest` 15 (9 `@Test` und 6 dynamische Fälle der Fabrik) und `RuleActivationRejectionTest` 1.
  Alle sind grün, keiner ist übersprungen. Das sind 17 `@Test` und eine `@TestFactory`, wie §3 sagt. Ein erster
  Lauf mit `openiam.stempel.lauf` übersprang den Task, weil sein Stempel passte. Er belegt also nichts.
- Eigene Mutationen im Wegwerf-Arbeitsbaum `../open-iam-v402-mut` des committeten Stands `987908a20`. Je Mutation fuhr
  ein Lauf der betroffenen Klasse mit 6G. Danach wurde der Arbeitsbaum entfernt (`git worktree list` nennt ihn nicht
  mehr). Beide Mutationen stehen nicht in der Tabelle des Implementers.
  - A: In `TenantAllowlist` entfällt die Prüfung `if (!initialized()) throw … NOT_INITIALIZED`. Rot wird
    `TenantAllowlistCatalogTest` „Mandanten gesperrt, geloescht und getrennt“ (1 von 15).
  - B: `RecordPseudonymKeyStore.read` filtert nicht mehr auf `requiredMac`. Rot wird `PseudonymKeyStoreTest` „MAC
    Leser behält gebrauchte Kennungen über erneute Komposition und Mandantengrenze“ (1 von 2).
- Lauf-Disziplin: Vor dem ersten Gradle-Lauf zeigte `pgrep -ax make` ein laufendes `make gates`, später ein
  `make durchstich` eines anderen Arbeitsbaums (Verifikation von slice-394). Die Läufe hier waren je ein einzelner
  Gradle-Prozess unter 8G bzw. 6G. Es gab keinen Abbruch und keinen Speicherengpass.

## Belege des Implementers (gelesen)

- `make-gates3.log`: Die Coverage aller 22 Module ist PASS. Die Umzugsbilanz ist PASS mit 14 bilanzpflichtigen
  Fällen, wie in meinem Lauf. `stempel-check` meldet „Selbstprobe und Stempel gueltig“ und nennt dieselben drei
  ungültigen Integrationsstempel. Das Log selbst nennt keinen Exit-Code. Den Nachweis trägt
  `.harness/state/gates-passed.head` = `a7f9dab24` mit `gates-passed.diffsha` = `8d343809…`, und das ist der Hash des
  heutigen Arbeitsbaums auf `987908a20` (`tools/harness/working-tree-hash.sh`). `make gates` lief also grün auf
  `a7f9dab24` samt den Stempeln, die `987908a20` committet. `main-gates.log` (Stand `main`) nennt keinen ungültigen
  Integrationsstempel. Die drei kommen also aus diesem Diff.
- `mut/ergebnis.txt` und `M01.log` bis `M18c.log`: 18 Mutationen sind im Unit-Fall rot, auf `4ce555601`. Dazu kommen
  die drei grünen Zwischenstufen M11, M18 und M18b, die §3 offen nennt. Jede Log-Zeile stimmt mit der Tabelle
  „Mutationen“ überein.
- `K0.log` bis `K2.log`: `TenantAllowlistPostgresTest` gegen PostgreSQL im Wegwerfbaum auf `1cb08335a`. Ohne
  Mutation ist er grün (K0). Mit `{ true }` statt `initialized::get` wird „Mandanten gesperrt …“ rot (K1,
  `AssertionFailedError` in `assertCode`). Mit leeren Altschlüsseln wird „Gemischter Altbeleg …“ rot (K2,
  `BlfException`). Das bestätigt die zweite Tabelle in §3. Den Wegwerfbaum `../open-iam-s402-mut` gibt es nicht mehr.

## Befunde des Reviews

- **F-1 behoben.** §3 führt eine Durchsicht aller 18 Quellfälle auf Zusicherungen über `Basiskomposition`. Die vier
  Fälle mit Verdrahtung bleiben mit voller Prüfung im Durchstich. Das sind die zwei Fälle von `NeuberechnungTest` (die
  Datei ist im Diff unberührt), „Mandanten gesperrt …“ und „Gemischter Altbeleg …“. slice-395 §3 führt sie wortgleich
  als Träger. Die Verdrahtung belegen K1 und K2.
  Eigene Durchsicht der 14 entfernten Fälle gegen den Quelltext der Basis:
  - `OperatorBindingPostgresTest` (3), `PseudonymKeyStoreDurchstichTest` (2) und `RuleActivationPostgresTest` (1)
    bauen `AdoptOperatorBindings`, `RecordPseudonymKeyStore`/`PseudonymSealBinding` bzw. über `Scene` den
    `RulePackageCatalog` direkt. Keiner ruft `Basiskomposition`.
  - Die acht entfernten Fälle von `TenantAllowlistPostgresTest` nutzen aus der Komposition `allowlistPort`, `rules`,
    `auditChain`, `lease` und `INSTALLATION_ID`. Was davon Verdrahtung ist, halten verbliebene Fälle. Die Bindung des
    Katalogs an dieselbe `TenantAllowlist` hält „Auditfehler rollt Liste zurueck …“: Die Sperre der meldenden Instanz
    macht deren Aktivierung `RULE_PACKAGE_NOT_APPROVED`, ein Katalog mit fremder Liste aktivierte. Das Schreiben in
    die Kette der Komposition halten derselbe Fall und „ungueltiger Auditwert …“ über `auditChain`. Den Katalog ohne
    Zwischenspeicher hält „parallele Loeschung …“ (Zähler 1, dann 2, und die Löschung wird sichtbar). Die Uhr der
    Komposition prüfte schon die Quelle nicht: `validUntil = NOW - 1 s` ist auch unter der Systemuhr abgelaufen.

  **Kein noch entfernter Fall behält eine Zusicherung über `Basiskomposition` ohne Halter.**
  Zu den Rest-Zellen: 13 der 14 Zeilen von „Fall → Ziel“ nennen Halter, die prüfen, was die Zeile ihnen zuschreibt.
  Eine Zeile behauptet mehr, als ihr Halter prüft (V-2).
- **F-2 behoben.** Die Zeile `make test` in `harness/README.md` nennt jetzt „Audit, Freigabe“.
  `docs/developer/bauen-und-testen.md` nennt die fünf Klassen, ihre Welten und die gebundenen Doubles. Es sagt auch,
  dass `make durchstich` die Verdrahtung prüft. Betreiberbindung und Siegel stehen nur in `bauen-und-testen.md`, nicht
  in der Zeile der Sensor-Tabelle. Die Zeile ist ohnehin eine Stichwortliste, deshalb kein Befund.
- **F-3 behoben.** Der Parameter `legacyKeys` von `app()` hat wieder Aufrufer, „Gemischter Altbeleg …“ ruft ihn
  zweimal mit Wert.
- **F-4: Die Begründung ist mit
  [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
  Nr. 2 c) vereinbar.** §3 begründet den Unterschied jetzt. `ChainedAuditWriter` und `StoredAuditVerifier` stehen
  hier als Umsetzung der Ports `AuditWriter`/`AuditVerifier` aus `blf-api` (`SPEC-440` Nr. 6). Für diese Ports führt
  das Testkit weder Vertragsfälle noch ein gebundenes Double. Der Bestand bindet `DefaultCommandLedger` aus
  `blf-security` in `EngineWorld` und `ObjectPortKernelFixture` ebenso. Die neuen Katalog-Klassen importieren aus
  `blf-security` allein `StoredAuditVerifier` (`KatalogWelt`); den Schreiber bringt `SatzWelt`. Policy, Engine,
  Compiler und Komposition binden sie nicht. Die sechs Fälle, die an slice-395 gingen, binden dagegen
  Entscheidungslogik eines anderen Moduls. Nr. 2 c) und `SPEC-542` Anm. 10 Nr. 1 a) definieren „Fachmodul“ für den
  Kern nicht. Die ADR nennt in Z. 53 „Fachmodul der Anwendungsschicht“
  ([ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)).
  Die Lesart des Plans ist deshalb vertretbar
  und keine Abweichung. Eine Schärfung ist Sache des Architect, falls die Frage wiederkehrt (Nachtrag 4).
- **I-6 behoben.** Die Zellen in slice-395 nennen jetzt „Modellkatalog, Compiler, `app.policy.check` (`blf-policy`)“
  bzw. „Modellkatalog, `app.policy.decide` (`blf-policy`), Objektport, Audit der Komposition“.

## DoD

1. **Fälle in `make test` gegen Fakes, aus `durchstich` entfernt: erfüllt für 14 von 18, Wortlaut offen (V-3).** Die
   18 Unit-Fälle laufen grün (eigener Lauf, siehe oben). Die Fakes sind die gebundenen Doubles der Test-Fixtures, je
   an ihre Vertragsfälle gebunden (`MemoryContracts`, `PseudonymContracts`). Eigene Umsetzungen gibt es nur für Ports
   ohne Vertragsfälle, wie I-2 des Reviews prüfte. 14 Quellfälle sind aus dem Quellsatz entfernt
   (Umzugsbilanz: bilanzpflichtig 14). Vier bleiben nach der Nacharbeit zu F-1 mit Träger slice-395 im Durchstich. Die
   DoD-Zeile sagt weiterhin „jeder Fall der Liste … ist aus dem Quellsatz `durchstich` entfernt“.
2. **Kein Verlust beim Umzug: erfüllt, mit V-2 an einer Rest-Zelle.** §3 nennt je Fall Quelle, Ziel und
   Zusicherungen. Die Umzugsbilanz ist PASS (eigener Lauf). Je Fall ist eine Mutation im Unit-Fall rot (Logs M01 bis
   M18c, eigene Mutationen A und B). Für die Verdrahtung gibt es zwei Mutationen im Durchstich (K1, K2). Ob dieselbe
   Mutation den Durchstich-Fall rot machte, ist nicht beobachtet, nur aus gleichen Zusicherungen erschlossen. Die
   Durchstiche fahren in dieser Rolle nicht (
   [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)
   Nr. 3 a)).
3. **`make gates` grün: erfüllt** auf `a7f9dab24` plus den Stempeln von `987908a20`. Nachweis ist
   `gates-passed.head`/`diffsha` (siehe oben). Die Läufe der Closure nach
   [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) §Übergang sind offen. Der Diff berührt
   `referenzanwendung/src/durchstich/` und `blf/testing/`, keine umgestellten Adapter, also fahren die Durchstiche.
   Dazu kommt V-1.
4. **Review: erfüllt.** `docs/reviews/2026-12-12-slice-402-review.md`, Rollenwechsel ohne Self-Review.
5. **Doku-Update: erfüllt** (F-2).
6. bis 9. **Closure-Notiz, Register, Risiken, Paarungen: offen, Sache der Closure** (Nachträge unten).

Abgleich der DoD mit „Ausdrücklich NICHT“: Keine Zeile sagt etwas zu, das §1 ausschließt. Der Diff ändert keinen
Hauptcode (`git diff --stat`: Testquellen, eine `testImplementation`-Kante, Doku, Stempel). Die vier Unit-Fälle zu
den verbliebenen Durchstich-Fällen sind umgezogene Fälle, keine neuen.

## Befunde der Verifikation

### V-1 — Drei Integrationsstempel ungültig (DoD 3, Closure)

`make stempel-check` nennt `integration-blf-archive-postgresql-jdk21`, `integration-blf-persistence-postgresql-jdk21`
und `integration-open-iam-connector-keycloak-jdk21` ohne gültigen Stempel. Auf `main` (`main-gates.log`) nennt es
keine. Die Eingänge haben sich durch die Änderung an `blf-testing` geändert. Nach §Übergang von
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) ist das ein Befund. An der Closure fährt
`make integration-test`, die Stempel werden committet, und danach nennt `make stempel-check` keine Einheit mehr.

### V-2 — Rest-Zelle nennt einen Halter, der die Kettenprüfung nicht hält (LOW)

Zeile „Abweisung nennt changedBy oder system und die Version des weiter geltenden Stands“ in „Fall → Ziel“. Der
Quellfall prüfte nach dem Weg durch PostgreSQL die Kette des Mandanten mit `StoredAuditVerifier` (`OK`, ohne Befund).
Er war der einzige Fall im Quellsatz `durchstich`, der eine von der Komposition geschriebene Kette prüft
(`git grep verifyChain` auf `6094ebf52` und `987908a20`). Die Rest-Zelle nennt
`PersistenzVertragsfaelleTest` „AuditLog erfüllt den Persistenzvertrag“ und „ungueltiger Auditwert …“. Der erste fährt
`AuditLogContract` mit `PERS-CT-01`, `PERS-CT-07` und `ISO-06` (Abbruch, keine Verzweigung, getrennte Ketten), aber
keine Hash- und Feldtreue. Der zweite prüft keine Kette. Den Rest hält in der Sache
`AuditSupplementIntegrationTest` „alle Ergänzungen behalten Bytes und exakte Fachwerte in beiden PostgreSQL-Ketten“.
Der Fall vergleicht Entwurf, Inhalt und `eventHash` nach dem Weg durch PostgreSQL, auch für die Vektoren
`allowlist` (`allowlistChange`) und `rejections` (`reasonCode`). Es geht keine Zusicherung verloren, aber die Zelle
nennt den falschen Halter. Korrektur: den Fall in die Zelle aufnehmen. Das Gate prüft nur, ob der genannte Fall
existiert, nicht, was er hält. Die Klasse ist „Rest-Zelle behauptet mehr, als ihr Halter prüft“, nicht
„Abdeckung beim Umzug verloren“.

### V-3 — DoD-Zeile 1 sagt mehr zu, als der Slice nach F-1 liefert (LOW)

Nach §3 bleiben vier der 18 Quellfälle zusätzlich im Durchstich. DoD 1 verlangt weiterhin, dass jeder Fall der
Liste den Quellsatz verlässt. Ein Häkchen an der Closure wäre wörtlich falsch. Korrektur am Plan, nicht am Code:
zum Beispiel „… ist aus dem Quellsatz `durchstich` entfernt oder bleibt nach der Durchsicht in §3 mit Träger slice-395
dort“.

## Plan gegen Code

- Die Datei-Tabelle in §3 stimmt mit dem Diff überein: fünf Testklassen und zwei Welten in `blf-testing`, die Kante
  `testImplementation(project(":blf-catalog"))`, vier Durchstich-Klassen, slice-395 §3, `harness/sensors/durchstich.md`,
  `harness/README.md`, `docs/developer/bauen-und-testen.md` und `stempel/`. Es gibt keine Datei außerhalb der Tabelle.
- `harness/sensors/durchstich.md` nennt die Zulassungsprobe und die verlagerten Teile der Schlüsselbestandsprobe nicht
  mehr. Was stehen bleibt, beschreibt verbliebene Fälle.
- Die Tabelle „Mutationen“ stimmt mit den Logs überein. Die zweite Tabelle (Verdrahtung) stimmt mit K0 bis K2 überein.
- Die Mutationstabelle nennt die Commits `4ce555601` und `1cb08335a`. Beide liegen auf dem Zweig und kommen mit dem
  Merge auf `main` (AGENTS.md §6).

## Verdikt

**DoD-konform bis auf die Closure-Pflichten und zwei Korrekturen am Plan. ADR und Spec sind gefolgt.** F-1 ist
vollständig für die Klasse behoben: Kein entfernter Fall verliert eine Zusicherung über `Basiskomposition`, und die
Verdrahtung ist durch zwei rote Mutationen belegt. F-2, F-3 und I-6 sind behoben. Die Begründung zu F-4 ist mit
der Entscheidung Nr. 2 c) vereinbar. Kein Befund verlangt eine Änderung am Code. Nicht merge-blockierend.

**Offene Punkte:** V-1 (Closure), V-2 und V-3 (je eine Zeile im Plan).

**Nachträge für die Closure:**

1. `make integration-test`, die Stempel committen, danach `make stempel-check` ohne genannte Integrations- oder
   Generator-Einheit (V-1).
2. Die Durchstich-Targets auf dem Closure-Stand mit Exit 0 und Dauer je Target in §7 (DoD 3, §5).
3. V-2 und V-3 im Plan nachziehen, vor dem Häkchen an DoD 1 und 2.
4. Lerneintrag: Ob ein Port-Umsetzer aus `blf-security` neben einem Kern-Modul ein „zweites Fachmodul“ nach
   [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
   Nr. 2 c) ist, entscheidet bisher je Slice der Plan. Kehrt die Frage wieder, geht sie an den Architect.
5. Register: Die Klasse „Abdeckung beim Umzug verloren“ aus dem Review zählt auf
   `BEO-ALL/abdeckung-beim-umzug-der-tests-verloren`. V-2 ist eine Nachbarklasse ohne Verlust und wird dort
   nicht gezählt.
6. Risiken aus §6. Risiko 1 (Fake weicht ab) ist entfallen: Die Doubles sind an Vertragsfälle gebunden, und die
   PostgreSQL-Reste haben Halter. Risiko 2 (Zusicherung nebenbei verloren) ist eingetreten (F-1) und behoben.
   Risiko 3 (Katalogfälle aus slice-385) ist weiter offen, Träger ist slice-395.

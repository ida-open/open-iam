# Verifikation: slice-392 — 2026-12-12

**Gegenstand:** slice-392, Zweig `slice-392`, Stand `71d0f3cb5`. `main` mit slice-385 ist enthalten
(Merge-Basis `d18fae611`); gegen den aktuellen `main` `c7473b645` ändert der Zweig im Core allein `RuleCheckerTest`.

**Prüfgrundlage:** DoD, §1 und §3 des Plans,
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) (Nr. 1 a), Nr. 7, §Übergang),
[LH-QA-22](../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen), Review von slice-392
(F-1 bis F-6), §3 der Träger slice-403, slice-393 und slice-395 im Diff dieses Zweigs.

**Modell:** claude-opus-5-5 · **Rolle:** Verifier

## Läufe (selbst gefahren)

- `make stempel-check` im Arbeitsbaum des Zweigs auf dem reinen Stand `71d0f3cb5`, mit `MemoryMax=4G`: Exit 0.
  `test`: 45 von 47 Einheiten übernommen, Stichprobe `test-blf-catalog-jdk25` und `test-blf-security-jdk25`; die drei
  Fixture-Sätze übernommen. Der Lauf nennt **zwei Integrationseinheiten ohne gültigen Stempel**:
  `integration-blf-archive-postgresql-jdk21` und `integration-open-iam-connector-keycloak-jdk21` (V-1).
- Gegenprobe `make stempel-check` auf `main` `c7473b645` in einer Wegwerfkopie neben dem Repo: Exit 0, keine
  Integrationseinheit ohne gültigen Stempel.
- Gradle, `MemoryMax=8G`, `timeout 1500`, in derselben Wegwerfkopie auf `71d0f3cb5`:
  `:blf-testing:test` mit `NumericRecalculationTest`, `ObjectCommandBoundaryTest`, `RelationPathRecalculationTest`
  und `LocalRelationSchedulingTest`. Exit 0; JUnit-Berichte 3, 2, 2 und 1 Fälle, ohne Fehlschlag.
- Drei Mutationen in dieser Wegwerfkopie, je einzeln eingespielt und zurückgesetzt:
  - M1: `ObjectSnapshotValidation` misst Text mit `value.length` statt `codePointCount`. Rot wird
    `ObjectCommandBoundaryTest` „der Objektport misst Text in Codepunkten und weist ein einzelnes Surrogat ab“.
  - M2: `NumericExpressions` rundet `round` mit `HALF_EVEN` statt `HALF_UP`. Rot wird `NumericRecalculationTest`
    „Ausdruck speichert typisierte Ergebnisse und Wiederholung erzeugt keine Version“.
  - M3: `ReverseRelationReads` liest nur die erste Seite eingehender Kanten (`PAGE_SIZE` 100, der Fall hat 102
    Wurzeln). Rot wird `LocalRelationSchedulingTest` „lokaler Commit findet alle Ausgangsobjekte über bestehende
    Kanten“.

Gelesen statt gefahren:

- `.harness/state/gates-passed.head` und `gates-passed.diffsha` im Arbeitsbaum des Zweigs: `71d0f3cb5` und der Hash
  des sauberen Arbeitsbaums, gleich dem, den `tools/harness/working-tree-hash.sh` jetzt liefert. Das stützt die Angabe
  „`make gates` auf `71d0f3cb5` Exit 0“.

Nicht gefahren: Durchstiche, `make integration-test`, `make gates` (Closure; Auftrag).

## DoD

- **`blf-engine`, `blf-process`: Fälle in `make test`, aus `durchstich` entfernt, Ort `blf-testing` gegen gebundene
  Doubles:** erfüllt. Die neun Namen von Tabelle „Zuordnung“ kommen in `referenzanwendung/src/` nicht mehr vor; die
  Klassen `NumericExpressionsDurchstichTest`, `RelationPathDurchstichTest` und `LocalRelationSchedulingDurchstichTest`
  fehlen. Acht Fälle liegen im Test-Task von `blf-testing`, einer in `RuleCheckerTest` (`blf-rules`). Die 17 Fälle an
  slice-403 und die zwei umgestuften stehen weiter im Quellsatz. Die Ports siehe Nachschau F-1. `blf-engine` und
  `blf-process` haben gegen `main` keine Änderung; `InMemory.kt` bleibt unberührt. Kein Hauptcode geändert.
- **Kein Verlust beim Umzug, Mutation je Fall rot:** Die Zuordnung ist erfüllt. Für den Mutationsteil gibt es keinen
  Beleg im Repo (V-2). Meine drei Mutationen machen drei der neun Fälle rot.
- **`make gates` grün:** belegt für `71d0f3cb5` (Gate-Nachweis, oben). Die drei Durchstiche und das Aggregat der
  Integration nach Nr. 4 a) sind Sache der Closure; das Aggregat ist zugleich der Weg aus V-1.
- **Review-Report:** erfüllt, `docs/reviews/2026-12-12-slice-392-review.md`.
- **Doku bei öffentlichem Vertrag:** Kein öffentlicher Vertrag ist berührt. `harness/sensors/durchstich.md` siehe F-5.
- **Closure-Notiz, Register, Risiken, Paarungen:** offen, Pflichten der Closure.

Abgleich mit „Ausdrücklich NICHT“ und „Benannt statt gebaut“: Keine DoD-Zeile sagt Adapterfälle, E2E-Fälle, eine höhere
Untergrenze, Umbau des Hauptcodes oder Unit-Fälle anderer Module zu. Liefer-Punkt 1 sagt Nr. 1 a) zu, und §3 „Fakes“
führt sie jetzt als gebaut, nicht als Grenze. Zu „Keine neuen Fälle“ und „Keine Adapterfälle“ siehe V-4.

## Review-Nachschau

- **F-1:** behoben.
  - `EngineWorld` baut `UnitOfWork`, `ObjectStore`, `RelationStore`, `OutboxStore`, `RecalculationStore`,
    `CounterStore`, `CommandStore` mit `DefaultCommandLedger` und `TenantRegistry` aus den Klassen unter `memory/`.
    Dieselben Klassen fährt `MemoryContracts.portEntries` über `MemoryPersistence` gegen die Vertragsfälle.
  - Die vier Klassen nutzen keinen anderen Store. Der einzige Haken ist `object : UnitOfWork by unitOfWork` in
    `RelationPathRecalculationTest`.
  - Lokal sind `PermissionAuthorization` (`AuthorizationStep`), `PackageCatalog` bzw. ein `CatalogView`-Lambda,
    `ObjectPortKernelAudit` (`AuditWriter`) und `MutationParticipant`. Für keinen davon führt das Testkit
    Vertragsfälle. `AuditLogContract` gilt dem Port `AuditLog`, nicht `AuditWriter`.
  - `RecalculationRightsSource` und `isManagedType` sind Parameter der Engine und keine Ports von `blf-api`.
  - Eine Ausnahme zur Liste des Auftrags ist `Clock` (V-3).
  - Prozessfälle: Die vier Fälle stehen gegen `main` und gegen `ac5cce14a` byte-gleich in `ProzessTest` und
    `ProzessArbeitsTest` (kein Diff). slice-403 nennt jeden mit Namen in §3. Seine DoD und §3 legen den Ort auf
    `blf-testing` mit erweitertem `MemoryRecordStore`.
- **F-2:** behoben. Der Typ `contract_object` aus `DdlFixtureQuellen.registryStoreTypes` führt `glyph` als TEXT ohne
  Pseudonymisierung, also `usesJsonText`; die Spalte `a_glyph` ist JSONB. Der neue Fall
  „skalarer Text bewahrt Nullzeichen und Zeichen außerhalb der BMP“ schreibt vier Werte gegen PostgreSQL: U+0000,
  U+1F600, `a\u0000\u0000b😀` und einen Klartext in der Form der Textstücke. Er vergleicht je Objekt die ganze
  Instanz zweimal:
  - `find(…, false)` liest die Live-Spalte über `live` → `logicalText(JsonReader.read(…))`;
  - `versions` liest die Historie über `fromHistory` → `logicalText`.

  Damit ist der skalare Zweig `physicalText` → `jsonText` und beide Lesewege gehalten. Der Klartext deckt die
  Verwechslung mit der Kodierung. Der Stempel `integration-blf-persistence-postgresql-jdk21` ist gültig.
- **F-3:** behoben. „verwalteter Typ …“ nennt die leeren Tabellen und ihre Entsprechung (Teilnehmer ohne Änderung,
  Outbox und Befehle leer). Die beiden Rechenfälle nennen für den Auftrag aus dem Aktivierungslauf
  `RuleActivationPostgresTest` „abgeloester Stand und sein Nachfolger materialisieren getrennt nach Neustart“ und
  `RuleActivationProcessTest` „neue JVM nimmt aktivierte Stände nach einem Prozessabbruch vollständig auf“. Beide
  bestehen unter diesem Namen.
- **F-4:** behoben. Der Fall heißt „der Objektport misst Text in Codepunkten und weist ein einzelnes Surrogat ab“ und
  prüft genau das; die Ablage nennt die Rest-Spalte mit dem Integrationsfall.
- **F-5:** behoben. Gestrichen sind die Sätze zur lokalen Neuberechnung über mehrere Seiten und zum numerischen
  Durchstich. Der Satz zur numerischen Gleichheit des Policy-Stands bleibt, weil der Fall bleibt. Die Sätze zur
  Bereinigung und zur Prozesslesesicht bleiben zu Recht, denn die Prozessfälle sind zurück im Quellsatz. Ein Satz zu
  Relationspfad, Codepunkten oder verwaltetem Typ stand auf `ac5cce14a` nicht in der Datei.
- **F-6:** erledigt. Der Plan führt die Zeile „Übernommen aus `slice-385` …“ einmal.

## Abdeckung beim Umzug

§3 enthält kein „hält keiner“. „kein Fall“ steht nur in der Regel zur Rest-Spalte, in keiner Zeile.

Stichprobe gegen `git show ac5cce14a:` (acht der neun Zeilen):

1. „signierter Ausdruck …“ → „Ausdruck speichert …“: Eingaben, die acht Regeln, die Vergleichskette und die zwölf
   erwarteten Werte sind gleich. Gleich sind auch Version 1 und 2 sowie `DISCARDED` bei Wiederholung ohne neue Version
   und ohne neues Ereignis. Unterschied: Das Paket ist vor der Anlage aktiv, der Auftrag kommt aus `create`; die
   Rest-Spalte nennt das (F-3).
2. „Rechenfehler …“: die sieben Fehlerausdrücke sind gleich; `RETRY`, Versionen, Ereignisse und `PENDING` je Ausdruck.
3. „numerischer Schrittfehler …“: gleiches Prozesspaket, `ProcessStepEvaluation` über `RuleStands`, Code
   `EVALUATION_ERROR`, Versionen und Ereignisse unverändert.
4. „numerisch unzulässige Paketargumente …“ → `RuleCheckerTest`: dieselben fünf Ausdrücke mit denselben Pfaden unter
   `.effect.value`. Der Code wird je Fehlerart geprüft; die Abbildung auf `RULE_PACKAGE_REJECTED` bei der Einreichung
   hält `RulePackageCatalogTest`.
5. „der Objektport zählt Codepunkte …“: dieselben Werte, dieselbe Grenze, `SCHEMA_VALIDATION_FAILED` für Länge und
   Surrogat, `COMMAND_ID_CONFLICT` beim Replay.
6. „verwalteter Typ …“: Reihenfolge `ACCESS_DENIED` vor `MANAGED_TYPE_WRITE_REJECTED` für Anlage und Update. Bestand
   und Historie werden als ganze Menge statt über `page(...).size` verglichen, das ist strenger. Audit `REJECTED` für
   `OBJECT_CREATE` und `OBJECT_UPDATE`.
7. und 8. die beiden Relationspfadfälle: dieselben vier Objekte, drei Kanten, zwei Aufträge, Ergebnisse und
   Versionen. Der Haken nach dem Commit ist von der JDBC-Verbindung auf die `UnitOfWork` verlegt, mit gleicher Wirkung
   (einmal, danach `null`).

In keiner Zeile fehlt eine Zusicherung ohne Halter.

## Übergaben und Summe

- slice-403 §3 nennt jeden der 17 Fälle aus „Folge-Slice“ genau einmal im Wortlaut. Das sind 9 Engine-Fälle, die 4 aus
  slice-385 und 4 Prozessfälle. Jeder Name besteht als `fun` im Quellsatz `durchstich`.
- slice-393 nennt „Aktivierung weist gespeicherten Entwurf ab und erhaelt den lesbaren Altstand“ wortgleich. slice-395
  nennt „die Nachricht von RoleAssignmentChanged v1 ist der DomainEvent in Huellform, Zuweisung und Entzug“ wortgleich
  (über einen Zeilenumbruch). Beide Fälle bestehen im Quellsatz.
- Summe: 9 umgezogen + 17 an slice-403 + 2 umgestuft = 28 = 24 aus slice-383 + 4 aus slice-385. Die neuen `@Test`
  zählen 3 + 2 + 2 + 1 + 1 = 9. `wave-012-teststufen` führt slice-403 mit Reihenfolge nach slice-392 und slice-385.

## Befunde

### V-1 — MEDIUM (Closure)

- `befund`: `make stempel-check` nennt `integration-blf-archive-postgresql-jdk21` und
  `integration-open-iam-connector-keycloak-jdk21` mit ungültigem Stempel; auf `main` sind beide gültig. Ursache: Die
  Hülle beider Einheiten führt `nutzt blf/testing/blf-testing`. Der Zweig ändert dort die Testquellen, und
  neu gefahren wurde allein `integration-blf-persistence-postgresql-jdk21`. Nach der Regel dieser Rolle (seit
  slice-384) ist jede genannte Einheit ein Befund.
- `quelle`: [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) §Übergang; DoD Liefer-Punkt 3 (Aggregat
  der Integration, Nr. 4 a))
- `weg`: `make integration-test` (Docker) vor der Closure und die geschriebenen Stempel committen. Der Code muss
  dafür nicht geändert werden.

### V-2 — LOW

- `befund`: Liefer-Punkt 2 verlangt je Fall eine Mutation, die den Unit-Fall rot macht, in einem eigenen Arbeitsbaum.
  Weder §7 noch eine Commit-Nachricht nennt sie. Meine drei Mutationen (M1 bis M3) belegen drei der neun Fälle. Für
  „Rechenfehler …“, „numerischer Schrittfehler …“, den Fall in `RuleCheckerTest`, „verwalteter Typ …“ und beide
  Relationspfadfälle liegt kein Beleg vor.
- `weg`: Die Closure-Notiz nennt je Fall Mutation, Stand und Arbeitsbaum. M1 bis M3 aus diesem Bericht dürfen
  zitiert werden.

### V-3 — INFO

- `befund`: `Clock` ist ein Port mit Vertragsfällen (`ClockContract`, `CLK-CT-01`, in `MemoryContracts.portEntries`).
  Die vier Klassen geben ihn als festes Lambda `{ now }`. §3 „Fakes“ und das KDoc von `EngineWorld` nennen ihn nicht
  unter den lokalen Ports. Eine Abweichung wie die Seitenordnung aus F-1 ist dabei nicht möglich: Eine feste Uhr ist
  eine Zeitquelle, die nie verstellt wird, und `ObjectPortKernelFixture` hält es ebenso. Der Plan sollte die Uhr
  nennen, damit slice-403 sie nicht als Präzedenz für andere Ports liest.

### V-4 — INFO

- `befund`: §1 schließt „neue Fälle“ und „Adapterfälle“ aus. Der Zweig fügt den Integrationsfall „skalarer Text …“
  hinzu; §3 führt ihn in Datei-Tabelle und Rest-Spalte als Rest des Codepunkt-Falls, und F-2 hat ihn verlangt. In der
  Sache ist das gedeckt, denn er hält eine Zusicherung des umgezogenen Falls. §1 nennt die Ausnahme aber nicht.

## Verdikt

**DoD-konform bis auf die Closure-Pflichten.** Liefer-Punkt 1 ist erfüllt. Liefer-Punkt 2 ist in der Zuordnung
erfüllt, im Mutationsteil nur zu drei von neun Fällen belegt (V-2). Liefer-Punkt 3 ist für `make gates` belegt.
F-1 bis F-6 des Reviews sind behoben.

**Merge-blockierend:** nein. **Closure-blockierend:** V-1. Vor der Closure müssen `make integration-test` laufen und
die Stempel committet sein, wie Liefer-Punkt 3 ohnehin verlangt; V-2 schließt die Closure-Notiz. V-3 und V-4 sind
Plantext und können mitgehen.

**Finding-Klassen dieses Laufs:** Integrationsstempel nach Änderung einer genutzten Hülle nicht neu geschrieben ·
Mutationsbeleg fehlt im Artefakt · lokaler Port mit Vertragsfällen nicht genannt · Abgrenzung nennt die eigene
Ausnahme nicht. Keine Klasse wiederholt eine Klasse einer früheren Runde.

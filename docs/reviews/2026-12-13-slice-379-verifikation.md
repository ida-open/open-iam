# Verifikationsbericht: slice-379 — 2026-12-13

**Review-Art:** Verifikation (Modul 11) — Code gegen DoD, Spec und Entscheidungen, Plan gegen Code. Nicht Gegenstand:
der Diff gegen Plan und Hard Rules (das Review mit Nachschau).

**Gegenstand:** slice-379, Zweig `slice-379`, Kopf `6a9a3e558`, Basis `6e3343092`, Diff `6e3343092..6a9a3e558`.

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-13

> **Zitier-Form.** Dieser Bericht friert ein. Kennung, nicht Adresse: `slice-<Kennung>`, `make <target>`.

**Eingangs-Kontext:**

- Plan von slice-379 (§1 bis §3, §6, §7, §8), Review mit Nachschau
  [2026-12-13-slice-379-review.md](2026-12-13-slice-379-review.md)
- [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7,
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4,
  [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md);
  [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)
- `SPEC-386` Nr. 9 a), `SPEC-388` Nr. 1 d), `SPEC-441` Nr. 6 i), `SPEC-001`, `SPEC-539`, `SPEC-542` Anm. 10 Nr. 7

**Läufe dieser Verifikation** (je unter `systemd-run --scope` mit `MemoryMax` und `timeout`, nie zwei schwere Läufe
zugleich, kein E2E, kein `make gates`, kein Push):

| Lauf | Ergebnis |
|---|---|
| `make test` am Kopf | Exit 0; 46 von 48 Einheiten übernommen, die zwei der Stichprobe gefahren und grün |
| `make stempel-check` | grün; keine Integrations- oder Generator-Einheit ohne gültigen Stempel genannt ([ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)) |
| `make coverage-check` nach `make test` | 22 Module, 0 unter der Untergrenze; `blf-engine` Zeilen 84,1 % (2694/3201), Untergrenze 80 |
| `make port-signaturen-check` | Exit 0; `tools/repo/ports/signaturstand.txt` und `blf/ports/` im Diff unberührt |
| `make umzugsbilanz` (Basis `6e3343092`) | PASS; Fälle 2146 → 2161, bilanzpflichtig 0, Befunde 0 |
| drei eigene Mutationen im Wegwerfbaum des Kopfs (6G) | alle rot, siehe unten |
| `make docs-check-host` | siehe Abschluss unten |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | LOW | Der neue Satz in `SPEC-441` Nr. 6 i) sagt, die Engine lese und schreibe Vermerke „(Rückschreiben der Neuberechnung, Vorschau, Löschen eines Objekts) über den portablen Zugang“. Das Entfernen eines Vermerks (`removeBlock` in `RecalculationScheduler.removeDeletedObjectData` und `RecalculationRightCheck.remove`) läuft über den skalaren Zugang, weil `PortableRecalculationBlocks` kein Entfernen führt; auch der Nachweis der Erstbestimmung (`InitialCalculationProof.hasBlock`) liest über den portablen Zugang, steht aber nicht in der Klammer. Das Verhalten ist richtig (das Entfernen trägt nur Attribut und `version`), der Satz quantifiziert über Lesen und Schreiben weiter, als der Code trägt. | `SPEC-441` Nr. 6 i) | `spec/specification.md` · „liest und schreibt Vermerke (Rückschreiben der Neuberechnung, Vorschau, Löschen eines Objekts)“ | ja — Lesen der Codestellen, kein Gate | Quantor über Glieder |
| V-2 | INFO | Der Hauptcode in `blf-engine` läuft in der Komposition der E2E-Targets (Postgres-Speicher führt `PortableRecalculationBlocks`, die Engine nimmt dort jetzt den portablen Zweig). Auslöser nach `SPEC-542` Anm. 10 Nr. 7 ist das nicht: Die Liste ist geschlossen, der Diff berührt nichts unter `referenzanwendung/`, kein Skript eines E2E-Targets (`git diff --name-only`), und `src/test/` eines Moduls löst nicht aus. Die Closure fährt die E2E-Targets nicht. Den Postgres-Zweig hält `PERS-CT-25` in der Integrationseinheit von `blf-persistence-postgresql`, deren Stempel mit dem Diff neu liegt und gültig ist. | `SPEC-542` Anm. 10 Nr. 7, [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b) | `git diff --name-only 6e3343092..HEAD` | ja — `make stempel-check` | — |
| V-3 | INFO | Rückführung: `main` hat seit der Basis `blf-engine` und `blf-api` nicht berührt; in `blf-testing` allein `ModellKatalogTest.kt` (Dateien des Slice liegen nicht dort). `git merge-tree` meldet zwei mechanische Konflikte: die Zeile `SPEC-539` (main: `open-iam-access` 90, `open-iam-identity` 95; Slice: `blf-engine` 80) samt `tools/repo/coverage/untergrenzen.txt`, und der Schluss der Historie von `spec/specification.md` (beide hängen Zeilen an). Die Auflösung nimmt beide Änderungen; danach `make coverage-check` neu lesen, weil `open-iam-access` und `open-iam-identity` hier unter den Zahlen von main liegen. | `SPEC-539` | `spec/specification.md`, `tools/repo/coverage/untergrenzen.txt` | ja — `git merge-tree HEAD main` | — |
| V-4 | INFO | Zeilen über 120 Zeichen in neuem Testcode (`BlockBaselineWorld.kt`, `ObjectPortKernelFixture.kt`, `MemoryRecalculationStoreBlocks.kt` im `testFixtures`): Der Reviewer-Skill begrenzt die Regel auf `src/main`, kein Gate hält sie. Kein Befund. | Reviewer-Skill | — | nein | — |
| V-5 | INFO | Die DoD-Häkchen, §6 (Risiko der Kodierung bestehender Vermerke ohne Ausgang) und §7 (Closure-Notiz) stehen noch offen. Das ist der Stand vor der Closure, kein Defekt; der Ausgang des Risikos gehört in die Closure-Notiz (`PostgresRecalculationBlocks` blieb unverändert, die portable Kodierung lag schon vor: Ausgang „entfallen“ ist belegbar durch `PERS-CT-25` im Integrationsstempel). | Plan §6, §7 | Plan slice-379 · §6 | nein | — |

## DoD je Punkt

| DoD-Punkt | Befund | Beleg |
|---|---|---|
| Festlegung: Vermerk der Rechteprüfung trägt `baseline` als `ObjectValue?` nach Entscheidung des Architects; Signaturstand bleibt | erfüllt | `RecalculationRightCheck.block` baut `PortableRecalculationBlock` (`baseline: ObjectValue?`) und schreibt über `RecalculationBlockAccess`; Entscheidung in §3 (keine ADR, weil keine Modulgrenze oder Schicht wechselt; tragfähig, `blf-engine` führt `PortableRecalculationBlocks` schon in Scheduler und Nachweis); `make port-signaturen-check` Exit 0, `blf/ports/` und `signaturstand.txt` nicht im Diff |
| Vermerk: Fälle je Zelle der Matrix, Speicher schreiben und lesen Listenwert mit Vertragsfall, Verzweigung nach Wertform mutiert und rot | erfüllt | A1 bis A9, B1 bis B4, V1 in `RecalculationBlockBaselineTest` (46 Fälle, grün); S1, S2 in `RecalculationRightCheckTest`; D1 `ObjectPortBlockDeletionTest`; D2 `ModelRecalculationTest`; T1 `TypedOnlyStoreContractTest`; P1 `PERS-CT-25` (`RecalculationStorePortableCases`) mit zwei Verletzungen `BLOCK_PORTABLE_DROPS_FORM`, `BLOCK_SCALAR_HIDES_FORM` in `ContractViolationTest`; Mutation der Verzweigung in `block` rot (Review neun, hier M2) |
| Vorschau: ein Fall in `RecalculationBlockBaselineTest` liefert `baseline` als `before` in beiden Sichten | erfüllt | Fall `die Vorschau liefert für einen blockierten Wert die baseline als before in beiden Sichten`, 8 Zellen, prüft `all` und `withoutDormant`; Mutationen M1 und M3 rot |
| `make gates` grün; Closure fährt E2E nach [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b) | nicht von mir gefahren (Auftrag); die Teilsensoren grün: `make test`, `make stempel-check`, `make coverage-check`, `make port-signaturen-check`, `make umzugsbilanz`; E2E: kein Auslöser, siehe V-2 | Läufe oben |
| Review durchgeführt, Report liegt vor | erfüllt | `docs/reviews/2026-12-13-slice-379-review.md` mit Nachschau, F-1 bis F-6 geschlossen, Merge-blockierend: nein |
| Doku-Update bei Änderung eines öffentlichen Vertrags | erfüllt | `SPEC-441` Nr. 6 i) und `PERS-CT-25` fortgeschrieben, Historie um zwei Zeilen; `blf-api` unverändert |
| Closure-Notiz, Register, Risiko-Ausgänge, Paarungen | offen, Closure | V-5 |

## Der Satz `SPEC-441` Nr. 6 i) Glied für Glied

| Glied | Codestelle | Ergebnis |
|---|---|---|
| Rückschreiben der Neuberechnung liest über den portablen Zugang | `RecalculationRightCheck` · `blockAccess.of(...)` → `portableBlocksOf` | trägt |
| … schreibt über den portablen Zugang | `block` · `blockAccess.put(...)` → `putPortableBlock`, mit `expectedVersion` des bestehenden Vermerks | trägt |
| … entfernt über den portablen Zugang | `remove` ruft `jobs.removeBlock`, skalar | trägt nicht, V-1 (kein Verhaltensfehler) |
| Vorschau | `RuleGraphCalculationPreview` · `blocks.find(...)` → `findPortableBlock`; einzige Verwendung von `findBlock` dort entfällt | trägt |
| Löschen eines Objekts | `removeDeletedObjectData`: Lesen über `portableBlocksOf`, Entfernen über `removeBlock` | Lesen trägt, Entfernen V-1 |
| Nachweis der Erstbestimmung (nicht genannt) | `InitialCalculationProof.hasBlock` über `findPortableBlock` | in der Klammer nicht genannt, V-1 |
| „wenn der Speicher ihn bietet“ | `jobs as? PortableRecalculationBlocks` in `RecalculationBlockAccess`, `RecalculationScheduler`, `InitialCalculationProof`; Postgres-Speicher und Double führen ihn, kein Dekorator in der Komposition | trägt |
| „ohne ihn führt der Speicher allein `TypedValue`“ | `scalarOf` und `portableOf`; `TypedOnlyRecalculationStore` hält den Vertragslauf (T1) | trägt |
| „Rückschreiben eines Vermerks mit einem anderen Ausgangswert endet mit `POLICY_UNAVAILABLE`“ | `scalarOf` · `BlfException(POLICY_UNAVAILABLE)`; `UndeterminedValue` und `PseudonymizedValue` sind `TypedValue`, `Decimal` und alle Listen nicht | trägt (S1 mit `Text` und `IntegerList`) |

Weitere Aufrufer von `findBlock`, `blocksOf`, `blocks`, `putBlock` in Hauptquellen außerhalb `blf-engine`:
`PostgresRecalculationBlocks` (unverändert, führt beide Zugänge). `referenzanwendung/` liest allein die Anwesenheit
(`src/durchstich`, nicht Hauptcode).

## Plan §1 und §3 gegen den Code

- **Speicher ohne portablen Zugang:** §1, §3 und Spec sagen dasselbe wie der Code (S1: `Text` mit Vermerk,
  `IntegerList` mit `POLICY_UNAVAILABLE` und ohne Vermerk). Die Frage, ob die Ausnahme der Zusage „auch eine Liste“
  genügt, trägt slice-417.
- **Abweichung Ort der Fälle:** stimmt. `blf-engine` führt keine Kante nach `blf-testing` (`.a-check.yml`); die Fälle
  liegen in `blf-testing/src/test/`, allein S1 und S2 in `blf-engine/src/test/`, wo das Double nicht gebraucht wird.
  `RuleGraphCalculationPreviewTest` ist unverändert. `make architecture-check` steht im Gate und wurde vom
  Implementer gefahren; die Untergrenze `blf-engine` zählt die Fälle aus `blf-testing` mit (Messung von `make test`).
- **Date und DateTime:** hält. `RulePackage` nimmt `DATETIME` allein für Policy-Pakete (`auf diesem Weg nicht
  unterstützt` sonst), `DATE` nirgends, `attr` liest beide Typen nicht (`Attributtyp wird nicht ausgewertet`); eine
  Regel der Neuberechnung erzeugt keinen von beiden. `P1` führt beide im Vertragsfall.
- **Doubles und Vertragsfälle:** `PERS-CT-25` führt die elf Formen, `putPortableBlock` mit `expectedVersion` über den
  Listenwert, `IllegalStateException` am skalaren Zugang für Nicht-`TypedValue`; `TypedOnlyRecalculationStore`
  delegiert allein `RecalculationStore` und ist deshalb kein `PortableRecalculationBlocks`
  (`TypedOnlyStoreContractTest` hält das);
  [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
  (Vertragslauf für das gebundene Double) erfüllt.

## Untergrenze

`blf-engine` Ist 84,1 %, Untergrenze 80: Regel von
[ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md)
Nr. 7 (größtes Vielfache von 5 unter dem Ist) gibt 80.
`SPEC-539` und `tools/repo/coverage/untergrenzen.txt` führen `blf-engine 80`, sonst unverändert gegenüber der Basis;
`make coverage-check` liest sie nach `make test` und meldet PASS.

## slice-417

Liegt in `open/`: Ziel, Bezug
([ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md),
[ADR-0083](../plan/adr/0083-verwerfen-quarantaenierter-neuberechnungsauftraege-mit-unbestimmtem-wert.md),
[LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)), Bedingung des Starts („Erzeuger des
Vermerks des Verwerfens liegt im Hauptcode“), zwei Liefer-Punkte der DoD, Abgrenzung mit Begründung, `Welle: keine`.
Die Nummer ist frei: `main` führt bis 416, der Arbeitsbaum bis 417, 418 und höher nirgends vergeben.

## Mutationen im Wegwerfbaum (Kopf `6a9a3e558`, Gradle 6G, `blf-engine:test` mit `RecalculationRightCheckTest` und
`blf-testing:test` mit Baseline-, Vertragsverletzungs-, Lösch- und Neuberechnungsfällen)

| ID | Stelle | Mutation | Ergebnis |
|---|---|---|---|
| M1 | `RuleGraphCalculationPreview` · `evaluate` | `block.baseline` nur, wenn `TypedValue` | rot, 5 Fälle (V1: `Decimal`, beide `IntegerList`, `TextList`, `DecimalList`) |
| M2 | `RecalculationRightCheck.block` | bestehende `baseline` nie übernehmen (`old.version < 0`) | rot, 7 Fälle (B1 je Wertform, dazu S2) |
| M3 | `RuleGraphCalculationPreview` · `evaluate` | abwesende `baseline` durch gespeicherten Wert ersetzen | rot, 2 Fälle (V1 `abwesend`, `unbestimmt`) |
| — | `retained` · Vergleich über `toString` | äquivalent: `ObjectValue` überschreibt `hashCode`, `Object.toString` trägt ihn; gleiche Werte, gleicher String | grün, kein Befund, verworfen |

M1 bis M3 sind weder im Plan (§3) noch im Review (Zeilen der Mutationstabelle) genannt.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Plan §1 „Ausdrücklich NICHT“ gegen den Diff | nichts davon im Diff: Bedingungen von `SPEC-386` Nr. 9 (1) bis (4) unverändert, Vermerk des Verwerfens nicht angefasst, kein `toString` der Listenwerte, kein Fall am Guard der Vorschau |
| DoD gegen „Benannt statt gebaut“ und Vorgänger-Grenzen (slice-326 H-2) | keine DoD-Zeile sagt zu, was dort steht; Zusage „auch Liste“ im Ziel ist mit der Ausnahme des Speichers in §1 eingeschränkt |
| `blf-api`, Signaturstand | unberührt |
| E2E-Auslöser | keiner, V-2 |
| Merge mit `main` | keine Überschneidung in `blf-engine`, `blf-api`; mechanische Konflikte, V-3 |

## Verdikt

**Bestanden, nicht blockierend.** Jeder inhaltliche DoD-Punkt trägt einen Beleg, drei eigene Mutationen sind rot, die
Sensoren (`make test`, `make stempel-check`, `make coverage-check`, `make port-signaturen-check`,
`make umzugsbilanz`) sind grün. Offen sind V-1 (eine Zeile `SPEC-441` Nr. 6 i) enger fassen oder das Entfernen und den
Nachweis der Erstbestimmung nennen; eine Spec-Fortschreibung, kein Code) und die Reste der Closure. Die Klasse
„Quantor über Glieder“ trat in den Schwesterslices öfter auf; hier betrifft sie allein diesen Satz.

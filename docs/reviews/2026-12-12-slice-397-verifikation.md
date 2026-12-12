# Verifikation zu slice-397 — 2026-12-12

**Review-Art:** Verifikation gegen Definition of Done und Spezifikation (Modul 11). Die Frage ist „Bauen wir es
richtig?“, gegen die Zusage des Plans, nicht gegen den Diff.

**Gegenstand:** `slice-397`, Zweig `slice-397`, verifizierter Stand `e7ced94f9`.

**Rolle:** `.claude/agents/verifier.md` · **Modell:** Claude Opus 5.5 (`claude-opus-5-5`) · **Datum:** 2026-12-12.

**Eingangs-Kontext:** slice-397 §1 bis §6 (neu geschnittener Umfang; `eraseTenant` trägt slice-398, die übrigen
Systemfälle slice-399); `SPEC-542` Anm. 10 Nr. 1, 3, 6 bis 9; `SPEC-255` Nr. 2;
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
[ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md),
[ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md),
[ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md);
[LH-QA-20](../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität),
[LH-QA-34](../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung); Review des Slice
(`2026-12-12-slice-397-review.md`, hier nicht wiederholt).

## Selbst gefahrene Sensoren

| Sensor | Ergebnis |
|---|---|
| `make gates` auf `e7ced94f9` | Exit 0; 45 von 47 Einheiten übernommen; `stempel-check`: Selbstprobe und Stempel gültig, keine Integrations- oder Generator-Einheit ohne gültigen Stempel genannt |
| `STICHPROBE=test-referenzanwendung-jdk21,test-blf-persistence-postgresql-jdk21 make gates` | Exit 0; beide Einheiten gefahren, `PASS`; `DdlFixtureCoreTest` 5 Fälle, `DdlFixtureTest` 10 Fälle, 0 Fehler |
| `STICHPROBE_INTEGRATION=integration-blf-persistence-postgresql-jdk21 make integration-test` | Exit 0, 4 Einheiten `PASS`; die Persistenz gefahren: `PersistenzVertragsfaelleTest` 11 Fälle, darunter `UnitOfWork` und `PolicyDataSource`, 0 Fehler; Vergleich mit dem Fake-Lauf im Skript grün |

Der Arbeitsbaum blieb nach allen Läufen sauber. Durchstiche: nicht gefahren, nicht verlangt.

## DoD-Konformität

| DoD-Punkt | Beleg | Ergebnis |
|---|---|---|
| Paare `policydaten`, `satztabellen` mit Ableitung in `make test` und Generator-Einheit | Paare unter `ddl/`, Einträge in `DdlFixtureQuellen.ableitungen`, `DdlFixtureTest` grün, `ddl-blf-persistence-postgresql` gültig gestempelt | erfüllt |
| Vertragsfälle `unit-of-work`, `policy-data-source` in `ports`, Mutation je Port, Durchstich-Fall entfernt, `PERS-CT-04` | `ports` nennt beide; Lauf oben; `PostgresPolicyDataSourceDurchstichTest` fehlt im Baum; `olderVersionsChangeNothing` in `ObjectStoreContract` | erfüllt; Mutationen nach §3 des Plans belegt, nicht nachgefahren |
| Snapshot: jedes Feld außer `version` gegen die Typregistratur, `schema.yaml` und Modulkopien gegen den Core | `DdlFixtureCoreTest` vergleicht `SchemaSnapshot` als Datenklasse ganz, `version` geleert | erfüllt |
| `make gates` grün | Lauf oben | erfüllt |
| Review-Report liegt vor | `2026-12-12-slice-397-review.md` | erfüllt |
| Doku-Update | `harness/sensors/integration-test.md` nennt Paare, Snapshot-Fall und Grenze | erfüllt |
| Closure-Notiz, Register, Ausgänge der Risiken | Closure-Pflichten | offen (Auflagen) |

Keine DoD-Zeile sagt zu, was unter „Ausdrücklich NICHT“ oder „Benannt statt gebaut“ steht; `record-store` und die
Systemfälle stehen nur dort und in slice-398 und slice-399.

## Review-Finding F-1

Behoben. `DdlFixtureCoreTest` vergleicht `registryStoreTypes` und `policyDataTypes` als ganze `SchemaSnapshot`-Werte
mit denen aus `TypeRegistry.register`, sortiert nach `typeId`, `version` auf `""` gesetzt. Die Ausnahme ist begründet:
`SnapshotForm.derive` bildet `version` als `sha256` über die kanonische Form der übrigen Felder (`SPEC-255` Nr. 2), die
Gleichheit der übrigen Felder legt sie fest. Der Sensor nennt die Ausnahme und die verbleibende Grenze.

## Kante der Referenzanwendung auf die Testausgabe der Persistenz

- **Architektur** ([ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md),
  [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md)): vereinbar. `referenzanwendung/**` ist
  `composition_root` und hat keine Zeile unter den Build-Allowlists; die Kante ist allein `testImplementation`, der
  Hauptquellsatz sieht sie nicht. Ein neues Projekt kommt nicht hinzu, die
  `implementation`-Kante auf `:blf-persistence-postgresql` besteht schon. `make architecture-check` ist grün.
- **Stufe** ([ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md), `SPEC-542` Anm. 10 Nr. 3 und Nr. 8 a)):
  vereinbar. Der Fall läuft ohne Testumgebung in `make test`; der Hash der Integrationseinheit nimmt die
  Referenzanwendung nicht auf, und Nr. 8 a) bleibt im Adapter (`DdlFixtureTest` ohne Core).
- **Stempel** ([ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md)): abgedeckt. Die Hülle von
  `test-referenzanwendung-jdk<n>` nennt `:blf-persistence-postgresql` als genutztes Projekt; `stempel.sh plan` hasht
  dessen ganzes Verzeichnis, also auch `src/test` (`DdlFixtureQuellen`) und `src/integration/fixtures` (die Quelle von
  `processTestResources`).

## Befunde

**V-1 — LOW, ohne Auflage.** Die Stempel-Abdeckung der Kante hängt an der `implementation`-Kante: Die Hülle nennt allein
Projektkomponenten, `the<SourceSetContainer>()…output` ist eine Dateisammlung und erscheint dort nicht. Fiele die
`implementation`-Kante weg, nähme der Hash die Testausgabe der Persistenz nicht mehr auf.

**V-2 — LOW, ohne Auflage.** Die Mutationsproben je Port und je Snapshot sind als Ergebnis in §3 des Plans belegt
(Wegwerf-Arbeitsbäume auf `9cffe8b08` und `f6bf036e3`), mit Fall und erwartetem Rot; dieser Lauf hat sie nicht
nachgefahren. Beide Commits liegen noch nicht auf `main` (`AGENTS.md` §6); sie lösen nach einem Merge ohne Rebase auf.

## Verdikt

**DoD-konform; keine blockierende Abweichung.** `make gates` grün, F-1 behoben, Kante vereinbar und gestempelt.

**Auflagen an die Closure:**

1. Durchstiche: Der Diff ändert Dateien unter `referenzanwendung/` (Auslöser nach `SPEC-542` Anm. 10 Nr. 7) und in
   der Persistenz („Teilweise umgestellte Adapter“); die Closure fährt `make durchstich`, `make durchstich-keycloak`
   und `make durchstich-ganzer-weg` auf dem Stand, der nach `main` geht.
2. §6: Das Risiko „Ein Fall flackert unter der Last mehrerer paralleler Einheiten“ bekommt einen Ausgang.
3. Closure-Notiz mit Lerneintrag, Fortschreibung des Beobachtungs-Registers; Stempel am Closure-Stand gültig
   (`make stempel-check`).

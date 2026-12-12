# Verifikation: slice-406 — 2026-12-12

**Gegenstand:** slice-406, Zweig `slice-406`, Stand `18cc01d65` auf der Basis `3de1711d1`. Der Stand enthält die
Nacharbeit zum Review (`18cc01d65`). `main` ist noch nicht hineingemergt.

**Prüfgrundlage:** DoD, §1, §3 (samt der drei Nachzüge und `Fall → Ziel`), §4 und §6 des Plans;
[ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
Nr. 2 c), Nr. 3 und Nr. 4; [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md);
[ADR-0109](../plan/adr/0109-umzugsbilanz-als-gate.md); `SPEC-441` Nr. 9, `SPEC-446` Nr. 2 und Nr. 3, `SPEC-470`,
`SPEC-256` Nr. 11 und `SPEC-542` Anm. 10; das Review von slice-406 mit F-1 bis F-5;
[LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität).

**Modell:** claude-opus-5-5 · **Rolle:** Verifier

## Läufe (selbst gefahren)

Die Gradle-Läufe liefen in einem Wegwerf-Arbeitsbaum auf `18cc01d65`, mit `MemoryMax=6G`. Der Arbeitsbaum ist
entfernt. Parallel lief ein Gradle-Lauf von slice-403.

- **V-M0, Grundlauf:** `:open-iam-identity:test` auf dem reinen Stand endet mit Exit 0. Der Test-Task lief, mit 14
  Fällen ohne Fehler. `:blf-testing:test` mit `ContractGateTest`, `ContractViolationTest` und `RecordProbeTest` endet
  mit Exit 0, mit 11, 671 und 19 Fällen ohne Fehler.
- **V-M1 (F-1):** In `RecordDormancy.isDormant` entfällt die Prüfung
  `principalKeys.readable(tenantId).containsAll(entries.keys)` samt ihrem `throw`. Ergebnis: Exit 1. Rot ist der
  Ruhensfall in `PrincipalReadsTest` mit „Expected BlfException to be thrown, but nothing was thrown“ an Zeile 75,
  also am Aufruf für `role-c`. Das ist die Mutation, die im Review grün blieb.
- **V-M2:** In `isDormant` entfällt der Vergleich des Principal-Schlüssels:
  `rows.any { it.text("principal_key") == key }` wird zu `key.isNotEmpty() && rows.isNotEmpty()`. Ergebnis: Exit 1.
  Der Ruhensfall ist rot an Zeile 72, also bei `role-a` für einen anderen Principal.
- **V-M3:** In `RecordIdentityDirectory.zone` liefert ein fehlender Satz in `iam_tenant_time_zone` `UTC`, statt
  `PERSISTENCE_UNAVAILABLE` zu werfen. Ergebnis: Exit 1. Rot ist allein „Principal-Auflösung verlangt die erfasste
  Mandantenzeitzone“.
- **V-M4:** `MemoryRecordStore.eraseTenant` übergeht Tabellen mit leerem `key`. Ergebnis: Exit 1. Rot sind
  `ContractGateTest` „jeder Fall jedes Ports besteht gegen das vertragskonforme Testdouble“ und `RecordProbeTest` „die
  Faelle des RecordStore schreiben und lesen jede Probetabelle“, beide mit „blf_probe_single: eraseTenant von A ließ
  {revision=Integer(value=4)} stehen“.
- **`make stempel-check`** im Arbeitsbaum des Zweigs, ohne Docker: Exit 0. Ungültig sind die Stempel von
  `integration-blf-archive-postgresql-jdk21` und `integration-open-iam-connector-keycloak-jdk21` (V-1). Der Stempel
  von `integration-blf-persistence-postgresql-jdk21` ist gültig.
- **`bash tools/repo/umzugsbilanz.sh`** auf `18cc01d65`: Exit 0 mit „PASS; Basis 3de1711d1 (git merge-base HEAD
  main); Faelle der Basis 1977, des Arbeitsbaums 1978; bilanzpflichtig 2, Befunde 0, Befunde des Aufbaus 0, Hinweise
  0“.

Gelesen habe ich die folgenden Belege des Implementers, ohne sie zu wiederholen:

- `gates2.log` (16:50): Die Gate-Kette läuft ohne Abbruch durch. `contract-test` meldet „Status PASS, 556 Faelle PASS“,
  d-check „0 Befund(e)“. `.harness/state/gates-passed.head` nennt `18cc01d65`.
- `integ-rot.log`: `PersistenzVertragsfaelleTest` „RecordStore erfüllt den Persistenzvertrag auf den Tabellen der
  Modulressource“ ist vor der Adapterkorrektur rot. `integ-gruen.log` zeigt danach
  `integration-blf-persistence-postgresql-jdk21` mit `PASS`.
- `mut/R1-ohne-lesbarkeitspruefung.log`: rot an derselben Stelle wie V-M1. `mut/M2` und `mut/M3` sind rot an den
  beiden Ladegrenzen von `RecordProbeTest`, `mut/M5`, `M5b` und `M8` am Ruhensfall und `mut/M6` am Zonenfall.

Nicht gefahren habe ich `make gates`, die Durchstiche und `make integration-test`.

## Nachschau der Review-Befunde

| Befund | Ergebnis | Beleg |
|---|---|---|
| F-1 MEDIUM | **Behoben.** `role-c` hat jetzt einen passenden Eintrag unter `active` mit `entry_id` `UUID(0, 1)` und einen unter dem nicht lesbaren `retired` mit `UUID(0, 2)`. Nach `SPEC-446` Nr. 3 f) ordnet der Index `iam_dormant_link_position` nach dem Primärschlüssel. Deshalb steht `active` vorn, und ohne die Prüfung liefert `any` `true`. Der KDoc und §3 nennen genau diesen Aufbau. | V-M1, `R1` |
| F-2 LOW | **Behoben.** Ich habe jede Rest-Zelle gegen den Rumpf ihres Halters gelesen. „gewöhnliche Relation wartet …“ prüft `restricted` vor und nach dem Commit. „Owner-Paare … Ruhen folgt dem Principal“ prüft `Responsible(changed, true)`. Dahinter steht `dormancy.isDormant` in `Basiskomposition`, Zeile 562. „Objektlesepfad verwendet die Zuordnung …“ prüft `resolve` und `requireDecisive` über die Komposition. „anonymisierte Zeile …“ prüft `PRINCIPAL_KEY_UNAVAILABLE` ohne Schlüssel, und `rejectedContexts` bleibt 2. `PersistenzVertragsfaelleTest` fährt `PERS-CT-10` mit `get` auf leerem Schlüssel und `null` ohne Satz. Keine Zelle nennt mehr, als ihr Halter prüft. | Quelltext der Halter |
| F-3 LOW | **Erledigt wie gefordert.** §7 trägt den Lerneintrag. Auf `18cc01d65` stimmen die Sensor-Beschreibung und die Zeilenlänge, d-check meldet 0 Befunde in `gates2.log`. | Plan §7, `gates2.log` |
| F-4 INFO | **Nichts verlangt.** | — |
| F-5 INFO | **Als Risiko geführt.** §6 nennt die Sperre über `get` mit `lock` und eine Seite mit `after` auf der Einzelsatz-Tabelle als nicht geprobt. Grenze: V-2. | Plan §6 |

## Die Klasse „Sichernde Stelle ohne Fall“

Diese Klasse kam in der Welle mehrfach vor, zuletzt als F-4 von slice-404 und als F-1 dieses Slice. Deshalb habe ich
jede Stelle, die §3 für gehalten erklärt, mit einer Mutation geprüft:

| Stelle aus §3 | Mutation | Ergebnis |
|---|---|---|
| `isDormant`: Lesbarkeit aller Schlüssel einer Stellung | V-M1, `R1` | rot |
| `isDormant`: Vergleich des Principal-Schlüssels | V-M2, `M5` | rot |
| Zone des Mandanten verlangt | V-M3, `M6` | rot |
| Ladegrenze: Installationstabelle mit leerem Primärschlüssel | `M3` | rot |
| Ladegrenze: Fremdschlüssel auf eine Einzelsatz-Tabelle | `M2` | rot |
| Laden der Schemaressource von `open-iam-identity` | `M1` | rot |
| Matrix: `eraseTenant` von A lässt B stehen | V-M4 | rot |
| Matrix: zweiter Satz, fremder Satz, veraltetes `expected`, `delete`, `insertIfAbsent` | zwei neue Defekte und fünf vorhandene mit `PERS-CT-10` in der Sollmenge | grün in V-M0; `ContractViolationTest` vergleicht je Defekt die Sollmenge |
| Adapterkorrektur `ORDER BY` ohne Spalte | Lauf vor der Korrektur | rot (`integ-rot.log`) |

Ohne Fall sind allein die Zeilen, die §6 als offen führt. Eine davon nennt die Matrix trotzdem (V-2).

## DoD

- **Satzspeicher:** erfüllt.
  - Die Probetabelle `blf_probe_single` läuft in `PERS-CT-10` gegen das Double in `make test` (V-M0 und V-M4) und
    gegen den Adapter (`integ-gruen.log`, gültiger Stempel).
  - `RECORD_SINGLE_SECOND_ACCEPTED` und `RECORD_SINGLE_READS_OTHER_TENANT` färben `PERS-CT-10`. Die Sollmengen
    stehen in `ContractViolationTest`, und der Test ist in V-M0 grün.
  - `RecordDeclarations.load()` lädt die Schemaressource. Das zeigt der dritte Fall von `PrincipalReadsTest` mit den
    vier Einzelsatz-Tabellen, und `M1` ist rot.
- **`open-iam-identity`:** erfüllt.
  - Die Kante `testImplementation(testFixtures(project(":blf-testing")))` ist die einzige neue Zeile in
    `build.gradle.kts`.
  - Beide Fälle laufen in `PrincipalReadsTest` gegen `MemoryRecordStore`, `MemoryRelationStore`,
    `MemoryUnitOfWork` und `MemoryLookupKeys`, ohne Docker.
  - Beide Fälle fehlen in `PrincipalIdentityDurchstichTest`. Der Diff entfernt genau diese zwei Methoden.
  - `### Fall → Ziel` liegt vor, und die Umzugsbilanz ist `PASS` mit zwei bilanzpflichtigen Fällen.
  - Je Fall ist eine Mutation rot beobachtet: V-M1 und V-M2 für den Ruhensfall, V-M3 für den Zonenfall.
- **`make gates` grün:** Für `18cc01d65` belegen das `gates2.log` und `gates-passed.head`. Die Läufe nach §Übergang
  sind Sache der Closure (V-1, V-3).
- **Review-Report:** erfüllt, `docs/reviews/2026-12-12-slice-406-review.md`.
- **Doku bei öffentlichem Vertrag:** erfüllt.
  - `docs/user/eigenen-adapter-schreiben.md` nennt die Form und den leeren `key`.
  - `harness/sensors/durchstich.md` ist nachgezogen.
  - `SPEC-441` Nr. 9 hat die Formliste und die Zeile `PERS-CT-10`. Der Diff an der Spezifikation nennt keine ADR,
    keinen Slice und keine Welle.
- **Closure-Notiz, Register, Risiken und Paarungen:** stehen noch aus und gehören zur Closure.
- **DoD gegen „Ausdrücklich NICHT“:** Keine Zeile der DoD sagt einen Fall mit Engine, Komposition oder
  `open-iam-access` zu und keine weitere Form des Doubles. Ohne Befund.

## Entscheidungs-Konformität

- **[ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
  Nr. 3 und Nr. 4:**
  - Die neue Form hat eine Probetabelle, zwei Verletzungen und einen Lauf gegen das Double und den Adapter.
  - Eine Form ohne Probe weist das Double beim Laden weiter ab (`M2`, `M3`).
  - Die Prüfung des Re-Evaluierungs-Triggers in §4 ist nachvollziehbar: Es sind zwei gezählte Abweisungen, und keine
    Folge-ADR ist nötig.
- **[ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
  Nr. 2 c):** `PrincipalReadsTest` bindet allein `open-iam-identity` und die Doubles. Fälle der Komposition
  bleiben im Durchstich.
- **[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 1 a):** Beide verlagerten Fälle sind Units ohne
  Testumgebung.
- **[ADR-0109](../plan/adr/0109-umzugsbilanz-als-gate.md):** Die Umzugsbilanz ist im eigenen Lauf `PASS`.

## Plan gegen Code

Jede Zeile der vier Tabellen in §3 hat ihre Änderung im Diff. Die Adapterkorrektur in `PostgresStores.kt` ist im Plan
vor dem Code genannt (`10ad7ff87` vor `e35cb7c4b`). Abweichungen vom Plan habe ich nicht gefunden. Grenze: V-2.

## Befunde

### V-1 — Zwei Integrationsstempel sind ungültig (Closure)

`make stempel-check` nennt `integration-blf-archive-postgresql-jdk21` und
`integration-open-iam-connector-keycloak-jdk21` mit ungültigem Stempel. Welche Datei des Diffs ihren Eingang ändert,
habe ich nicht aufgelöst. Nach `SPEC-542` Anm. 10 Nr. 6 a) ist das an der
Slice-Closure ein Befund. Der Implementer hat es bewusst der Closure überlassen. Vor `done/` gilt deshalb: Die Closure
fährt `make integration-test`, committet die Stempel, und `make stempel-check` nennt keine Einheit mehr.

### V-2 — LOW: Die Matrix nennt `SPEC-446` Nr. 3 d), aber keine Zeile sperrt

Der Kopf der Matrix in §3 nennt `SPEC-446` Nr. 3 d) (Sperren). Keine Zeile sperrt über `get` mit `lock`, und §6 führt
genau das als nicht geprobt. Es ist dieselbe Klasse wie F-2 („nennt mehr, als geprüft wird“), hier in der Matrix statt
in einer Rest-Zelle. Keine Zusicherung geht verloren, weil §6 die Grenze offen nennt. Die Closure streicht d) aus dem
Kopf der Matrix oder verweist dort auf §6.

### V-3 — Läufe an der Closure

Der Diff ändert Code unter `blf/testing/blf-testing/` und unter `referenzanwendung/src/durchstich/`. Beide liegen
weder im Core noch in einem umgestellten Adapter. Nach `SPEC-542` Anm. 10 Nr. 9 gilt die Ausnahme deshalb nicht: Die
Closure fährt `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` auf dem Stand, der nach
`main` geht. Dazu kommt `make integration-test` aus V-1. Der Durchstich entfernt Fälle, und die Rest-Zellen verweisen
auf seine verbleibenden Fälle. Erst diese Läufe zeigen, dass die Halter auf PostgreSQL grün sind.

## Verdikt

**Die DoD ist bis zur Closure erfüllt.** Erfüllt sind die Liefer-Punkte 1 und 2, `make gates` und das Review. F-1 ist
behoben und durch einen eigenen Mutationslauf bestätigt. Alle anderen Stellen, die §3 für gehalten erklärt, werden
unter ihrer Mutation rot. F-2, F-3 und F-5 sind erledigt.

Den Slice blockiert keine Nacharbeit am Code. Offen für die Closure sind:

- V-1: `make integration-test` fahren und die Stempel committen;
- V-3: die drei Durchstiche fahren;
- V-2: den Kopf der Matrix berichtigen;
- die Pflichten der Closure aus der DoD: Notiz, Register, Ausgang der zwei Risiken aus §6 und Paarungen.

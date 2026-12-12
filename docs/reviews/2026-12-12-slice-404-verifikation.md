# Verifikation: slice-404 — 2026-12-12

**Gegenstand:** slice-404, Zweig `slice-404`, Stand `471eb7645` auf der Basis `f9d4dd3ed`. `471eb7645` ändert gegenüber
`0024c1105` allein Stempel. `main` ist noch nicht hineingemergt.

**Prüfgrundlage:** DoD, §1 und §3 des Plans, darin „Plan verfeinert“ und „Plan korrigiert nach dem Review“;
[ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md) mit
den Stellen aus `Schärft:` (`SPEC-061`, `SPEC-107`, `SPEC-110`, `SPEC-111`, `SPEC-299` Nr. 2 f), `SPEC-441` Nr. 9,
`SPEC-446` Nr. 2 und Nr. 3 f), `SPEC-542` Anm. 10), dazu `SPEC-082` und `SPEC-446` Nr. 3 c); das Review von slice-404
mit F-1 bis F-7; [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität).

**Modell:** claude-opus-5-5 · **Rolle:** Verifier

## Läufe (selbst gefahren)

Die Läufe mit Gradle und a-check liefen in einem Wegwerf-Arbeitsbaum auf `471eb7645`. Gradle lief mit `MemoryMax=8G`
für den Grundlauf und mit `6G` für die Mutationen. Der Arbeitsbaum ist entfernt. Parallel lief allein ein
`make gates` auf `main`.

- `tools/repo/architecture-fixtures.sh` auf dem reinen Stand: Exit 0, „39 Beispiele, 57 Befunde wie erwartet;
  Schluesselprobe in 6 Schreibweisen Exit 2“.
- **V-M1 (F-4):** In `.a-check.yml` Zeile 367 entfällt `unused: fail`. `architecture-fixtures`: Exit 1, es fehlt
  `.a-check.yml:367: shape-unused` (B39).
- **V-M2 (F-3):** Die Zeile von `blf-testing` lässt wieder `\w+` als Konfiguration auf die Kern-Module zu.
  `architecture-fixtures`: Exit 1, es fehlt `blf/testing/blf-testing/build.gradle.kts:12: shape-unlisted` (B38).
- **V-M3 (F-4, echter Build):** Die Herausnahme `(components["java"] …) { skip() }` entfällt aus
  `blf/testing/blf-testing/build.gradle.kts`. `tools/repo/architecture-check.sh`: Exit 1, ein Befund
  `.a-check.yml:367: shape-unused`.
- **V-M4 (F-3, echter Build):** Die Build-Datei erhält zusätzlich `testFixturesImplementation(project(":blf-engine"))`.
  `architecture-check.sh`: Exit 1, ein Befund `shape-unlisted` an dieser Anweisung.
- `:blf-testing:test` mit `ContractGateTest`, `RecordProbeTest` und `ContractViolationTest` auf dem reinen Stand:
  Exit 0. Die JUnit-Berichte zeigen `ContractGateTest` mit 11 Fällen, `ContractViolationTest` mit 667,
  `EngineContractViolationTest` mit 113 und `RecordProbeTest` mit 17, alle ohne Fehler.
- **V-M5 (F-1):** `RecordValues.json` gibt den geschriebenen Text zurück, ohne den `Defect`-Schalter, also im
  vertragskonformen Double. Exit 1. `ContractGateTest` ist rot mit „FAIL record-store PERS-CT-09 (memory): json liest
  nicht den kanonischen Text: Json(value={ "b": [1, 2], "a": 1 })“, ebenso
  `RecordProbeTest` „die Faelle des RecordStore schreiben und lesen jede Probetabelle“. Damit ist es genau die
  Mutation, die im Review grün blieb.
- **V-M6 (F-7):** `RecordValues.micros` rundet im vertragskonformen Zweig (`plusNanos(500)` vor dem Kürzen). Exit 1,
  `ContractGateTest` „FAIL record-store PERS-CT-10 (memory): datetime kürzt 1500 ns nicht auf 1 µs“.
- **V-M7 (F-2):** `RecordColumnType.JSON` steht wieder in `ORDERED`. Exit 1, in `RecordProbeTest` sind genau die drei
  neuen Fälle rot: „Index über json ohne Eindeutigkeit“, „eindeutiger Index über json ohne type: equality“ und
  „Schlüssel json“.
- `bash tools/repo/stempel.sh check` im Arbeitsbaum des Zweigs, ohne Docker: Exit 0. Ungültig sind die Stempel von
  `integration-blf-archive-postgresql-jdk21` und `integration-open-iam-connector-keycloak-jdk21` (V-1).
- `tools/repo/umzugsbilanz.sh` aus `main` (slice-405) auf dem Stand `471eb7645`: Exit 0 mit „Basis f9d4dd3ed (git
  merge-base HEAD main); Faelle der Basis 1969, des Arbeitsbaums 1975; bilanzpflichtig 0, Befunde 0“.
- Formen der Schemaressourcen gelesen, mit dem Skript `forms.py` des Implementers. `json` steht in Kern und IAM allein
  im eindeutigen Index `type: equality` von `iam_principal_link`. Den Index `ix[text, json]` hat allein
  `blf_record_values` in `referenzanwendung/src/durchstich/`.

Belege des Implementers, gelesen und nicht wiederholt:

- `gates2.log` (14:21): Gate-Kette ohne Abbruch, `contract-test` „Status PASS, 556 Faelle PASS, 0 Faelle FAIL“.
  `.harness/state/gates-passed.head` nennt `0024c1105`.
- `it3.log`: `ddl-blf-persistence-postgresql` und `integration-blf-persistence-postgresql-jdk21` gelaufen `PASS`.
  Gültig ist der Stempel nach dem eigenen Lauf von `stempel.sh check`.
- `mut4.log`: `Z11` fehlt, sobald `src/testFixtures/` aus der Zone fällt. `mut3.log` und `mut3b.log`: B37 mit Befund
  und Gegenprobe. `mut5.log`: Integration Exit 1 bei abweichender Probe-Deklaration.

Nicht gefahren: `make gates`, Durchstiche, `make integration-test`.

## Nachschau der Review-Befunde

| Befund | Ergebnis | Beleg |
|---|---|---|
| F-1 MEDIUM | **behoben.** `PERS-CT-09` schreibt `json` in anderer Schlüsselfolge und mit Leerraum, prüft das Zurücklesen als kanonischen Text, die Kollision einer anderen Schreibweise im Gleichheitsindex und `expected` in anderer Schreibweise. `RECORD_JSON_NOT_CANONICAL` färbt `PERS-CT-09` (Sollmenge). Die Begründung in „Plan verfeinert“ ist in „Plan korrigiert“ zurückgenommen. | V-M5, Sollmenge in `ContractViolationTest` |
| F-2 MEDIUM | **behoben, über die Abweisung statt über den Nachbau der Ordnung.** `json` fehlt in `ORDERED`. `DeclarationReader` lässt `json` allein im eindeutigen Index `type: equality` über `(tenant_id, <json>)` zu. Drei neue Fälle prüfen die Abweisung. `SPEC-446` Nr. 3 f) und `SPEC-441` Nr. 9 sind nachgezogen. | V-M7; Grenze in V-2 |
| F-3 MEDIUM | **behoben.** Die Konfigurationen sind einzeln aufgezählt. `testFixtures(Api\|Implementation)` ist allein auf `blf-api` und `blf-testing` zugelassen, dazu `testFixturesImplementation(libs.snakeyaml.engine)`. `ARCH-NEG-34` mit B38 in `SPEC-082`. | V-M2, V-M4 |
| F-4 MEDIUM | **behoben, soweit ein Gate es halten kann.** `unused: fail` verlangt die Herausnahme beider Varianten wörtlich. `ARCH-NEG-35` mit B39. Ob Gradle die Varianten wirklich auslässt, prüft weiter kein Lauf; die Anweisung ist aber Pflicht. | V-M1, V-M3 |
| F-5 LOW | **behoben.** `RecordStoreProbes.kt` hat keine Zeile über 120 Zeichen mehr. Die übrigen langen Zeilen liegen in Test- und Fixture-Dateien und stammen aus dem Bestand des Moves. | `awk` über die geänderten Kotlin-Dateien |
| F-6 INFO | **offen, vertretbar.** Über die API mit `RecordValue.Uuid` hat eine UUID keine Schreibweise; `SPEC-446` Nr. 3 j) ist für `uuid` durch den Typ erfüllt, und kein denkbarer Defekt des Speichers unterscheidet die beiden Aufrufe. Der Abschnitt prüft `insertIfAbsent`, `get` und `equals` auf einem `uuid`-Schlüssel, also die Zeile von `PERS-CT-14` in `SPEC-441` Nr. 9. Der Wegfall des Teilvermerks „ohne den Typ uuid“ ist gedeckt (kein Treffer mehr außerhalb von ADR und Plan). | Code gelesen |
| F-7 INFO | **behoben.** Der Abschnitt `datetimes` misst 1500 ns → 1 µs und 999 ns → 0. `RECORD_DATETIME_ROUNDED` färbt `PERS-CT-10`, und die Integration gegen PostgreSQL ist grün (`it3.log`, gültiger Stempel). `SPEC-446` Nr. 3 c) sagt nun „kürzt …, rundet nicht“. Zur Herkunft dieser Schärfung siehe V-2. | V-M6 |

## Abdeckung durch den Wegfall nach F-2

Weggefallen sind `RECORD_JSON_ORDER_AS_TEXT`, der Abschnitt `jsons` von `PERS-CT-10` und der Index
`blf_probe_json_by_doc`. Keine Zusage der Spec bleibt dadurch ohne Fall:

- **Gegen die Basis `f9d4dd3ed` geht nichts verloren.** Dort führte der `RecordStore` keinen `json`-Wert. Alle drei
  Stellen entstanden in diesem Slice und fielen wieder weg. Die Test-Methoden von `ContractGateTest`,
  `ContractViolationTest` und `PersistenzVertragsfaelleTest` sind dieselben wie in der Basis, und die Umzugsbilanz
  zählt 0 bilanzpflichtige Fälle.
- **`SPEC-446` Nr. 3 c), „`JSON` … wird als Wert verglichen“:** am Double und am Adapter jetzt über `PERS-CT-09`
  belegt. Das Double ist nach V-M5 rot ohne kanonische Form, der Adapter ist grün in der Integration.
- **`SPEC-446` Nr. 3 f), Ordnung je Typ für das Double:** Für `json` sagt die Stelle nun ausdrücklich „ordnet es
  nicht“ und verlangt die Abweisung, und V-M7 hält diese Abweisung. Eine Ordnung von `json`, die den Abschnitt `jsons`
  gebraucht hätte, sagt die Spec dem Double nicht mehr zu.
- **Grenze, nicht neu:** Für den Adapter nennt die Spec keine eigene Ordnung von `json` in einem Index ohne
  `type: equality`. Kein Vertragsfall prüft einen solchen Index, ebenso wenig in der Basis. Den einzigen solchen Index
  deklariert `blf_record_values` in `referenzanwendung/src/durchstich/`. `PostgresRecordValuesIntegrationTest` fährt
  ihn mit `equals` auf JSON-`null`. Das Double würde diese Deklaration abweisen. Das betrifft einen Umzug dieser
  Tabelle in eine Unit-Stufe (Hinweis an slice-394 und slice-395), nicht diesen Slice.

## DoD

- **Ort nach der ADR Nr. 1, 5 und 6:** erfüllt.
  - Die Doubles liegen unter `src/testFixtures/`. Der Move `161a2b5d9` ist rein (Review), der Inhalt folgt in einem
    eigenen Commit.
  - Die Herausnahme beider Varianten ist Pflicht (V-M3).
  - Die vier IAM-Zeilen lassen allein `testImplementation(testFixtures(project(":blf-testing")))` zu. B37 enthält den
    Befund `implementation(testFixtures(…))` und die Gegenprobe für `open-iam-identity`. Die Zeile von `blf-testing`
    belegen B30, B38 und B39.
  - Die Zone von `SOLID-ZEIT-01` mit `Z11` belegt `mut4.log`.
  - `architecture-fixtures` ist grün im eigenen Lauf; `architecture-check` und `solid-fixtures` sind grün in
    `gates2.log`.
  - Die Gegenprobe der Testkante für `open-iam-access` und `open-iam-provisioning` fehlt. Sie steht unter „Benannt
    statt gebaut“, und die DoD sagt sie nicht zu. „Je ein Beispiel je geänderter Zeile“ ist mit B14 und B12 erfüllt.
- **Satzspeicher nach der ADR Nr. 3 und 4:** erfüllt. Das Double liest die Schemaressourcen und die Probe-Deklaration.
  Die Fälle laufen gegen das Double in `make test` (eigener Lauf) und gegen den Adapter in der Integration (gültiger
  Stempel). Jede Form hat eine Verletzung mit Sollmenge in `ContractViolationTest`, darunter die neuen
  `RECORD_JSON_NOT_CANONICAL` und `RECORD_DATETIME_ROUNDED`. Eine Form ohne Probe scheitert beim Laden
  (`RecordProbeTest`, V-M7). Die Integration prüft vor dem ersten Fall die Bytegleichheit der Deklaration
  (`mut5.log`).
- **`make gates` grün:** belegt für `0024c1105` mit `gates2.log` und `gates-passed.head`. `471eb7645` ändert allein
  Stempel. Den Lauf auf dem Stand nach dem Merge von `main` fährt die Closure.
- **Review-Report:** erfüllt, `docs/reviews/2026-12-12-slice-404-review.md`.
- **Doku bei öffentlichem Vertrag:** erfüllt. `docs/user/eigenen-adapter-schreiben.md` nennt die Probetabellen, und
  die Sensor-Beschreibungen `architecture-check.md`, `solid-check.md` und `integration-test.md` sind nachgezogen. Neue
  Zusagen von `SPEC-446` Nr. 3 c) (Kürzen) erklärt die Anleitung nicht, `PERS-CT-10` meldet sie einem Dritt-Adapter
  aber mit Text.
- **Closure-Notiz, Beobachtungs-Register, Risiken, Paarungen:** Closure-Pflichten; sie sind noch offen.

**Abgleich der DoD mit „Benannt statt gebaut“ und „Ausdrücklich NICHT“:** Keine DoD-Zeile sagt zu, was dort steht.
Die Kante in den Build-Dateien der IAM-Module ist ausgeschlossen, und die DoD verlangt allein die Allowlist. Die
Gegenprobe für `open-iam-access` und `open-iam-provisioning` ist benannt und wird nicht zugesagt.

## Konformität mit ADR und Spec

- **Nr. 1, 2 a), 5, 6 und Fitness Function der ADR:** konform. Belege wie oben, `.a-check.yml` Zeilen 367 und 371 bis
  374.
- **Nr. 3 und 4 der ADR:** konform mit einer Abweichung im Wortlaut (V-2).
- **Spec-Decke:** Der Diff an `spec/specification.md` nennt weder ADR noch Slice oder Welle. Die drei neuen
  Historienzeilen führen allein `SPEC-*`.
- **ADR unverändert:** Der Zweig ändert keine Datei unter `docs/plan/adr/` (`AGENTS.md` §3.5).

## Befunde

### V-1 — MEDIUM, Closure-Pflicht

- `befund`: Am Stand der Verifikation haben zwei Integrationseinheiten keinen gültigen Stempel:
  - `integration-blf-archive-postgresql-jdk21`, Eingang `02efc1ae…`,
  - `integration-open-iam-connector-keycloak-jdk21`, Eingang `fd026e29…`.

  Ursache ist dieser Slice. Beide Einheiten haben `blf-testing` im Eingang, direkt oder über `open-iam-testing`, und
  der Implementer hat allein die Persistenz neu gefahren.
- `quelle`: `SPEC-542` Anm. 10 Nr. 6 a); Hinweis im Agenten-Typ, ein ungültiger Stempel nach `make stempel-check`
  ist ein Befund.
- `folge`: Vor dem Merge nach `main` fährt der Implementer `make integration-test` (Docker) und committet die
  Stempel. Beleg sind danach gültige Stempel in `make stempel-check` ohne Docker.
- `klasse`: Diese Klasse kam schon in der Verifikation von slice-401 vor (dort V-1). Sie tritt auf, sobald ein Slice
  `blf-testing` ändert und allein die Integrationseinheit fährt, die er im Blick hat.

### V-2 — LOW, an den Architect

- `befund`: Nr. 3 von
  [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
  sagt, das Double ordne „`json` als Wert“. Das Double ordnet `json` jetzt nicht und weist jede Form außer dem
  eindeutigen Gleichheitsindex ab.
  - Gedeckt ist das durch Nr. 4 der ADR: Eine Form ohne Probetabelle wird abgewiesen.
  - Gedeckt ist es auch durch `SPEC-446` Nr. 3 f), die im Rang über der ADR steht und nachgezogen ist.
  - Der Wortlaut der ADR und ihre Fitness-Function-Zeile beschreiben aber mehr, als gebaut ist.

  Dazu kommt `SPEC-446` Nr. 3 c), „kürzt …, rundet nicht“. Die Stelle schärft den Port für jeden Adapter, und das
  `Schärft:` der ADR nennt nur Nr. 2 und Nr. 3 f). Die Spezifikation ist ohne CR fortschreibbar, und die Historie ist
  regelkonform. Keine ADR nimmt diese Schärfung aber für sich in Anspruch.
- `folge`: Die Closure-Notiz hält fest, dass der Architect die Einengung bestätigt hat. Weicht er ab, folgt eine
  Folge-ADR. Den Merge blockiert das nicht.

### V-3 — INFO, Plan-Nachtrag

- `befund`: In §3 stehen weiter die Zeile „Ordnung `json` … `RECORD_JSON_ORDER_AS_TEXT`“ der Formtabelle und der Punkt
  „Die Zeile ‚Wert `json`‘ entfällt“ unter „Plan verfeinert“. Beide hebt „Plan korrigiert nach dem Review“ auf. Der
  Plan ist damit vollständig, liest sich aber in der Tabelle falsch.
- `folge`: Die Closure-Notiz nennt die geltende Fassung, also die Korrektur nach dem Review.

## Hinweise für die Closure

- **Läufe:**
  - `make integration-test` wegen V-1.
  - Danach `make gates` auf dem Stand nach dem Merge von `main`.
  - Die drei Durchstiche `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg`, einmal auf
    dem Closure-Stand. Der Diff ändert Code in `blf/testing/blf-testing`, also weder im Core (`blf/core/`,
    `iam/application/`) noch in einem umgestellten Adapter (`SPEC-542` Anm. 10 Nr. 9). Die Ausnahme greift deshalb
    nicht.
- **Umzugsbilanz (slice-405):** Es ist keine Zeile `Fall → Ziel` nötig.
  - Die Dateien unter `memory/` enthalten in der Basis keine Methode mit `@Test`, `@TestFactory` oder
    `@ParameterizedTest`.
  - Keine Fall-Methode fällt weg. `jsons` war ein Abschnitt, keine Test-Methode.
  - Das Gate aus `main` meldet auf `471eb7645` 0 bilanzpflichtige Fälle. Nach dem Merge ist die Basis die Spitze von
    `main`, und der Diff des Slice bleibt derselbe.
- **Risiken aus §6:**
  - Risiko 1 (Double weicht von PostgreSQL ab) ist für `json` eingetreten (F-2) und durch Abweisung behoben, für
    `uuid` und `datetime` über Probe und Integration gemindert.
  - Risiko 2 ist entfallen, die ADR wählt A2.
  - Risiko 3 bleibt offen bis slice-394.

## Verdikt

**DoD am Code erfüllt; ein Lauf fehlt.** F-1, F-2, F-3, F-4, F-5 und F-7 sind behoben, für jeden der vier MEDIUM ist
das mit eigener Mutation belegt. F-6 offen zu lassen ist vertretbar. Durch den Wegfall nach F-2 bleibt keine Zusage
der Spec ohne Fall. Vor dem Merge muss V-1 erledigt sein: `make integration-test` und die Stempel committen. V-2 und
V-3 gehören in die Closure-Notiz.

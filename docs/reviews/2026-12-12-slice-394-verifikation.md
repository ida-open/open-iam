# Verifikation: slice-394 — 2026-12-12

**Gegenstand:** slice-394, Zweig `slice-394`, Stand `15df4fd26` (Basis `6094ebf52`). `15df4fd26` ändert gegenüber
`cd973b05a` allein sechs Dateien unter `stempel/`; die Nacharbeit des Reviews ist `bae3ef31e` (Code) und `cd973b05a`
(Pläne).

**Prüfgrundlage:** DoD, §1, §3 und §6 des Plans; die Nachträge in slice-395, slice-389 und `wave-012-teststufen`; der
neue Plan slice-406; [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) (Nr. 1 a), Nr. 7, §Übergang),
[ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
(Nr. 2), [ADR-0109](../plan/adr/0109-umzugsbilanz-als-gate.md) mit `SPEC-544` Anm. 11, `SPEC-542` Anm. 10;
Review von slice-394 (F-1 bis F-6); Inventur von slice-383.

**Modell:** claude-opus-5-5 · **Rolle:** Verifier

## Läufe (selbst gefahren)

Alle Läufe mit `systemd-run --user --scope -q -p MemoryMax=…` und `timeout`. Kein `make gates`, keine Durchstiche.

- `bash tools/repo/umzugsbilanz.sh` im Arbeitsbaum des Zweigs auf `15df4fd26`: `PASS`, Referenz `main`, Basis
  `6094ebf52`, Fälle der Basis 1975, des Arbeitsbaums 1977, bilanzpflichtig 3, Befunde 0, Hinweise 0. Die Differenz
  stimmt: drei Fälle entfernt, fünf neu (drei Ziele, zwei Filterfälle).
- `bash tools/repo/stempel.sh integration-hash <kennung>` auf `15df4fd26`, ohne Docker, für alle fünf Integrations-
  und Generator-Einheiten (`integration-blf-archive-postgresql-jdk21`, `integration-blf-persistence-postgresql-jdk21`,
  `integration-open-iam-connector-keycloak-jdk21`, `ddl-blf-archive-postgresql`, `ddl-blf-persistence-postgresql`):
  Jeder berechnete Hash ist gleich der Zeile `hash` des eingecheckten Stempels. Der Diff berührt keinen Eingang dieser
  Einheiten.
- Wegwerf-Arbeitsbaum `../open-iam-s394-verif` auf `15df4fd26` (danach entfernt), MemoryMax 6G, je Lauf
  `:open-iam-access:test` mit `--tests` auf `AccessSourcesContractTest` und `RoleResponsibilitiesTest`:

  | Lauf | Stelle | Ergebnis |
  |---|---|---|
  | ohne Mutation | — | Exit 0, 5 Fälle grün |
  | V1: Filter `state == SCHEDULED` zu `state != ENDED` (`ACTIVE` kommt durch) | `RecordPlannedAccess.planned` | rot: „Vormerkungsquelle liefert allein geplante Vormerkungen vor ihrem Ende“ |
  | V2: Beiträge offener Anträge verworfen | `RecordPlannedAccess.planned` | rot: „Vormerkungsquelle hält den ISO-01-Katalog …“ (`planned unter A`) |
  | V3: nicht lesbares Owner-Paar übergangen statt abgewiesen | `RoleResponsibilities.owners` | rot: „Owner-Paare verlangen die kanonische Schreibweise“ |
  | V4: Beginn des Intervalls offen (`validFrom < at`) | `RecordEffectiveRoles.effective` | rot: „Rollenquelle hält den ISO-01-Katalog …“ (`effective unter A am Beginn`) |

  Je Mutation genau ein Fall rot. V1 trifft eine Form des Zustandsfilters, die der Implementer nicht gefahren hat;
  V2 bis V4 treffen die drei umgezogenen Fälle an Stellen außerhalb seiner Mutationstabelle.

## Belege des Implementers (gelesen)

- `gates2.log`: `make gates` mit `exit=0`; `.harness/state/gates-passed.head` nennt `cd973b05a`. Darin
  `umzugsbilanz: PASS … bilanzpflichtig 3, Befunde 0`, `contract-test: Status PASS`, `stempel-check: Selbstprobe und
  Stempel gueltig`, `test-open-iam-access-jdk21/-jdk25 gelaufen PASS`, `:referenzanwendung:compileDurchstichKotlin`.
  `15df4fd26` legt allein die Stempel dieses Laufs ab.
- `mut-N1` bis `mut-N4` (Stand `bae3ef31e`): je `5 tests completed, 1 failed` mit dem Fall, den §3 nennt. Die
  Ersetzung selbst steht nicht im Log (das Skript nimmt sie als Argument). Die eigenen Läufe V1 bis V4 belegen
  dieselben Fälle unabhängig davon.
- `mut-M1` bis `mut-M6` (Stand `1f962ae3b`): Ergebnisse wie in der ersten Mutationstabelle von §3.
- `coverage-check` im Gate-Lauf: `open-iam-access` Zeilen 86.9 %, Untergrenze 55 %, Hinweis auf 85 % bleibt stehen
  (§1).

## Nachschau der Review-Befunde

- **F-1 behoben.** Die erste DoD-Zeile nennt allein `open-iam-access` und die Fälle, die §3 als „Unit access“ stuft;
  die übrigen der 17 Fälle, darunter die von `open-iam-identity`, bleiben mit Träger in §3. Sie widerspricht §1 nicht
  mehr.
- **F-2 behoben.** `AccessSourcesContractTest` führt „Rollenquelle übergeht beendete Zuweisungen“ (`SCHEDULED` und
  `ENDED` derselben Rolle; `effective` und `unended` allein die geplante) und „Vormerkungsquelle liefert allein
  geplante Vormerkungen vor ihrem Ende“ (offen, Ende nach `at`, Ende gleich `at`, Ende vor `at`, `ACTIVE`, `ENDED`;
  erwartet genau die beiden ersten). Die vier Mutationen des Implementers sind laut Log rot; V1 trifft eine fünfte
  Form. §6, die Zusicherungstabelle, „Rest gehalten von“ und der Nachtrag in slice-395 nennen beide Filter und ihre
  Halter. Den neuen Fällen fehlt der Ausschluss in §1, siehe V-1.
- **F-3 behoben.** §4 von slice-395 verlangt für die übernommenen Fälle, die Tabellen von `open-iam-identity` lesen,
  slice-406 in `done/`.
- **F-4 behoben.** Das KDoc der Fixture nennt `AccessContractRequests` als Lieferant der Antragsbeiträge. Das KDoc der
  verbleibenden Durchstich-Fixture („die Komposition bindet die Quellen mit einer Antragsverwaltung ohne Anträge“)
  stimmt: `app.accessReads(governance = true, requests = requests)` mit leeren Rückgaben.
- **F-6 behoben.** §8 von slice-406 sichtet das Register `BEO-ALL` am 2026-12-12 mit vier Treffern.

## DoD

1. **`open-iam-access`: Umzug der „Unit access“-Fälle, Träger der übrigen: erfüllt.** Die drei Fälle laufen in
   `make test` des Moduls (Gate-Lauf `test-open-iam-access-jdk21/-jdk25 gelaufen PASS`, eigener Lauf V0) und fehlen
   im Quellsatz `durchstich` (Umzugsbilanz bilanzpflichtig 3, Befunde 0). Verbleibende Fälle der drei Klassen aus der
   Inventur: 14 (17 − 3). Jeder steht **wortgleich** im §3 seines Trägers, einmal je Plan (Prüfung je Name gegen den
   Text der Pläne): slice-395 elf, slice-389 einer („gewöhnliche Relation wartet auf Revision …“), slice-406 zwei
   („Ruhenssicht bewahrt …“, „Objektlesepfad verlangt die erfasste Mandantenzeitzone“). Dieselben 14 Namen stehen mit
   denselben Trägern in „Stufe je Fall“. Die fünf E-Fälle von `PrincipalIdentityDurchstichTest` gehören nicht zu den
   17 (Inventur von slice-383) und sind nicht Gegenstand.
2. **Kein Verlust beim Umzug: erfüllt.** Gegen den Bestand auf `6094ebf52` geprüft:
   - Kataloge: Der Ziel-Fall fährt denselben Testkit-Katalog mit derselben Fixture (Rollen, Zuweisungen `SCHEDULED`,
     Vormerkungen `SCHEDULED` ab `time + 5 s`, Anträge über `AccessContractRequests`). Die Zählung „ohne
     Datenzugriff“ läuft über einen Proxy an `RecordStore` und `ObjectStoreReads` statt an JDBC-Anweisungen; jede
     JDBC-Anweisung der Quellen geht über einen dieser Ports, die Prüfung ist mindestens so streng (Mutation M2/M3
     rot). Was die Ziel-Fälle nicht prüfen, den Weg über `Basiskomposition.accessReads` und PostgreSQL, halten die
     Rest-Fälle. Gelesen: „Rollen aus Zuweisungssätzen …“ prüft `ENDED`, Intervallgrenzen und `OpenAssignRequest`
     über `accessReads(governance = true, requests = …)`; „Vormerkungen stammen …“ prüft `ENDED`, `ACTIVE`,
     abgelaufen, am Ende, `PORT_NOT_CONFIGURED`, gebundene Anträge und `TransactionFailed` `UNAVAILABLE`. Keine
     Rest-Zelle behauptet mehr, als ihr Halter prüft.
   - Owner-Abweisung: gleicher Eintrag (Leerzeichen nach dem Komma), gleiche Erwartung `POLICY_UNAVAILABLE`. Die
     Rest-Zelle „Owner-Paare bleiben …“ hält die Owner-Liste über PostgreSQL und die Komposition. Die Zusicherungszeile
     nennt zusätzlich „Rolle über `PostgresRegisteredObjectStore` geändert“; das `assertTrue(objects.update(…))` war
     Aufbau, keine Zusage über Access, und der Rest-Halter legt die Rolle an statt sie zu ändern (INFO, V-3).
   - Mutation je Fall rot: Rollenquelle (M1, M2), Vormerkungsquelle (M3, M4), Owner (M5) beim Implementer; V2 bis V4
     im eigenen Lauf auf dem committeten Stand.
3. **`make gates` grün: erfüllt** auf `cd973b05a`, `15df4fd26` nur Stempel. **Läufe der Closure: offen.** Der Diff
   ändert `open-iam-access` und den Quellsatz `durchstich` von `referenzanwendung`, kein Projekt der Zeile
   „Umgestellte Adapter“ (`SPEC-542` Anm. 10 Nr. 9); die drei Durchstiche laufen an der Closure. Die Integrations-
   und Generator-Stempel sind auf `15df4fd26` gültig (eigener Lauf oben); `make stempel-check` nennt im Gate-Lauf
   keine Einheit.
4. **Review: erfüllt.** `docs/reviews/2026-12-12-slice-394-review.md`.
5. **Doku-Update: erfüllt.** `docs/developer/bauen-und-testen.md` (Ort und Doubles), `harness/README.md` (Zeile
   `make test`: „Access“), `harness/sensors/durchstich.md` (Katalog der Verantwortung bleibt, Rollen und Vormerkungen
   in `make test`). Keine Zahl aus dem Bestand.
6. **Closure-Notiz, Register, Risiken, Paarungen: offen.** Sache der Closure.

Abgleich der DoD mit „Ausdrücklich NICHT“ (§1) und den Grenzen der Vorgänger: Keine DoD-Zeile sagt mehr zu, als §1
erlaubt; F-1 ist damit erledigt. Die Untergrenze von `open-iam-access` ist nicht angehoben; die Kante liegt allein
in `open-iam-access`
([ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
Nr. 2 a)). Für den Diff siehe V-1.

## Konformität mit ADR und Spec

- [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 1 a): Die Ziel-Fälle binden allein Logik von
  `open-iam-access` gegen die Doubles des Testkits; kein Fake eines Ports mit Vertragsfällen. `AccessMemory.counted`
  reicht jeden Aufruf unverändert weiter.
- [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
  Nr. 2 a) und c): Kante im Modul, das seine Fälle umzieht; die Fälle mit Komposition, Engine oder zweitem Modul
  bleiben und haben Träger. Die Abweisung der Schemaressource von `open-iam-identity` (Schlüssel allein aus
  `tenant_id`) trägt slice-406, mit der Prüfung des Re-Evaluierungs-Triggers vor dem Start.
- [ADR-0109](../plan/adr/0109-umzugsbilanz-als-gate.md), `SPEC-544` Anm. 11 Nr. 3: Tabelle `### Fall → Ziel` in §3,
  Kopfzeile genau, Ziel als Testmethode, Rest als Testmethode; Klammerzusätze nach der Angabe sind Prosa, das Gate
  löst die Angabe auf (eigener Lauf `PASS`).
- `SPEC-542` Anm. 10: Kein Eingang einer Integrations- oder Generator-Einheit geändert.

## Befunde der Verifikation

### V-1 — §1 schließt neue Fälle aus, die Nacharbeit liefert zwei (LOW, am Plan)

§1: „Keine neuen Fälle — der Slice zieht um, was es gibt“. Die Nacharbeit zu F-2 fügt „Rollenquelle übergeht
beendete Zuweisungen“ und „Vormerkungsquelle liefert allein geplante Vormerkungen vor ihrem Ende“ hinzu. Sie halten
Zusicherungen, die auch der entfernte Durchstich-Fall nicht hielt, also keinen Umzug. §3 nennt sie (Datei-Tabelle,
Zusicherungen, zweite Mutationstabelle), §1 nicht. Der Plan wurde nach dem Code geändert: `bae3ef31e` (Code, 15:26)
vor `cd973b05a` (Plan, 15:29). Am Code ist nichts zu ändern. Die Fälle sind richtig und durch Mutationen belegt.
An der Closure erhält §1 eine Ausnahme für diese beiden Fälle mit Begründung: Review F-2, Zustandsfilter in
`make test`.

### V-2 — Risiko 3 eingetreten (INFO, für die Closure)

Die Zeilenabdeckung von `open-iam-access` ist 86.9 % bei einer Untergrenze von 55 % (Gate-Lauf). Der Hinweis auf
85 % bleibt nach §1 stehen. Ausgang „eingetreten“ mit diesem Wert.

### V-3 — Zusicherungszeile „geändert“ ohne Halter (INFO)

Zusicherungstabelle, Zeile „kanonische Schreibweise · Rolle über `PostgresRegisteredObjectStore` geändert und über
die Komposition gelesen“: Der Rest-Halter „Owner-Paare bleiben …“ liest über PostgreSQL und die Komposition, ändert
die Rolle aber nicht. Das Ändern war Aufbau des entfernten Falls, keine Zusage über Access. Die Spalte
„Rest gehalten von“ der Tabelle `Fall → Ziel` behauptet es nicht. Ein Halter fehlt also nur der Zeile, nicht dem
Gate. Wahlweise streicht die Closure „geändert und“ oder schreibt „angelegt“.

## Plan gegen Code

Der Code tut nichts, was der Plan nicht vorsieht. Die Datei-Tabelle in §3 deckt jede geänderte Datei außer dem
Review-Report. Nachzutragen an der Closure:

1. §1: Ausnahme für die beiden Filterfälle (V-1).
2. §7: Durchstiche (`make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg`) mit Exit 0, Commit
   und Dauer je Target. Das Aggregat der Integration läuft nur, wenn `make stempel-check` auf dem Stand für `main`
   eine Einheit nennt; auf `15df4fd26` ist keine ungültig.
3. §7: diese Verifikation mit den Mutationen V1 bis V4 auf `15df4fd26`; die Finding-Klassen des Reviews; die
   Ausgänge der Risiken in §6 (Risiko 3 eingetreten, V-2; Risiko 6 durch die Filterfälle in `make test` entschärft).
4. Optional: Wortlaut der Zusicherungszeile (V-3).

**Integrationsstempel:** keine ungültig auf `15df4fd26`. Wird der Zweig vor der Closure auf ein neues `main`
gesetzt (slice-402 läuft parallel), gilt die Aussage für den neuen Stand erst nach einem erneuten
`stempel.sh integration-hash` bzw. `make stempel-check`.

## Verdikt

**DoD-konform bis auf die Closure-Pflichten; ADR und Spec gefolgt.** Die drei umgezogenen Fälle halten jede
Zusicherung ihrer Durchstich-Vorgänger oder nennen den Halter des Rests. Jede Rest-Zelle deckt sich mit dem, was ihr
Halter prüft. Die 14 verbleibenden Fälle stehen wortgleich bei ihren Trägern. Eigene Mutationen auf dem committeten
Stand sind rot. F-1, F-2, F-3, F-4 und F-6 sind behoben.

Offen für die Closure: V-1 (§1 nachziehen), die Durchstiche, §7. Nichts davon verlangt eine Änderung am Code.

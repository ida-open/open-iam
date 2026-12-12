# Verifikation: slice-395 — 2026-12-12

**Gegenstand:** slice-395, Zweig `slice-395`, Stand `e5c858fff` (Basis `3ced2ce65`). Die Nacharbeit des Reviews ist
`ff0a85659` (Sensor-Beschreibung, KDoc, Plan §3 und §6, tote Zweige im Durchstich) und `e5c858fff` (Stempel).

**Prüfgrundlage:** DoD und §3 des Plans mit „Stufe je Fall“, „Fall → Ziel“, „Durchsicht der Verdrahtung“ und
„Mutationen“, §4 mit dem Ergebnis des Architects zu R-6;
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
[ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md),
[ADR-0109](../plan/adr/0109-umzugsbilanz-als-gate.md),
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md); `SPEC-542` Anm. 10, `SPEC-544`,
`SPEC-061`; Review von slice-395 (F-1 bis F-4, I-1 bis I-6).

**Modell:** claude-opus-5-5 · **Rolle:** Verifier

## Läufe (selbst gefahren)

Alle Läufe mit `timeout` und `systemd-run --user --scope -p MemoryMax=…` (Gradle 6G bzw. 8G, Skripte 2G). Kein
`make gates`, kein ganzer Durchstich. Vor dem Durchstich-Lauf zeigte `pgrep -ax make` kein `make durchstich*` und kein
`make integration-test*`.

- Wegwerf-Arbeitsbaum `../open-iam-s395-verify` auf `e5c858fff`; danach entfernt, Compose-Container entfernt.
- `:blf-policy:test --tests '*RightsChangeGuardTest'`, `:blf-testing:test --tests '*ModellKatalogTest'`,
  `:referenzanwendung:test --tests '*BasiskompositionTest'`: Exit 0. JUnit XML: 17, 6 und 19 Fälle, 0 Fehler. Die zehn
  Ziele aus „Fall → Ziel“ und die zwei „Unit, dazu E2E“ laufen unter ihrem Namen.
- `bash tools/repo/umzugsbilanz.sh`: Exit 0, `PASS`. Basis `3ced2ce65` (`git merge-base HEAD main`), 1985 Fälle der
  Basis, 1987 des Arbeitsbaums, bilanzpflichtig 10, Befunde 0, Hinweise 6 („Ziel hält alles“). Das Plus von zwei sind
  die Unit-Fälle von defektem Inhalt und fremdem Nachweis, deren Quellfälle als E2E bleiben.
- `make stempel-check` im Arbeitsbaum des Implementers: Exit 0, nennt drei Integrations-Einheiten ohne gültigen
  Stempel (V-1).
- Fallzahl im Quellsatz `durchstich`, `@Test` gezählt: 218 auf `3ced2ce65`, 208 auf `e5c858fff`; je Klasse wie in §3
  (3 → 2, 3 → 2, 5 → 4, 3 → 2, 8 → 6, 13 → 11, 5 → 3).
- Eigene Mutationen, je einzeln, danach zurückgesetzt:

  | Nr. | Mutation | Lauf | Ergebnis |
  |---|---|---|---|
  | V1 | `ModelRightsChangeGuard.endsAssignmentsOnly`: `principalLinks.isEmpty()` entfällt | `RightsChangeGuardTest` „im Kontext PROCESSING laesst der Rechtevergleich allein das Beenden zu“ | rot, Abwandlung „Principal-Zuordnung“: `Allow([])` statt `Reject(POLICY_UNAVAILABLE)` |
  | V2 | `ModelCaseReader.attributes`: Grenze nur für Pfade auf `amounts`, der skalare Wert `amount` bleibt ungeprüft | `ModellKatalogTest` „signierte Modellprüffälle halten die registrierte Dezimalgrenze auch in Listen ein“ | rot, Zeile 169 (erwarteter Inhaltsfehler fehlt) |
  | V3 | `Basiskomposition.rightsGuard`: Personenquelle liefert für jeden Handelnden leere Identitäten | `ProzessRechtePostgresTest` „die Verarbeitung beendet eine fremde Zuweisung, aber keine, die ein eigenes Verbot aufhebt“ gegen PostgreSQL | rot: die Zuweisung der eigenen Identität endet `REVOKED` statt `ACTIVE` zu bleiben |

## Belege des Implementers (gelesen)

- `gates2.log` (18:54, nach `e5c858fff` um 18:52): Lauf bis `stempel-check: Selbstprobe und Stempel gueltig`,
  `BUILD SUCCESSFUL`, Umzugsbilanz `PASS` (10 bilanzpflichtig, 0 Befunde), `contract-test` `PASS`, `coverage-check`
  0 Module unter der Untergrenze. `.harness/state/gates-passed.head` nennt `e5c858fff`. Der Lauf nennt dieselben drei
  ungültigen Integrations-Stempel wie V-1.
- `c2.log` (18:48): `:referenzanwendung:compileDurchstichKotlin` übersetzt den Quellsatz nach der Änderung von I-5;
  `test2.log` und `gates2.log` zeigen ihn danach `UP-TO-DATE`.
- `mut.txt` mit `mutate.sh` und `mutations.py`: B1 bis B4, G1, G2, M1 bis M6 rot, je im Ziel ihres Falls.
- `krun.txt` mit `krun.sh`, `kmut.py`, `dclass.sh`, `k-base*.log`, `k-K1.log` bis `k-K5.log`: Basislauf der Halter
  grün, K1 bis K5 rot in genau dem Halter, den ihre Zelle nennt. Der Wegwerfbaum der Läufe ist entfernt. Das trägt den
  Beleg trotzdem: Zwischen `c79de83e1` und `e5c858fff` ändert sich unter `blf/` und `referenzanwendung/src/` allein KDoc
  in `ModellKatalogTest` und `ModellWelt` sowie `RuleExamples.case` im Durchstich (I-5); kein `src/main`, keine
  Halter-Klasse.

## Nachschau zum Review

### F-1: behoben, Klasse vollständig gelesen

Gelesen ist jeder Satz in `harness/sensors/durchstich.md`, `docs/developer/bauen-und-testen.md` und den Zeilen
`make test` und `make durchstich` in `harness/README.md`, der einen der zehn Fälle oder ihren Gegenstand berührt.
Gesucht wurde nach Gegenstand, nicht allein nach Namen: Ziel-IDs, Intake und Brokerbindung, Installationswerte und
Korrelation, Provisionierungstyp und Wächter, `PROCESSING`, Verlängern, historische Signaturen und Quittung,
Aktivierungsform, Dezimal- und Snapshot-Grenze, Relationsziel, Abweisungen und Ladeaudit des Modells.

| Stelle | Satz | Urteil |
|---|---|---|
| `durchstich.md`, Prozessrechteprobe | „der Fall zur Erlaubnis das Ergebnis der Prüfung“; „Dass im Kontext `PROCESSING` allein das Beenden … prüft `make test` in `blf-policy` am Wächter“ | stimmt: die beiden Wächterfälle laufen in `RightsChangeGuardTest`, der Erlaubnisfall bleibt |
| `durchstich.md`, Brokerkomposition | „Dass der Start mit Prozessrolle eine Brokerbindung erfordert, prüft `make test` in `referenzanwendung` am Konstruktor der Komposition“ | stimmt |
| `durchstich.md`, signierter Policy-Stand | „prüft die numerische Gleichheit mit Dezimalwerten aus PostgreSQL“ | stimmt: der verbliebene Fall installiert `numeric-equal` und `numeric-distinct` innerhalb der Grenze |
| `durchstich.md`, PostgreSQL-Policy-Proben | „Signierte Zeitregeln belegen die Entscheidung. Die Dezimalgrenze der Prüffälle (Snapshot-Grenzen) und fehlende Relationsziele prüft `make test` in `blf-testing` mit `ModellKatalogTest`“ | stimmt; der Zeitfall „Mikrosekundengrenze“ bleibt im Durchstich |
| `durchstich.md`, BLF-Modellfall | „Er prüft Policy-Entscheidungen auf Objektwerten, Attributschutz, Abweisungen und Lade-Audit“ | stimmt: „Fehler bei Prueffaellen …“ (Abweisungen) und die beiden Fälle „Unit, dazu E2E“ (Lade-Audit) bleiben im Durchstich |
| `durchstich.md`, Paketaktivierungsprobe | „eine veränderte historische Quittung“ | gehört zu `RuleActivationPostgresTest`, nicht zu den zehn Fällen |
| `durchstich.md`, E2E-046 | installierte Korrelationsform an Objektbefehlen | beschreibt verbliebene Fälle; die ungültigen Installationswerte nannte der Satz nie |
| `bauen-und-testen.md`, `ModellKatalogTest` | Einreichen, Integrität und Geltungsraum beim Laden mit Audit `LOADED`, Reihenfolge der Aktivierung; Verdrahtung über `make durchstich` | stimmt mit den sechs Fällen |
| `harness/README.md`, `make test` | „Modell, Ladeaudit, …, Policy“ | stimmt; die Konfigurationsfälle fallen unter den schon vorher gestempelten `BasiskompositionTest` |
| `harness/README.md`, `make durchstich` | „Regelarithmetik, Grenzen, …, Policy, Rechte“ | stimmt: „Grenzen“ trägt weiter der Zeitfall an der Mikrosekundengrenze, „Rechte“ die sechs verbliebenen Fälle von `ProzessRechtePostgresTest` |

Zu doppelten Ziel-IDs, Provisionierungstyp, historischen Signaturen und Aktivierungsform steht in keiner der drei
Dateien ein Satz; das war schon auf `3ced2ce65` so. Kein Satz rechnet einen der zehn Fälle einer Stufe zu, in der er
nicht läuft. Die Klasse „Sensor-Zeile nicht nachgezogen“ tritt in dieser Runde nicht wieder auf.

### F-2 bis F-4, I-4, I-5: erledigt

- **F-2.** Die Klasse `ModellWelt` und `OhneIdentitaet` sagen jetzt, dass der lokale Schritt die Identität ohne Audit
  abweist; die Gleichheit mit der Referenzanwendung ist nicht mehr behauptet.
- **F-3.** §3 nennt `MemoryPolicyData` mit `PolicyDataSourceContract` und nicht mehr `MemoryRecalculationStore`; lokal
  bleiben `AuthorizationStep` und `AuditWriter`, wie im Code. Die Zelle „Historische Signaturen“ nennt
  `ModellWelt.changeReceipt` als Kopie von `KatalogWelt.changeReceipt`. Die Kopie gibt den alten Wert nicht zurück;
  der Fall braucht ihn nicht.
- **F-4.** Das KDoc von „Aktivierungsform …“ nennt Identität und Erlaubnis, nicht mehr den Mandanten.
- **I-4.** §6 nennt das Risiko zum Feldpfad der Dezimalliste nach `SPEC-387` Nr. 9 b)(1).
- **I-5.** `RuleExamples.case` baut die Anfrage jetzt als `mapOf(resource, action, principal)`. Jeder verbliebene
  Aufruf von `case` übergibt `object.read` (Zeilen 62, 63, 76, 77); für diese Aktion setzten die entfernten Zweige
  nichts, und die Reihenfolge der Schlüssel ist dieselbe. Die drei verbliebenen Fälle bekommen also dieselben
  Prüffälle. `DOCUMENT_LINK` nutzen weiter `TenantPolicyGraphDurchstichTest` und `TenantPolicyGraphModel`; entfernt
  ist allein der Import in dieser Datei.

### slice-389 §3: alle 23 E2E-Fälle wortgleich

Aus „Stufe je Fall“ sind die 23 Zeilen mit „E2E“ in der Stufe gezogen (21 E2E, zwei „Unit, dazu E2E“). Jede steht als
`Klasse „Name“` genau einmal in §3 von slice-389, und jede nennt eine Methode, die auf `e5c858fff` unter diesem Namen
im Quellsatz `durchstich` steht. Die Frage zu `durchstich-record-values.yaml` steht dort mit.

### I-3 und Rest-Zellen (Stichprobe)

Gegen ihren Halter gelesen: „Verlängern“ und „Allein das Beenden“ → „die Verarbeitung beendet …“; „Historische
Signaturen“ → „ausgeliefertes Modell …“; „Aktivierungsform“ → „Fehler bei Prueffaellen …“ und „ausgeliefertes
Modell …“; „Dezimalgrenze, Relationsziel“ ohne Komposition (`TenantPolicyGraphFixture` baut Katalog und Policy selbst,
von `Basiskomposition` nutzt sie allein die statische `registry`). Jeder Halter existiert unter dem genannten Namen.

I-3 nannte für die Wächter-Zellen allein die Rollenquelle mit Mutation (K1). V3 trifft die Personenquelle derselben
Verdrahtung und macht denselben Halter rot. Damit ist die Zusicherung „Wächter mit … Rollenquelle aus `open-iam-access`,
Personenquelle aus `open-iam-identity`“ in beiden Quellen belegt.

### I-6: Commit der Mutationstabelle

`c79de83e1` liegt bisher allein auf `slice-395`. Nach `AGENTS.md` §6 muss ein Beleg mit Commit einen Commit auf
`main` nennen. Geht der Zweig ohne Rebase nach `main`, gilt der Beleg. Nach einem Rebase nennt §3 bzw. §7 den
Nachfolger auf `main` und die Dateien, die sich bis dahin ändern; nach dem Absatz „Belege des Implementers“ sind das
unter `blf/` und `referenzanwendung/src/` allein KDoc und `RuleExamples.case`.

## DoD

1. **Stufe je Fall, Unit in `make test`, E2E bei slice-389: erfüllt.** Die vier Konfigurationsfälle laufen in
   `BasiskompositionTest` gegen eine Verbindung, die wirft, und einen `SecretProvider`, der wirft; kein Port mit
   Vertragsfällen wird gebaut. Die zwei Wächterfälle laufen in `RightsChangeGuardTest` über `GuardWorld`. Die sechs
   Modellfälle laufen in `ModellKatalogTest`; `ModellWelt` nimmt jeden Port mit Vertragsfällen aus den Test-Fixtures
   (`SatzWelt`, `MemoryObjectStore`, `MemoryOutboxStore`, `MemoryCommandStore`, `MemoryPolicyData`). Lokal sind allein
   `AuditWriter` und `AuthorizationStep`, für die das Testkit keine Vertragsfälle führt (Review I-2). Die zehn Fälle aus
   „Fall → Ziel“ fehlen im Quellsatz (Zählung und Umzugsbilanz). Die zwei „Unit, dazu E2E“ stehen in beiden Stufen.
   Die 23 E2E-Fälle stehen wortgleich in slice-389.
2. **Kein Verlust beim Umzug: erfüllt.** §3 nennt je verlagertem Fall Quelle, Ziel und jede Zusicherung mit
   Entsprechung; das Review hat sie Zusicherung für Zusicherung gegen die Quelle gelesen. Mutationen je Unit-Fall: B1
   bis B4, G1, G2, M1 bis M6 (`mut.txt`), dazu V1 und V2. Für jede Zelle „gehalten von“ über Verdrahtung ist eine
   Mutation der Komposition rot gegen PostgreSQL: K1 bis K5 (`krun.txt`), dazu V3. Die Läufe von K1 bis K5 und B, G, M
   lagen in einem eigenen Arbeitsbaum des Stands `c79de83e1` (I-6).
3. **`make gates` grün: erfüllt auf `e5c858fff`** (`gates2.log`, `gates-passed.head`). Durchstiche und das Aggregat
   der Integration sind Sache der Closure (V-1, V-2).
4. **Review: erfüllt.** `docs/reviews/2026-12-12-slice-395-review.md`.
5. **Doku-Update: erfüllt.** `harness/sensors/durchstich.md`, `docs/developer/bauen-und-testen.md` (F-1 oben). Ein
   öffentlicher Vertrag ist nicht berührt; der Diff ändert unter `src/main` nichts.
6. **Closure-Notiz, Register, Risiken, Paarungen: offen.** Sache der Closure.

Abgleich mit „Ausdrücklich NICHT“ (§1) und den Grenzen der Vorgänger: Keine DoD-Zeile sagt etwas zu, das dort
ausgeschlossen ist. „Keine neuen Fälle“: Die zwölf Unit-Fälle sind die zehn umgezogenen und zwei Kopien von Fällen, die
als E2E bleiben; DoD Nr. 1 nennt diesen Fall. „Kein Umbau des Hauptcodes“: kein `src/main` im Diff. „Keine Untergrenze
anheben“: `tools/repo/coverage/` ist unberührt. „Keine Adapterfälle“, „keine E2E-Fälle“: Die E2E-Fälle bleiben im
Quellsatz und gehen an slice-389. Die Grenzen von slice-392, slice-394, slice-402 und slice-403, aus denen §3 Fälle
übernimmt, sind eingehalten: Jeder übernommene Fall steht in „Stufe je Fall“ mit Stufe und Grund.

Konformität mit den ADRs: Die Stufen folgen `SPEC-542` Anm. 10 Nr. 1 nach
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 1 in der Auslegung des Architects (§4). Unter
`referenzanwendung/src/test` importiert nichts `blf.testing`, `SPEC-061` ist eingehalten. Kein Kern-Modul bekommt eine
Kante zu den Test-Fixtures
([ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
Nr. 2 b)); die neue Kante `testImplementation(project(":blf-policy"))` in `blf-testing` hält `make architecture-check`
in `make gates`. Die Umzugsbilanz ([ADR-0109](../plan/adr/0109-umzugsbilanz-als-gate.md), `SPEC-544`) ist `PASS`. Die
Durchstiche bleiben nach [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)
der Closure; der Diff liegt in `referenzanwendung/`, nicht allein in umgestellten Adaptern, die Ausnahme von den
Durchstichen gilt also nicht.

## Befunde der Verifikation

### V-1 — Integrations-Stempel ungültig (Closure)

`make stempel-check` nennt auf `e5c858fff` drei Einheiten ohne gültigen Stempel:

- `integration-blf-archive-postgresql-jdk21`
- `integration-blf-persistence-postgresql-jdk21`
- `integration-open-iam-connector-keycloak-jdk21`

Nach der Regel der Verifikation ist das an der Closure ein Befund. DoD Nr. 3 verlangt dort ohnehin das Aggregat der
Integration ([ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) §Übergang Nr. 4 a)). Vor dem Gang nach
`main` läuft `make integration-test`, die Stempel werden committet, und `make stempel-check` nennt danach keine
Einheit mehr. Der Code ist davon nicht betroffen.

### V-2 — `main` ist weitergegangen (Closure)

`main` steht auf `bfa8af1f8`; seit der Basis kamen die Übernahme von slice-360 und Verweise auf ihn. Keine Datei
überschneidet sich mit dem Diff dieses Slice. Nach dem Zusammenführen laufen `make gates`, die drei Durchstiche und
`make integration-test` auf dem Stand, der nach `main` geht. Zum Merge mit dem Zweig `slice-360` siehe Review I-4: Die
Erwartung des Feldpfads in „signierte Modellprüffälle …“ und die Stempel von `blf-policy`.

### I-1 — Parameter ohne abweichenden Aufrufer (INFO)

`RuleExamples.numericModel` in `TenantPolicyRuleDurchstichTest` behält die Parameter `deniedAmount` und
`deniedAmounts`. Seit der Dezimalfall umgezogen ist, ruft ihn allein „signiertes Modell vergleicht Dezimalwerte …“
mit den Vorgaben. Das ist dieselbe Art wie Review I-5, ohne Wirkung auf einen Fall; slice-389 kann es beim Überführen
des Quellsatzes mitnehmen.

## Plan gegen Code

Plan und Code stimmen überein: Datei-Tabelle, Stufen, die zehn Zeilen „Fall → Ziel“ (Testnamen der Ziele wie in der
Quelle, Umzugsbilanz `PASS`), die Fallzahlen je Klasse, die Durchsicht der Verdrahtung und die Mutationstabelle. Die
Doubles in §3 sind nach F-3 die des Codes. Keine Abweichung.

Nachzutragen an der Closure:

1. §7: Exit und Commit der drei Durchstiche und von `make integration-test`, Dauer je Target; `make stempel-check`
   ohne genannte Integrations-Einheit (V-1).
2. §7 oder §3: Commit der Mutationen auf `main` nach `AGENTS.md` §6 (I-6); V1 bis V3 dieser Verifikation als weitere
   Belege mit Stand `e5c858fff`.
3. §7: Ausgang jedes Risikos aus §6 — Risiko 3 (Feldpfad) hängt am Merge mit slice-360 (Review I-4).

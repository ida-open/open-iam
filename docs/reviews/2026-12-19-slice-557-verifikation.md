# Verifikation für Slice 557 vom 2026-12-19

**Review-Art:** Verifikation, gegen DoD, Spec und Entscheidungen (`v7.0.0` · `regelwerk/modul-11-verification.md`).

**Gegenstand:** `8bc516b71` auf Zweig `slice-557` (Diff `8dde550b4..8bc516b71`, Basis `git merge-base main`). Der
Gate-Nachweis liegt auf `47e9d6940`; `8bc516b71` ändert danach allein
`stempel/integration-blf-persistence-postgresql-jdk21`.

**Rolle:** Verifier · **Modell:** Claude (claude-opus-5-5) · **Datum:** 2026-12-19.

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext:**

- slice-557 §1 bis §8 am Stand `8bc516b71`: Ziel, „Ausdrücklich NICHT“, DoD, Dateitabelle, Satztabelle, Mutationen je
  Stelle, §6 mit den Hinweisen F-6 bis F-8, E2E-Prüfung.
- Spec-Commits des Slice `182c41888`, `e3f2865eb`, `cfe337fc4`: `SPEC-441` Nr. 2 a) mit (1) und Nr. 9 (`PERS-CT-28`,
  Absatz nach der Tabelle), `SPEC-388` Nr. 7 e), Historienzeile.
- [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) b),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g).
- [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
  Nr. 2 b) und 3, [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a) und b),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md).
- Spec-Review `98ccb8cc2` mit Nachschau `2b237acbb`; Code-Review `896bc27a4` mit Nachschau `c6e79327f`; N-1 der
  Nachschau in `18be076d9` und `47e9d6940`.
- `AGENTS.md` §3.7, §3.8, §4, §6.

---

## Laufbelege

Alle Läufe in einer Wegwerfkopie `8bc516b71` (eigener Arbeitsbaum, eigener Zweig, danach entfernt). Gradle direkt
über den Wrapper, offline, ohne Stempel-Lauf, unter `systemd-run` mit `MemoryMax=8G` und `timeout`.

| Lauf | Exit | Ergebnis |
|---|---|---|
| `make stempel-check` | 0 | „Selbstprobe und Stempel gueltig“; 47 von 49 Einheiten übernommen |
| `stempel.sh integration-hash` je Integrations- und Generator-Einheit | 0 | `integration-blf-persistence-postgresql-jdk21`, `integration-blf-archive-postgresql-jdk21`, `integration-open-iam-connector-keycloak-jdk21`, `ddl-blf-persistence-postgresql`, `ddl-blf-archive-postgresql`: Hash gleich dem Stempel, `PASS`; keine Einheit ohne gültigen Stempel |
| Grundlauf `:blf-persistence-postgresql:test` (`PostgresAbortedTransactionTest`, `PostgresRecordQueryTest`), `:blf-testing:test` (`MemoryLockAbortTest`, `ContractGateTest`, `ContractViolationTest`, `PseudonymViolationTest`) | 0 | 5, 9, 1, 11, 684 und 646 Fälle grün |
| V1 bis V10 | siehe Mutationen | je Mutation einzeln, danach mit `git checkout` zurückgenommen, Arbeitsbaum sauber |

`make gates` ist nicht erneut gefahren: Der Nachweis `.harness/state/gates-passed.head` nennt `47e9d6940`, und der
einzige spätere Commit ändert einen Integrationsstempel, den `make stempel-check` oben auf `8bc516b71` hält. Die
Integrationseinheiten sind nicht gefahren (Docker); ihr Beleg ist der gültige Stempel und der Bericht des Laufs im
Arbeitsbaum des Implementers: `contract-test.xml` der Einheit `integration-blf-persistence-postgresql-jdk21` führt
`PERS-CT-28 (Teil)` ohne `failure` für `postgresql.record-store`, `postgresql.counter-store`,
`postgresql.recalculation-store` und beide Aufbauten von `relation-store`; die JUnit-Datei von
`PolicyFristIntegrationTest` zwei grüne Fälle (0,25 s und 0,71 s). E2E-Targets sind nach `SPEC-542` Anm. 10 Nr. 1
nicht gefahren.

### Mutationen

| ID | Stelle · Mutation | Exit | Roter Fall |
|---|---|---|---|
| V1 | `JdbcTransaction.Observer` · „if (cause is SQLException) aborted = true“ entfernt (Abbruch-Merker) | 1 | „jede SQLException an einem beobachteten Objekt …“, „nach dem Abbruch erreicht kein Aufruf …“ |
| V2a | `withinPolicyBudget` · Zweig `SQLException` setzt `aborted = false` | 1 | „der Lesegang der Policy bricht ab ausser nach POLICY_UNAVAILABLE“ |
| V2b | `withinPolicyBudget` · Zweig `TransactionFailed` fängt jede `RuntimeException` (Abbruch auch nach `POLICY_UNAVAILABLE`) | 1 | derselbe Fall (`57014` schreibt nicht mehr fest) |
| V2c | `PostgresPolicyBudget.TRANSACTION_STATES` ohne `"40"` | 0 | **keiner**, ganzer Test-Task grün (V-1) |
| V2d | `TRANSACTION_STATES` ohne `"2D"` | 0 | **keiner** (V-1) |
| V2e | `TRANSACTION_STATES` leer | 1 | allein `PostgresPolicyBudgetTest` „Verbindungsverlust …“ (Klasse `08`) |
| V2f | `isPolicyReadFailure` ohne `reading &&` | 0 | **keiner** (V-1) |
| V2g | `isPolicyReadFailure` ohne Ausschluss von `CONFLICT` | 0 | **keiner** (V-1) |
| V3 | `Observer` · Prüfung von `unwrap` entfernt | 1 | „beobachtete Argumente erreichen die Verbindung als sie selbst …“ |
| V4 | `RELEASING` allein `close` | 1 | „nach dem Abbruch erreicht kein Aufruf die Verbindung“ |
| V5 | `MemoryTransaction.write` · Schreibfehler ohne `abort` | 1 | `ContractGateTest`, `PERS-CT-28` (memory) |
| V6 | `MemoryRelationStore.insert` · zweite `relationId` ohne `aborting` | 1 | `ContractGateTest`: „FAIL relation-store PERS-CT-28 (memory): … normaler Rückkehr …“ |
| V7 | `PostgresRecordStore.find` · `throw failure` statt `tx.aborting(failure)` | 1 | `PostgresRecordQueryTest` „instabile gesperrte Seite …“ |
| V8 | `PostgresPolicyDataSource.view` · `requireOpen` entfernt | 1 | „nach dem Abbruch erreicht kein Aufruf die Verbindung“ |
| V9 | `connectionFor` · `requireOpen` entfernt | 1 | derselbe Fall |
| V10 | `MemoryUnitOfWork.execute` · `requireOpen` vor `commit` entfernt (Double schreibt nach der Verletzung fest) | 1 | `ContractGateTest`, `MemoryLockAbortTest` |

V1, V2a, V2b, V3, V4, V7, V8, V9 und V10 bestätigen die Zeilen der Mutationstabelle in §3 auf dem Endstand. V10 ist
die Mutation des Doubles, die der zweite Liefer-Punkt verlangt. Die Zeilen der Integrationseinheit (Zähler,
`checkReplayedJobId`, `PostgresRecalculationStands`, Abbruch vor dem Commit, Fortsetzung nach `POLICY_UNAVAILABLE`)
sind nicht nachgefahren; die Protokolle M1 bis M7, P1 bis P8, R1 bis R9 und N1 liegen nicht im Repository, gelesen
sind sie über §3 und die Nachschau des Code-Reviews.

### Pflichtfälle nachgerechnet

**`PERS-CT-28` Ausführung 5** (`AbortedTransactions.counterAfterConflict`): `RIGHTS` von A ist nie erhöht, Stand 0.
`ADVANCE` ohne `expected` liest 0 und schreibt 1 in der Transaktion. `ADVANCE` mit `expected` 0 liest 1; `1 ≠ 0`
ergibt `CONFLICT` (`SPEC-441` Nr. 3 a)), am Adapter über `tx.aborting`, im Double über `tx.aborting` in
`MemoryCounterStore.lock`. `work` fängt und kehrt normal zurück; `requireOpen` vor dem Commit wirft
`IllegalStateException` (weder `TransactionFailed` noch `BlfException`), Rückrollen. `READ` in neuer Transaktion: 0.
Fall und Orakel stimmen mit `PERS-CT-28` überein.

**`PERS-CT-28` Ausführung 6** (`recalculationAfterConflict`): j1 trägt eine Änderung als Ursache, j2 eine eigene
Kennung und `Activation(packageId)`, sonst gleich. In der Transaktion wird j3 angelegt, dann
`j2.copy(jobId = j1.jobId)`. Die Ursache `Activation` ist belegt (j2). Im Double liest `insert` unter der Kennung j1
den Auftrag j1, dessen Ursache nicht `Activation` ist, also `CONFLICT`. Am Adapter trifft das Anlegen `ON CONFLICT`
der Ursache; `checkReplayedJobId` vergleicht j1 mit der Kopie (`cause` verschieden) und meldet `CONFLICT` über
`tx.aborting`. Danach Abbruch wie oben, `find` von j3 ist `null`. Stimmt.

**Test der Bindung `RecordLocks.page`**: `work` schreibt w, dann `find` mit Sperre; drei Versuche lesen je `a`,
sperren `a`, lesen `b`; die Folgen weichen ab, nach dem dritten `CONFLICT`, das `find` über `tx.aborting` meldet.
`work` fängt es; `execute` endet mit `IllegalStateException`, die Verbindung sieht allein `rollback`. Der zweite Fall
(Folge `a`, dann `b`/`b`) rollt einmal auf den Sicherungspunkt zurück und schreibt fest. Stimmt mit dem Absatz nach
der Tabelle in `SPEC-441` Nr. 9 und mit „intern aufgefangen“ in Nr. 2 a) überein.

## Abgleich je DoD-Punkt

Die Kästchen setzt die Verifikation nicht.

| DoD-Punkt | Beleg | Ergebnis |
|---|---|---|
| Spezifikation vor dem Code: `PERS-CT-28` in `SPEC-441` Nr. 9, Reaktion in Nr. 2 a), Verweise, sieben Ausführungen, Fortsetzung nach `POLICY_UNAVAILABLE` | Spec-Diff wie beschrieben; `182c41888` vor `0e6eeb207`, `e3f2865eb` und `cfe337fc4` vor `799dc975c`; Satztabelle §3 je Stelle mit Fall; Code an jeder Stelle der Satztabelle | belegt; Nebenbefund V-1 (Abbruchrichtung von `SPEC-388` Nr. 7 e)) |
| Vertragsfall grün gegen PostgreSQL und Double; Mutation des Doubles rot | Double: `PERS-CT-28 (Teil)` in vier Aufbauten ohne `failure` im Bericht von `blf-testing`; `ABORT_NOT_KEPT` je Aufbau rot (`ContractViolationTest` grün); V10 rot. PostgreSQL: Integrationsbericht und gültiger Stempel | belegt; Wortlaut V-2 |
| `make gates` grün | `gates-passed.head` = `47e9d6940`; danach allein ein Integrationsstempel, `make stempel-check` grün auf `8bc516b71` | belegt |
| Review mit Report | Spec-Review mit Nachschau, Code-Review mit Nachschau; N-1 geschlossen (V4 rot) | belegt |
| Closure-Notiz, Register, Ausgang je Risiko, Paarungen | §7 „Offen bis zur Closure“ | offen, Sache der Closure (siehe §6 unten) |

Keine DoD-Zeile sagt zu, was „Ausdrücklich NICHT“ ausschließt (eigene Fakes der Kern-Module, `insertIfAbsent`);
`insertIfAbsent` des Adapters bleibt bei `ON CONFLICT … DO NOTHING` ohne `SQLException`.

## Spec-Festlegungen gegen Lastenheft und ADRs

- `SPEC-441` Nr. 2 a) mit (1) präzisiert die Transaktionsführung unter
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität), erweitert keine Zusage; die
  Lesart (1) folgt aus d) und e) derselben Nummer.
- `SPEC-388` Nr. 7 e): Fortsetzung nach `POLICY_UNAVAILABLE` hält
  [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) b) (jede Entscheidung mit eigener
  Fehlerkennung) und [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) (verweigert, ohne
  Zustandsänderung: das Lesen ist bis zum Sicherungspunkt zurückgerollt).
- Kein Spec-Stratum nennt ADR, Slice oder Commit; die Historienzeile nennt allein `SPEC`-Stellen.
- [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md):
  Double unter `testFixtures`, keine neue Kante aus einem Kern-Modul; Nr. 2 b) bleibt unberührt.
- [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4: Integrationsstempel gültig; E2E-Auslöser
  nach `SPEC-542` Anm. 10 Nr. 7: keiner — der Diff ändert nichts unter `referenzanwendung/`, im Rahmen nach `SPEC-513`
  Anm. 6 oder an Skripten unter `tools/repo/` (`git diff --name-only` allein `blf/`, `stempel/`, `docs/`, `spec/`).

## §6 — Ausgang je Restrisiko (Vorschlag für die Closure)

| Risiko | Befund der Verifikation | Ausgang |
|---|---|---|
| Bestehende Fälle gegen das Double werden rot | Messbefehl aus §3 auf `8bc516b71`: kein Testquelltext; die drei Fänger im Hauptcode werfen als `BlfException` weiter; `make gates` grün | entfallen |
| `unwrap` außerhalb von `java.sql` abgewiesen | `git grep` über `*.kt` und `*.java`: `unwrap` allein im Test des Adapters; im KDoc von `observe` genannt | entfallen für den Bestand; Grenze für künftigen Code bleibt im KDoc |
| Budget der Policy unbeobachtet (F-6) | Unter dem Budget liest allein `PostgresPolicyDataSource`, ohne `catch (… SQLException)` | weiter offen; braucht an der Closure einen Träger (Beobachtung oder Slice in `open/`) |
| `57014`-Fall auf langsamem Rechner (F-7) | Lauf 0,71 s bei 500 ms Frist, passend zu `57014`; der Fall unterscheidet es nicht vom Ablauf vor dem ersten Lesen | weiter offen |
| Kosten der Beobachtung (F-8) | nicht gemessen | weiter offen |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Die Abbruchrichtung von `SPEC-388` Nr. 7 e) hat außer Klasse `08` und `40001` keinen roten Fall. Mit dem Slice entscheidet `isPolicyReadFailure`, ob die Transaktion abbricht oder fortsetzbar bleibt (`SPEC-441` Nr. 2 a)). Ohne `"40"` oder `"2D"` in der Liste (V2c, V2d), ohne `reading &&` (V2f) und ohne Ausschluss von `CONFLICT` (V2g) bleibt der Test-Task des Adapters grün; die Integrationseinheit fährt allein `57014` und `42P01`. Folge etwa von V2g: ein `55P03` beim Lesen würde `POLICY_UNAVAILABLE` und fortgesetzt statt `CONFLICT` mit Abbruch und Wiederholung. | `SPEC-388` Nr. 7 e) („außer denen der Klassen `08`, `25`, `2D`, `3B`, `40` und `57`“, „kein `CONFLICT`“, „beim Lesen“); `SPEC-441` Nr. 2 a) | `blf/adapters/driven/blf-persistence-postgresql/src/main/kotlin/io/github/pt9912/openiam/blf/persistence/postgresql/PostgresPolicyBudget.kt` · „return reading && state.take(2) !in TRANSACTION_STATES“ | ja — V2c, V2d, V2f, V2g, `make test` | Tragende Stelle ohne Fall |
| V-2 | LOW | Der zweite Liefer-Punkt sagt „läuft in `make contract-test` grün gegen PostgreSQL“. `make contract-test` führt allein die Berichte aus `make test` zusammen; der Fall gegen PostgreSQL läuft in der Integrationseinheit (`SPEC-441` Nr. 9, Absatz zu den Probetabellen). In der Sache belegt (Bericht und Stempel), der Wortlaut nennt den falschen Träger. | `SPEC-441` Nr. 9; `harness/sensors/contract-test.md` | slice-557 §2 · „Der Vertragsfall läuft in `make contract-test` grün gegen PostgreSQL“ | ja — Bericht der Einheit | DoD nennt falschen Träger |
| V-3 | LOW | KDoc sagt weniger als der Code: `MemoryTransaction.abort` nennt als Auslöser `RecordViolation`, `StoreViolation` und Fehler der Datenhaltung; gerufen wird es auch für das selbst gemeldete `CONFLICT` von Zähler, Auftragskennung, Folge und Sperre. Der Klassen-KDoc von `JdbcTransaction` nimmt allein „das Schließen“ aus; durch laufen `close`, `isClosed`, `free` und die Methoden von `Object` (so richtig im KDoc von `observe`). | `AGENTS.md` §3.7 | `blf/testing/blf-testing/src/testFixtures/kotlin/io/github/pt9912/openiam/blf/testing/memory/MemoryDatabase.kt` · „eine `RecordViolation`, eine `StoreViolation` von `ObjectStore`“; `PostgresUnitOfWork.kt` · „außer dem Schließen“ | nein | Kommentar sagt anderes als der Code |
| V-4 | LOW | Die Zeile `make integration-test-blf-persistence-postgresql` in `harness/README.md` §Sensors zählt die Gegenstände der Einheit auf; der Abbruch (`PERS-CT-28`) und die Fortsetzung nach `POLICY_UNAVAILABLE` (`PolicyFristIntegrationTest`) fehlen, obwohl der Slice der Einheit beide Fälle gibt. | `AGENTS.md` §4 („Ändert ein Lauf, was ein Target fährt …“) | `harness/README.md` · „Schemaableitung/DML, BOOLEAN `false`, SQL-NULL, Zeilensperre“ | nein | Sensor-Zeile nicht nachgezogen |

**Klasse von V-1.** „Tragende Stelle ohne Fall“ tritt in diesem Slice zum fünften Mal auf (F-2 und N-2 des
Spec-Reviews, F-1 und N-1 des Code-Reviews). Verlangt ist die vollständige Abdeckung der Klasse an dieser Stelle,
keine Einzelkorrektur: je Klasse der Liste (`25`, `2D`, `3B`, `40` außer `CONFLICT`, `57` außer `57014`) ein Zustand,
der abbricht; ein `CONFLICT` außerhalb der Liste (`55P03` oder `23505`), das abbricht; ein Fehler außerhalb der
Liste vor dem Lesen (`reading` falsch), der abbricht; dazu ein Zustand außerhalb der Liste beim Lesen, der
`POLICY_UNAVAILABLE` liefert und festschreibt. Die gestellte Verbindung in `PostgresAbortedTransactionTest` trägt das
ohne Datenbank.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `PERS-CT-28` Ausführungen 1 bis 7 gegen `SPEC-441` Nr. 9 (Aufbau, Orakel) | geprüft, ohne Befund; Ausführung 4 prüft allein, dass das Schreiben scheitert, nicht die Art des Fehlers — das Orakel des Abbruchs trägt den Fall |
| Würfe von `RecordViolation`, `StoreViolation` und `TransactionFailed` im Double (`testFixtures`) | geprüft; jeder läuft über `abort`/`aborting` außer den Commit-Fehlern und dem Tresor (`SPEC-237` Nr. 4) |
| Würfe im Adapter | geprüft; Verletzungen entstehen aus `SQLException` am beobachteten Objekt, `CONFLICT` ohne Datenhaltung über `aborting`, `RecordLocks.page` allein über `find` |
| Fänger von `SQLException` im Hauptcode, die innerhalb von `work` weiterarbeiten | geprüft, keiner; Tresor fängt `unique_violation` in `blf_vault.insert_entry` und `reseal_entry` |
| `TransactionFailed`, das Module selbst werfen | akzeptiertes Negativ in §3, Bestand ohne Fänger innerhalb von `work` |
| Tags gegen Rumpf in `PostgresAbortedTransactionTest`, `PostgresRecordQueryTest`, `MemoryLockAbortTest`, `PolicyFristIntegrationTest` | geprüft, ohne Befund |
| KDoc gegen Code in `AbortedTransactions`, `RecordStoreAbort`, `SchreibFehler`, `ContractWriteFaults`, `observe` | geprüft, ohne Befund außer V-3 |
| DoD gegen „Ausdrücklich NICHT“ und die Grenze von slice-555 | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 3 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Tragende Stelle ohne Fall (`BEO-ALL/tragende-stelle-ohne-fall`) · DoD nennt
falschen Träger · Kommentar sagt anderes als der Code · Sensor-Zeile nicht nachgezogen

## Verdikt

**BESTÄTIGT.** Jeder Liefer-Punkt der DoD ist gegen Code, Spec und Laufbelege erfüllt; Code und Spec stimmen an jeder
Stelle der Satztabelle überein, die Integrationsstempel sind gültig, und die Mutation des Doubles ist rot. V-1 ist
keine Abweichung des Verhaltens, sondern eine fehlende Prüfung einer Festlegung dieses Slice; sie ist im selben Slice
vor der Closure zu schließen, mit der Abdeckung der ganzen Klasse wie oben. V-2 bis V-4 lassen sich im selben Zug
beheben.

**E2E an der Closure:** nein — der Diff ändert keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7.

**Übergabe:** V-1, V-3 und V-4 an den Implementer; V-2 und die Ausgänge in §6 an den Planner für §2 und §7.

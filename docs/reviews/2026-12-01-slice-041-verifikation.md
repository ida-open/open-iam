# Verifikation slice-041: Rolle in Keycloak anlegen und entziehen — 2026-12-01

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§3 samt
„benannt statt gebaut“) und die Spezifikation, nicht gegen den Diff; das haben Review und Nachschau getan.

**Gegenstand:** die Commits mit `slice-041`: Bau `a595d85` bis `4abaab5`, Korrekturen `54cf7a1` bis `c5841ef` und
`0e16585` (N-1); Code-Stand `0e16585`, geprüft auf `origin/main` `b3e007c` im Arbeitsbaum `verif-041`. Eine
Implementer-Datei liegt nicht vor; die Behauptung ist die DoD selbst, die Commit-Folge und die Stempel unter `stempel/`.

**Modell:** claude-opus-5-5 · **Datum:** 2026-12-01 · Rechner open-iam-w3. Implementer lief auf w1, Review und
Nachschau auf w2.

**Vorbehalt:** An Plan, Code und Review von `slice-041` hat dieser Rechner keinen Anteil. Er hat für
[ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) eine Angriffsrunde auf die Stempel gefahren; weil
`make gates` die Testergebnisse aus diesen Stempeln übernimmt, sind die Einheiten dieses Slice hier zusätzlich erzwungen
gelaufen (Tabelle Sensoren).

**Eingang:**

- Slice-Plan `docs/plan/planning/in-progress/slice-041-rolle-in-keycloak.md` (§1, §2, §3 mit Nr. 1 bis 19, §6)
- Reviews [2026-12-01-slice-041.md](2026-12-01-slice-041.md) und
  [2026-12-01-slice-041-nachschau.md](2026-12-01-slice-041-nachschau.md)
- [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
  [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel),
  [LH-QA-24](../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) (Scope),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)
- `SPEC-093`, `SPEC-137` Nr. 8, `SPEC-141` Nr. 3 b) und Nr. 5, `SPEC-220` (Nr. 2, 6 a), 8), `SPEC-225` Nr. 3,
  `SPEC-446` Nr. 3, `SPEC-450`, `SPEC-451` (Nr. 3, 5, 6, 7), `SPEC-453`
- Accepted: [ADR-0063](../plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md),
  [ADR-0001](../plan/adr/0001-hexagonale-kotlin-module.md), [ADR-0008](../plan/adr/0008-generischer-framework-kern.md);
  erprobt (Proposed): [ADR-0016](../plan/adr/0016-identity-provider-und-provisioning-connector-integration.md),
  [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md),
  [ADR-0039](../plan/adr/0039-keycloak-als-identity-provider-der-referenzanwendung.md)
- `AGENTS.md` §3 (3.1 bis 3.8)

## Urteil

**Die drei Liefer-Punkte, `make gates` und das Review sind bestätigt.** Jede tragende Stelle der Liefer-Punkte wird
unter einer Mutation rot, aus dem behaupteten Grund: Zurücklesen vor `VERIFIED` (M1), Entzug (M7, K1), Wiederholung
(M4, K2), Ausfall (M8, K3), Auftrag in der Transaktion der Meldung (K4). Ebenso die Positivliste vor dem Aufruf (M2),
`TRANSPORT_NOT_SECURED` für ein anderes Schema (M6) und für jede `SSLException` (M5, Probe P4), das Compare-and-Set des
Auftrags (M3) und die Mandantenfilter und die Versionsprüfung der neuen Abfragen (D1 bis D3). Kein Geheimnis im Baum
und in den Logs.

**Kein Befund bricht die DoD oder eine Zusage in einer Weise, die vor der Closure einen Ausgang verlangt (kein MEDIUM,
kein HIGH).** Drei LOW-Befunde betreffen Zusagen der Spezifikation und des Lastenhefts neben den Liefer-Punkten, die
der Weg weder hält noch eindeutig in §3 nennt (V-1 bis V-3); sie sind Daten für das Risiko „Auslassung ohne Benennung“
in §6. Zu Frage 3 des Auftrags: Compare-and-Set des Auftrags liegt in `make test` und damit im Gate; Mandantenfilter,
Versionsprüfung von `delete` und der Ausfall auf Ebene des Connectors liegen allein in `make durchstich` bzw.
`make durchstich-keycloak`, keines davon ist Gate (V-4).

## DoD je Punkt

| DoD-Punkt | Urteil | Beleg |
|---|---|---|
| Meldung über `DesiredStateParticipant`, Auftrag in derselben Transaktion, Recht über `ProvisioningTarget` in Keycloak angelegt, verifiziert erst nach dem Zurücklesen | bestätigt | `DesiredStateRecorder.changed` schreibt Paar und Auftrag mit dem `tx` des Aufrufers; `OrderProcessor.Attempt` ruft nach `ACCEPTED` erneut `readState` und setzt `VERIFIED` allein bei Treffer über die externe Kennung ohne Differenz. `KeycloakDurchstichTest` „Zuweisung legt Konto und Realm-Rolle an …“ und „scheitert die Transaktion …“ grün; Kontrolle liest Keycloak über eigene Aufrufe der Admin-API. Rot-Belege M1 (Unit), K4 (Keycloak). M1 bleibt gegen Keycloak grün (K5), weil Keycloak wirkt; den Fall „nimmt an und wirkt nicht“ hält allein das Double in `make test` |
| Das gemeldete Ende entfernt das Recht, durch Zurücklesen belegt | bestätigt | `KeycloakTarget.differences` liefert `REVOKE` für Rollen der Positivliste außerhalb der Vorgabe, `change` entzieht vor allem anderen; Fall „das gemeldete Ende entfernt die Realm-Rolle …“ prüft Auftrag `VERIFIED` mit leeren `assignments` und Keycloak unabhängig. Rot-Belege M7, K1 |
| Wiederholung wirkungsgleich; nach Ausfall holt der Auftrag die Wirkung nach; Nachweis über ein `make`-Target | bestätigt | `make durchstich-keycloak` 5/5: gleiche Meldung ohne zweiten Auftrag, `apply` zweimal `ACCEPTED` ohne Wirkung, Anlage `ALREADY_PRESENT`; Ausfall per `docker compose pause`, Auftrag `RETRYABLE` mit `readRetries` 1 und `attempts` 0, nach dem Backoff `VERIFIED`. Rot-Belege M4, K2, M8, K3. Das Target ist kein Gate; §3 sagt das zu (V-4, V-8) |
| `make gates` grün | bestätigt | Exit 0 auf `b3e007c`. Der Lauf übernimmt 20 von 22 Test-Einheiten aus den Stempeln; der erzwungene Lauf der Einheiten dieses Slice (`STICHPROBE`, 7 Einheiten) ist `PASS`, und seine Hashes sind die der Stempel aus `b3e007c` |
| Review durchgeführt, Report liegt vor, kein Self-Review | bestätigt | Report (Stand `4abaab5`) und Nachschau (Stand `c5841ef`) auf w2, Implementer w1. N-1 der Nachschau ist mit `0e16585` geschlossen, ohne eigene Nachschau; M5 und P4 belegen die Korrektur |
| Doku-Update, falls ein öffentlicher Vertrag berührt ist | bestätigt (Rest V-7) | `harness/README.md` Zeile `make durchstich-keycloak` mit Bindung, `docs/developer/bauen-und-testen.md`, `SPEC-450` a) mit Historie |
| Closure-Notiz mit Lerneintrag | offen bis Closure | §7 „Offen.“ |
| Beobachtungs-Register fortgeschrieben oder „keine Beobachtung“ | offen bis Closure | drei `BEO-ALL/*` in §8 gesichtet |
| Jedes Risiko aus §6 mit Ausgang | offen bis Closure | sieben Risiken, alle „bei Closure“; V-1 bis V-3 sind Daten zu `BEO-ALL/auslassung-ohne-benennung` |
| Drei Paarungen | offen bis Closure der Welle | — |

## Rot-Belege (bewusstes Brechen)

Jede Mutation vorübergehend, danach mit `git checkout --` zurückgesetzt, samt `stempel/`; `git status` war danach
leer. „Unit“ heißt `make test STICHPROBE=test-blf-api-jdk21` (die mutierte Einheit läuft auf beiden JDKs),
„Keycloak“ heißt `make durchstich-keycloak`, „Durchstich“ heißt `make durchstich`. Zeilen nennen die Zusicherung, die
rot wurde.

| ID | Zusage | Mutation | Sensor | Ergebnis |
|---|---|---|---|---|
| M1 | `VERIFIED` erst nach dem Zurücklesen | `OrderProcessor`: nach `ACCEPTED` `finish { verified(…) }` statt `verify(…)` | Unit | Exit 2; 2 rot: „ein Ziel, das annimmt und nicht wirkt, verifiziert nicht“ (`ProvisioningTest.kt:205`) und der Fall der Positivliste (Z. 326) |
| K5 | dieselbe | wie M1 | Keycloak | **Exit 0, 5/5 grün** — Keycloak wirkt; der Nachweis liegt in M1 |
| M2 | Positivliste vor dem Aufruf (`SPEC-137` Nr. 8) | `val forbidden = emptyList<TargetGrant>()` | Unit | Exit 2; 2 rot: „… wird nie aufgerufen, nach den Entzügen PRIVILEGE_EXCEEDED“ (Z. 326), „ohne Konto legt … nichts an“ (Z. 348) |
| M3 | Compare-and-Set des Auftrags (`SPEC-451` Nr. 5) | `DesiredStateRecorder.write`: erwarteter Datensatz ohne `lease_version` und `version` | Unit | Exit 2; 1 rot: „ein Versuch, dessen Lease ein anderer Worker übernommen hat, schreibt nichts mehr“ (Z. 371) |
| M4 | Wiederholung ohne zweiten Auftrag | `DesiredStateRecorder.record`: Zeile `if (latest != null && latest.desired == obj) return` entfernt | Unit | Exit 2; 1 rot: „eine Meldung ohne Änderung des Sollzustands erzeugt keinen Auftrag …“ (Z. 143) |
| K2 | dieselbe | wie M4 | Keycloak | Exit 2; 1 rot: „Wiederholung ist wirkungsgleich“ |
| M5 | jede `SSLException` ist `TRANSPORT_NOT_SECURED` (N-1) | `catch (failure: SSLHandshakeException)` statt `SSLException` | Unit | Exit 2; 1 rot: „eine Gegenstelle ohne TLS hinter https …“ (`KeycloakTargetTest.kt:253`) |
| M6 | kein anderes Schema als `https` (`SPEC-141` Nr. 3 b)) | Schema-Prüfung in `Call` durch `Unit` ersetzt | Unit | Exit 2; 1 rot: „ohne https keine Verbindung und kein Geheimnis …“ (Z. 229) |
| M7 | Entzug | `differences`: Zeile mit `DifferenceKind.REVOKE` entfernt | Unit | Exit 2; 2 rot: „Lesen ohne Treffer, mit Treffer und Differenzen …“ (Z. 133), „Anlage meldet die Kennung …, Entzüge vor neuen Zuordnungen“ (Z. 187) |
| K1 | dieselbe | wie M7 | Keycloak | Exit 2; 1 rot: „das gemeldete Ende entfernt die Realm-Rolle, belegt durch Zurücklesen“ |
| M8 | Ausfall ohne Quarantäne nachholen | `OrderStateMachine.readFailed`: `RETRYABLE` geht nach `QUARANTINED` | Unit | Exit 2; 4 rot, darunter „nach einem Ausfall des Ziels holt der Auftrag die Wirkung nach“ (`ProvisioningTest.kt:155`) |
| K3 | Verbindungsabbruch beim Lesen ist wiederholbar | `KeycloakTarget.transmit`: lesende `IOException` als `PERMANENT` | Keycloak; Unit | Keycloak Exit 2, 1 rot: „nach einem Ausfall des Ziels holt der Auftrag die Wirkung nach“; **Unit Exit 0** — `KeycloakTargetTest` hat keinen Fall mit Verbindungsabbruch (V-4) |
| K4 | Auftrag in der Transaktion der Meldung | `PostgresRecordStore.insert`: `tx.jdbc(tenantId).commit()` nach dem Einfügen | Keycloak | Exit 2; 1 rot: „scheitert die Transaktion der Meldung, entsteht kein Auftrag“ |
| D1 | Mandantenfilter `find(…, RecordQuery)` | `WHERE ?::text IS NOT NULL` statt `tenant_id = ?` | Durchstich | Exit 2; 1 rot: „die Abfrage über den Index der Fälligkeit liefert allein Aufträge des eigenen Mandanten“ (`ProvisionierungsspeicherTest.kt:119`) |
| D2 | Mandantenfilter `byTarget` | ebenso | Durchstich | Exit 2; 2 rot: „byTarget liefert allein die Relationen des eigenen Mandanten“ (Z. 83) und der `delete`-Fall, der über `byTarget` nachliest (Z. 93) |
| D3 | `RelationStore.delete` allein bei passender Version | `AND ?::bigint IS NOT NULL` statt `AND version = ?` | Durchstich | Exit 2; 1 rot: „delete entfernt allein bei passender Version“ (Z. 92) |

Alle roten Mutationen werden aus dem behaupteten Grund rot. Grün blieben allein K5 und K3 in Unit, beide erwartet und
oben erklärt.

## Eigene Proben

Probe-Fälle vorübergehend in `ProvisioningTest` bzw. `KeycloakTargetTest` angelegt, mit `make test` gefahren (Ausgabe
über `println`), danach mit `git checkout --` gelöscht, samt `stempel/`.

| Probe | Aufbau | Ergebnis auf `b3e007c` |
|---|---|---|
| P1 | verwaltetes Konto mit Realm-Rolle `fremd` (nicht in der Positivliste), Zuweisung von `viewer` | `VERIFIED`, `verification.assignments` = `[fremd, viewer]` (V-1) |
| P2 | Zielvorgabe mit `username` `service-account-robot`, Suche ohne Treffer | `readState` ohne Treffer; `apply` sendet `POST /users`, ordnet `viewer` zu, `ACCEPTED` (V-2) |
| P3 | Suche antwortet 302 | `PERMANENT`, `OPERATION_REJECTED`; kein Aufruf an eine andere Gegenstelle (V-5) |
| P4 | `https` auf einen Port, der die TCP-Verbindung annimmt und sofort schließt | `PERMANENT`, `TRANSPORT_NOT_SECURED`, 0 Token-Abrufe — auch ein abgebrochener Handshake fällt unter `SSLException` |

Kein Geheimnis im Baum: `git grep` nach dem früheren Literal findet allein das Zitat im ersten Review-Report;
`"secret"` steht im Realm-Import allein als Platzhalter `${OPENIAM_KEYCLOAK_CLIENT_SECRET}`. Das Log von
`make durchstich-keycloak` und die Test-Ergebnisse (`system-out` leer) nennen kein `client_secret`.

## Befunde

| ID | Schwere | Befund | Quelle | Pfad | Fehlerbild |
|---|---|---|---|---|---|
| V-1 | LOW | `verification.assignments` führt alle gelesenen Realm-Rollen, auch solche außerhalb der Positivliste (P1: `fremd`). `SPEC-451` Nr. 3 legt die gelesenen Zuordnungen *innerhalb* der Positivliste fest. Der Weg liest `verification` noch nirgends; §3 nennt die Abweichung nicht. | `SPEC-451` Nr. 3 | `iam/application/open-iam-provisioning/src/main/kotlin/io/github/pt9912/openiam/iam/provisioning/OrderProcessor.kt` · `verified(it, match.externalId, match.assignments)` (Z. 133, 170) | Nachweis trägt Fremdbestand; Abweichung ohne Benennung |
| V-2 | LOW | Ein Abgleichswert mit `service-account-` legt einen Benutzer an (P2). [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) f) sagt zu, das Framework lege „nie … einen solchen Benutzer an“; `SPEC-220` Nr. 8 c) verlangt `MAPPING_VIOLATION` vor dem Aufruf. §3 Nr. 7 nennt „Konten von Programmen (`SPEC-220` Nr. 8)“ als nicht gebaut; dass damit ein Verbot nicht gehalten ist, sagt die Zeile nicht. In der Referenzanwendung ist der Abgleichswert `email`. | [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) f); `SPEC-220` Nr. 8 c); Plan §3 Nr. 7 | `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/main/kotlin/io/github/pt9912/openiam/iam/connector/keycloak/KeycloakTarget.kt` · `create` (Z. 151–162) | Ausgelassene Funktion enthält ein Verbot; benannt als Funktion, nicht als ungehaltenes Verbot |
| V-3 | LOW | Ein gebundenes Ziel gilt für jeden Mandanten: `ProvisioningTargetBinding` trägt keinen Mandanten, `DesiredStateRecorder` und `OrderProcessor` wenden jede Bindung in jedem Mandanten an, und `TargetAccess` mit derselben `SecretRef` geht an jeden. [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) i) sagt zu, ein Auftrag eines Mandanten erreiche nur dessen Ziele und ein Verweis auf Zugangsdaten gelte nur in seinem Mandanten. §3 Nr. 12 nennt allein „`bindingId` aus einer Zielkonfiguration (`SPEC-453`)“. | [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) i), [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung); `SPEC-453` Nr. 1 | `iam/application/open-iam-provisioning/src/main/kotlin/io/github/pt9912/openiam/iam/provisioning/DesiredStateRecorder.kt` · `for (binding in bindings)` (Z. 63); `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/Basiskomposition.kt` · `fun keycloak` | Mandantenbindung des Ziels ausgelassen, nur mittelbar benannt |
| V-4 | INFO | Antwort auf Frage 3 (F-4, F-5): Das Compare-and-Set des Auftrags liegt in `make test` und damit im Gate (M3). Mandantenfilter und Versionsprüfung von `delete` gegen PostgreSQL liegen allein in `make durchstich` (D1 bis D3), Verbindungsabbruch und Ausfall des Connectors allein in `make durchstich-keycloak` (K3, Unit grün). Beide Targets sind kein Gate; §3 sagt „kein Gate“ zu, die DoD verlangt keines. [LH-QA-24](../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) verlangt für den Release, dass ein fehlender oder roter Test das Gate blockiert. | `harness/README.md` §Sensors; [LH-QA-24](../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) | `repo.mk` · `durchstich`, `durchstich-keycloak` | Prüfling außerhalb der Gate-Kette (Stand) |
| V-5 | INFO | Eine Weiterleitung endet mit `OPERATION_REJECTED` (P3). `SPEC-141` Nr. 5 verlangt `SCOPE_VIOLATION` bzw. `TRANSPORT_NOT_SECURED` und das Folgen innerhalb des Zielservers. Zugangsdaten gehen nicht hinaus, der Connector folgt nie; nicht benannt. | `SPEC-141` Nr. 5 | `KeycloakTarget.kt` · `followRedirects(HttpClient.Redirect.NEVER)` (Z. 60), `else -> permanent("OPERATION_REJECTED")` (Z. 244) | Grund-Code am Rand, ohne Sicherheitswirkung |
| V-6 | INFO | Plan §3 nennt für `blf-persistence-postgresql` „JDBC-Umsetzung der drei Ports“; umgesetzt sind `RecordStore.find` über einen Index und `RelationStore`, für `SecretProvider` gibt es keine (wie §3 Nr. 18 sagt). | Plan §3 Tabelle | `blf/adapters/driven/blf-persistence-postgresql/src/main/kotlin/io/github/pt9912/openiam/blf/persistence/postgresql/PostgresStores.kt` | Plan-Zeile weiter als der Code |
| V-7 | INFO | `harness/README.md` §Sensors, Zeile `make durchstich`: „Identität anlegen und ändern“; die Fälle `ProvisionierungsspeicherTest` (Mandantenfilter, Versionsprüfung) laufen dort und stehen nicht in der Zeile. Dieselbe Klasse wie V-6 der Verifikation von `slice-040`. | DoD §2 „Doku-Update“; `AGENTS.md` §3.1 | `harness/README.md` Z. 82 | Index des Targets nicht nachgezogen |
| V-8 | INFO | Zu F-7 des Reviews (an den Verifier): Die Testinstanz trägt `manage-users`, und kein Fall gegen Keycloak prüft die Positivliste; die Rechtegrenze hält allein das System vor dem Aufruf (M2, Unit). Die DoD verlangt den Nachweis der Rechtegrenze im Ziel nicht; [LH-QA-24](../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) steht im Kopf als Scope, §3 Nr. 6 und Nr. 16 nennen Pflichtkonfiguration und `KC-E2E-*` als nicht gebaut. Ausgang: kein Befund gegen die DoD; der Release-Nachweis bleibt beim Slice, der die Rechte im Ziel führt. | `SPEC-095` b), `SPEC-212`; [LH-QA-24](../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) Messmethode | `referenzanwendung/keycloak/realm-openiam-ziel.json` · `"manage-users"` | Benannte Grenze, kein DoD-Bruch |
| V-9 | INFO | `make doc-commits` läuft im `git worktree` nicht (`.git/config: not a directory`). Kennungen von Hand geprüft: jeder der zehn Commits nennt `slice-041` und eine `LH-*`-Kennung. | — | `d-check.mk` Z. 57 | Werkzeuggrenze dieses Arbeitsorts |

Offen aus der Nachschau, nicht Gegenstand: N-2 (abschaltbare Kettenprüfung über einen eigenen `SSLContext`) und N-3
(Aktivieren im Zweig mit verbotener Zuordnung) liegen beim Planner. N-1 ist geschlossen (M5, P4).

## Plan gegen Code

| Plan §3 | Code | Stand |
|---|---|---|
| `blf-api`: `RecordStore.find` über einen Index, `RelationStore` mit `insert`, `delete`, `byTarget`, `SecretProvider` | `Persistence.kt`, `Secrets.kt` (`SecretValue` allein `ClientCredentials`) | konform; zwei `find` statt einem mit `index?` (Nr. 10), `SecretValue` (Nr. 18) benannt |
| `blf-model`: JSON lesen | `JsonReader.kt` mit Tiefe, doppeltem Schlüssel, Rest nach dem Wert | konform |
| `blf-persistence-postgresql`: JDBC-Umsetzung | `PostgresStores.kt` (`find` mit Index, `PostgresRelationStore`) | konform (V-6) |
| `open-iam-api`: `ProvisioningTarget` mit `readState` und `apply`, Typen, `TargetMapping`, `DesiredStateParticipant`, Driving Port des Workers | `Provisioning.kt`, darin `ProvisioningWorkPort` | konform; `ProvisioningWorkPort` steht nicht in der Spezifikation (Nr. 4, §6 Spec-Lücke) |
| `open-iam-provisioning`: Sollzustand, Paar, Auftrag, Zustandsmaschine, Worker in `adapter.driving` | `DesiredStateRecorder.kt`, `ProvisioningOrder.kt`, `OrderStateMachine.kt`, `OrderProcessor.kt`, `adapter/driving/ProvisioningWorker.kt` | konform; Gruppe 50, Lease 300 s, Mindestrest 35 s wie Nr. 15 und §6 |
| `open-iam-connector-keycloak`: Admin-REST-API mit dem HTTP-Client der JDK | `KeycloakTarget.kt`; Suche `exact=true`, Standard-Rolle ausgeblendet, `master` abgewiesen, Entzüge vor Zuordnungen | konform; TLS-Profil nach Nr. 19 |
| `spec/specification.md`: `SPEC-450` a) | Typen in `open-iam-api`, Historie ohne ADR, Slice oder Welle | konform |
| Referenzanwendung: Komposition, Schema, `compose-keycloak.yaml` mit TLS und Realm-Import, Test | `Basiskomposition.kt`, `durchstich.sql` (vier Tabellen, Indizes nach `SPEC-451` Nr. 7), `compose-keycloak.yaml`, `realm-openiam-ziel.json`, `KeycloakDurchstichTest.kt`, `ProvisionierungsspeicherTest.kt` | konform; Bindung ohne Mandant (V-3) |
| `tools/repo/`, `repo.mk`, `harness/README.md`, `docs/developer/bauen-und-testen.md`: `make durchstich-keycloak`, kein Gate | `durchstich-keycloak.sh`, `gradle.sh keycloak`, `environment-inventory.txt`, Target und Zeilen | konform (V-7) |
| Benannt statt gebaut, Nr. 1 bis 19 | keines der genannten Teile gebaut: kein `checkMapping`, `listAccounts`, Selbsttest, Audit, `ProvisioningOrderPort`, Client-Rollen, Gruppen, Löschen; `SecretProvider` ohne Betriebsumsetzung, Komposition ohne `SecretProvider` | konform; nicht oder nur mittelbar genannt: V-1, V-2, V-3, V-5 |

Gebaut und nicht im Plan: nichts. Weggelassen und nicht in §3: die Stellen aus V-1, V-3 und V-5; V-2 ist als Funktion
benannt.

## Entscheidungs-Konformität

| Entscheidung bzw. Regel | Ergebnis |
|---|---|
| Accepted [ADR-0063](../plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) Nr. 4 | gehalten: Keycloak per Digest gepinnt (`compose-pin-check: 8 Image-Zeile(n)`), Endpunkte, Zertifikat und Client-Geheimnis je Lauf aus der Umgebung, Compose startet ohne sie nicht |
| Accepted [ADR-0001](../plan/adr/0001-hexagonale-kotlin-module.md), [ADR-0008](../plan/adr/0008-generischer-framework-kern.md) | nicht verletzt: Ports in `open-iam-api` bzw. `blf-api`, Worker in `adapter.driving`, kein IAM-Import unter `blf/`; `architecture-check` Exit 0, `aCheckFindings=0` |
| Proposed [ADR-0016](../plan/adr/0016-identity-provider-und-provisioning-connector-integration.md), [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md), [ADR-0039](../plan/adr/0039-keycloak-als-identity-provider-der-referenzanwendung.md) | erprobt am Weg: Connector als Driven Adapter, Ergebnis als Wert, `ACCEPTED` kein Erfolgsnachweis, Keycloak 26.8.2 als Ziel. Abweichungen sind die in §3 benannten |
| `AGENTS.md` §3.1 gepinnte Werkzeuge | gehalten: neue Werkzeuge (`rm`, `chmod`, `id`) im Inventar, `keytool` aus dem gepinnten Image; `environment-check` 22/22 grün |
| §3.2 Suppression | gehalten: kein `@Suppress`/`@SuppressWarnings` in den zehn Commits |
| §3.3 `git mv` | nicht berührt: kein Move in den Commits |
| §3.4 Sicht, Decken-Regel | gehalten: `spec/` allein in `e7ce771` (`SPEC-450` a)), Historie ohne ADR-, Slice- oder Wellen-Kennung |
| §3.5 Accepted-ADRs | gehalten: kein Commit des Slice berührt `docs/plan/adr/` |
| §3.6 Gates | gehalten: keine Schwelle, keine Gate-Konfiguration geändert |
| §3.7 Kommentare | gehalten in den gelesenen Dateien: Zusage, Grenze und Kopplung im Indikativ; der KDoc des Connectors nennt die Kopplung an die Positivliste des Aufrufers |
| §3.8 Stempel | gehalten: die Stempel der Einheiten dieses Slice in `b3e007c` tragen die Hashes, die der erzwungene Lauf mit `PASS` beobachtet hat |

## Sensoren

Alle Läufe im Arbeitsbaum `verif-041` auf `b3e007c`, Docker lokal, Images vorhanden.

| Befehl | Exit | Maßgebliche Ausgabe |
|---|---|---|
| `make gates` (sauber) | 0 | `environment-check: grün` 5/5 und 22/22; `baseline-verify: v7.0.0 OK — 55 Dateien`; `d-check: 351 Datei(en) geprüft, 0 Befund(e)`; `stempel: 20 von 22 stempelbaren Einheiten uebernommen`, Stichprobe `open-iam-connector-keycloak-jdk25` und `open-iam-domain-jdk25` `PASS`; `compose-pin-check: 8 Image-Zeile(n) geprueft`; `architecture-check: … aCheckFindings=0`, Exit 0 |
| `make test STICHPROBE=` 7 Einheiten (`open-iam-provisioning` beide JDKs, `open-iam-connector-keycloak` beide, `blf-persistence-postgresql`, `blf-model`, `blf-catalog` je JDK 21) | 0 | alle 7 `stichprobe PASS`, Hashes gleich den Stempeln; `ProvisioningTest` 15/15, `OrderStateMachineTest` 10/10, `KeycloakTargetTest` 12/12, `JsonReaderTest` 4/4, `PostgresUnitOfWorkTest` 1/1 |
| `make durchstich` (sauber) | 0 | `DurchstichTest` 7/7, `NeuberechnungTest` 9/9, `ProvisionierungsspeicherTest` 3/3 |
| `make durchstich-keycloak` (sauber) | 0 | Image `quay.io/keycloak/keycloak:26.8.2@sha256:7e66a96e…`, Container `Healthy`; `KeycloakDurchstichTest` 5/5; kein `client_secret` im Log |
| Mutationen M1 bis M8, K1 bis K5, D1 bis D3 | siehe Tabelle | Tabelle Rot-Belege |
| `make test` mit Proben P1 bis P4 | 0 | Tabelle Eigene Proben |
| `make doc-commits RANGE=ee35bb8..0e16585` | 2 | V-9 |
| `make docs-check` mit diesem Bericht | 0 | `d-check: 352 Datei(en) geprüft, 0 Befund(e)` |
| `make gates` mit diesem Bericht, Mutationen und Proben zurückgesetzt | 0 | `d-check: 352 Datei(en) geprüft, 0 Befund(e)`; `stempel: 20 von 22 … uebernommen`, Stichprobe `PASS`; `stempel-check: Selbstprobe und Stempel gueltig`; `compose-pin-check: 8 Image-Zeile(n)`; `aCheckFindings=0` |

## Nicht geprüft

- Die Positivliste gegen Keycloak selbst; geprüft ist sie allein gegen das Double (M2) — der Testinstanz fehlt die
  Pflichtkonfiguration (V-8).
- Zwei Worker gleichzeitig gegen dieselbe Datenbank; geprüft ist der Verlust der Lease mit einem Worker (M3).
- `make durchstich-keycloak` auf JDK 25; das Target läuft allein auf der Standard-JDK.
- Die Kopplung von `WRITE_BUDGET` an einen größeren `requestTimeout` (Risiko in §6), nicht geprobt.
- Lesbarkeit des Keystores im temporären Verzeichnis für andere Benutzer des Rechners (Verzeichnis `755`).

## Übergabe

An den Planner: Kein Befund verlangt vor der Closure einen Ausgang nach der DoD. V-1 bis V-3 gehören zum Risiko
`BEO-ALL/auslassung-ohne-benennung` in §6 und brauchen dort bei der Closure einen Ausgang: in §3 nennen oder bauen.
V-4 bis V-9 sind Stand und Hinweis. Die Closure-Pflichten in §2 sind offen bis Closure.

**Nach dem Schreiben dieses Berichts:** `make docs-check` und `make gates` je Exit 0 auf `b3e007c` plus diesem
Bericht; Mutationen und Proben zurückgesetzt, `git status` zeigt allein diesen Bericht.

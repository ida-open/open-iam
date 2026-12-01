# Review-Report: slice-041, Nachschau — 2026-12-01

**Review-Art:** Code, Nachschau der Findings F-1 bis F-6 aus dem Report vom selben Tag
(`docs/reviews/2026-12-01-slice-041.md`) und der Lücken, die ihre Korrekturen öffnen. Keine neue Breitensuche; die DoD
ist nicht geprüft.

**Gegenstand:** slice-041, Korrekturen `54cf7a1` (F-1), `d6c9fde` (F-2, F-3), `cd34944` (F-4, F-5), `c5841ef` (F-6,
INFO); Diff `93a402d..c5841ef`, Stand `c5841ef`.

**Skill:** `.harness/skills/reviewer.md` Version 6 · **Modell:** claude-opus-5-5 · **Datum:** 2026-12-01

**Eingangs-Kontext:** erster Report zu slice-041; Plan slice-041 §3 Nr. 10, 14, 16, 18, 19 und §6;
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) e) und Negative (Transport);
[ADR-0063](../plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) Nr. 4; `SPEC-137` Nr. 8, `SPEC-141` Nr. 3,
`SPEC-300` Nr. 5, `SPEC-446` Nr. 3; `AGENTS.md` §3.

## Ausgang der Findings

| Finding | Ausgang | Beleg (eigene Probe bzw. Mutation) |
|---|---|---|
| F-1 Positivliste | geschlossen | Prüfung vor dem Aufruf in `OrderProcessor` (`forbidden`); Mutation `forbidden = emptyList()` → `make test` rot in beiden neuen Fällen (`… nie aufgerufen, nach den Entzügen PRIVILEGE_EXCEEDED`, `ohne Konto legt … nichts an`). Plan §3 Nr. 14 nennt den Vergleich nach Gleichheit von `TargetGrant`; der KDoc des Connectors nennt die Kopplung an den Aufrufer statt der früheren Zusage. |
| F-2 Transport | geschlossen | Mutation: Schema-Prüfung in `KeycloakTarget.Call` entfernt → `make test` rot (`ohne https keine Verbindung und kein Geheimnis`). Probe: HTTPS-Server auf `127.0.1.1` mit Zertifikat für `127.0.0.1` → `PERMANENT`/`TRANSPORT_NOT_SECURED`, 0 Token-Abrufe — Servername wird geprüft. Kein Schalter in Repo, Compose oder Skript, der `http` zulässt: Die Basis-URI ist fest `https`, `OPENIAM_KEYCLOAK_URL=http://…` liefe in denselben Zweig wie der Unit-Fall mit `http` (`TRANSPORT_NOT_SECURED`, nicht eigens gefahren), der HTTP-Port des Containers ist nicht veröffentlicht. Zur Einstellbarkeit über `SSLContext` siehe N-2. |
| F-3 Zugangsdaten im Repo | geschlossen | `git grep` über Realm-Import, Tests, Skripte, Compose und Build: kein Literal mehr; Realm-Import mit `${OPENIAM_KEYCLOAK_CLIENT_SECRET}`, Compose mit `:?` für Geheimnis, Keystore-Kennwort und TLS-Verzeichnis, Geheimnis, Kennwort und Zertifikat je Lauf in `tools/repo/durchstich-keycloak.sh`, Test liest das Geheimnis aus der Umgebung. Im Lauf-Log von `make durchstich-keycloak` kein `client_secret`. Verbleibend: das alte Literal in der Git-Historie (Commit `e7ce771`) und im Zitat des ersten Reports; es gilt in keiner Instanz mehr, weil jede Testinstanz je Lauf entsteht. Die Testdoubles in `KeycloakTargetTest` (`"c"`, `"s"`, Kennwort je Lauf) sind keine Zugangsdaten. |
| F-4 Compare-and-Set | geschlossen | Mutation: leerer erwarteter Datensatz in `DesiredStateRecorder.write` → `make test` rot (`ein Versuch, dessen Lease ein anderer Worker übernommen hat, schreibt nichts mehr`). Mutation: Version in `PostgresRelationStore.delete` → `make durchstich` rot (`delete entfernt allein bei passender Version`). Der Nachweis gegen PostgreSQL liegt in `make durchstich`, das kein Gate ist (wie beim Test aus slice-040 für `update`). |
| F-5 Mandantenfilter | geschlossen | Mutation: `tenant_id = ?` durch `?::text IS NOT NULL` in `find(…, RecordQuery)` und `byTarget` → `make durchstich` rot in beiden neuen Fällen; derselbe Lauf 19 Tests, 3 Fehler (mit F-4). Nachweis ebenfalls allein in `make durchstich`. |
| F-6 Benennung | geschlossen | Plan §3 Nr. 10 nennt die Zwischenform von `RecordStore` (zwei `find`, `index` Pflicht), Nr. 18 `SecretValue` und `SecretProvider`; §6 trägt die Spec-Lücke (F-8) und die Kopplung der Grenzen (F-10). Gelesen, keine Mutation sinnvoll. |

**Zur Frage Gruppe und Komposition:** Der Code bildet keine Gruppe ab; verlangte Zuordnungen kommen allein aus
`entitlements` der Abbildung, und der Connector schreibt allein `REALM_ROLE` als unmittelbare Zuordnung. Die Prüfung
greift auf jede verlangte Zuordnung, gleich welcher Art (`TargetGrant` mit `kind`). Was eine Rolle der Positivliste in
Keycloak als Komposit vermittelt, sieht das System nicht; das legt
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) e) ausdrücklich dem Betreiber auf („dass die Objekte der
Positivliste im Zielsystem nichts Weiteres vermitteln“). Kein Befund.

## Neue Findings aus den Korrekturen

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | MEDIUM | Eine `https`-Gegenstelle, die kein TLS spricht, endet nicht in `TRANSPORT_NOT_SECURED`: Abgebildet wird allein `SSLHandshakeException`, die `SSLException` des nicht zustande gekommenen Handshakes fällt in den Zweig `IOException` und wird `RETRYABLE` (bei einem Schreiben `OUTCOME_UNKNOWN`). Probe: Endpunkt `https` auf einen Klartext-HTTP-Server → `ConnectorFailure(errorClass=RETRYABLE, reasonCode=null)`. Ein Geheimnis geht dabei nicht hinaus. | `SPEC-141` Nr. 3 b) („nicht herstellbar … `TRANSPORT_NOT_SECURED`“); [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) Negative (Transport) | `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/main/kotlin/io/github/pt9912/openiam/iam/connector/keycloak/KeycloakTarget.kt` · `} catch (failure: SSLHandshakeException) {` | ja — Unit-Test mit `https` auf einen Klartext-Port | Fehlerklasse am Rand der Transportabsicherung |
| N-2 | INFO | Der Connector nimmt einen beliebigen `SSLContext` an; ein Aufrufer mit eigenem `X509TrustManager`, der alles annimmt, schaltet die Prüfung der Kette ab. Probe: solcher Kontext gegen den Testserver → Verbindung, Token-Abruf, kein Fehler. Repo, Komposition und Tests tun das nicht (Default `SSLContext.getDefault()`, der Test vertraut allein dem je Lauf erzeugten Zertifikat). Plan §3 Nr. 19 nennt den Weg über den `SSLContext`, nicht, dass `SPEC-141` Nr. 3 b) die Prüfung „nicht abschaltbar“ nennt; ob das für die Naht einer Komposition gilt, sagt die Spezifikation nicht. Zuständig Planner bzw. Architect. | `SPEC-141` Nr. 3 b); Plan §3 Nr. 19 | `KeycloakTarget.kt` · `sslContext: SSLContext = SSLContext.getDefault(),` | ja — Probe mit Trust-all-Kontext | Schutzwirkung über eine Naht abschaltbar |
| N-3 | INFO | Im Zweig mit verbotener Zuordnung behält die Vorgabe `state`; steht zugleich ein Entzug an, aktiviert der Connector ein im Ziel deaktiviertes Konto mit, ohne Entzug endet der Auftrag ohne Aktivieren. `SPEC-137` Nr. 8 nennt allein die Entzüge vor `PRIVILEGE_EXCEEDED`; ob ein Aktivieren dazugehört, lässt sie offen. Gelesen, nicht geprobt. Zuständig Planner. | `SPEC-137` Nr. 8 | `iam/application/open-iam-provisioning/src/main/kotlin/io/github/pt9912/openiam/iam/provisioning/OrderProcessor.kt` · `current.desired.copy(assignments = current.desired.assignments.orEmpty().filter { it in match.assignments })` | nein | Rechtegrenze lässt Zustandsänderung offen |

### Failure-Szenario zu N-1

Ein Betreiber bindet `https://keycloak.intern:8080`, den HTTP-Port. Jeder Auftrag liest achtmal mit Backoff und endet
nach Minuten in der Quarantäne mit `RETRIES_EXHAUSTED`. Er sieht ein vorübergehendes Problem des Ziels statt der
dauerhaften Ursache `TRANSPORT_NOT_SECURED`, die das Lastenheft für eine nicht herstellbare Absicherung verlangt.

## Proben und Sensoren

Im Worktree der Nachschau; jede Mutation und jede Probedatei danach mit `git checkout` zurückgesetzt, Arbeitsbaum vor
dem Commit sauber.

| Befehl bzw. Probe | Exit | Maßgebliche Zeilen |
|---|---|---|
| `make gates` (Stand `c5841ef`) | 0 | `d-check: 349 Datei(en) geprüft, 0 Befund(e)`; `compose-pin-check: 8 Image-Zeile(n) geprueft` (prüft auch `compose-keycloak.yaml`); `architecture-check: … aCheckFindings=0 …, Exit 0` |
| `make durchstich-keycloak` (Stand `c5841ef`) | 0 | Container `keycloak-1 Healthy`; `KeycloakDurchstichTest` 5 Tests, 0 Fehler |
| Mutationen F-1 und F-4 (Provisionierung), `make test` | 2 | `25 tests completed, 3 failed` — die drei neuen Fälle in `ProvisioningTest` |
| Mutation F-2 und TLS-Proben, `make test` | 2 | `KeycloakTargetTest > ohne https keine Verbindung und kein Geheimnis, TRANSPORT_NOT_SECURED() FAILED`; `PROBE-WRONGIP … TRANSPORT_NOT_SECURED … tokens=0`; `PROBE-TRUSTALL failure=null tokens=1`; `PROBE-PLAINPORT read=ConnectorFailure(errorClass=RETRYABLE, reasonCode=null …)` |
| Mutationen F-4 und F-5 (Persistenz), `make durchstich` | 2 | `19 tests completed, 3 failed` — die drei Fälle in `ProvisionierungsspeicherTest` |
| `make docs-check` mit diesem Report | 0 | `d-check: 350 Datei(en) geprüft, 0 Befund(e)` |

Die Probe `localhost` gegen das Zertifikat mit `CN=localhost` und allein `SAN=ip:127.0.0.1` verband sich; die JDK nimmt
mangels DNS-Eintrag im SAN den CN. Sie belegt nichts gegen F-2, daher die Probe über `127.0.1.1`.

Nicht geprüft: F-1 gegen Keycloak selbst (der Fall läuft allein gegen das Testdouble); Lesbarkeit des Keystores im
temporären Verzeichnis für andere Benutzer des Rechners (Verzeichnis `755`;
[ADR-0063](../plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) nimmt einen Rechner an, der diesem Projekt allein
dient).

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `KeycloakTarget` (Korrektur F-2) | geprüft; N-1, N-2; Schema fest `https`, Protokolle TLS 1.3 und 1.2, Servername geprüft (Probe) |
| `OrderProcessor`, `OrderStateMachine` (Korrektur F-1) | geprüft; N-3; Prüfung vor jedem `apply`, nach `ACCEPTED` im Zweig mit Verbot nie `VERIFIED` |
| `referenzanwendung/compose-keycloak.yaml`, `compose.yaml`, Realm-Import | geprüft, ohne Befund: Digest-Pin, Port allein `127.0.0.1::8443`, Health allein im Container, kein Literal |
| `tools/repo/durchstich-keycloak.sh`, `gradle.sh`, `environment-inventory.txt`, `build.gradle.kts` | geprüft, ohne Befund: Geheimnis nur über die Umgebung, nicht als Argument oder Task-Eingabe; Aufräumen auch nach Fehler; `rm`, `chmod`, `id` im Inventar; `tr` stand dort schon |
| neue Tests (`ProvisioningTest`, `KeycloakTargetTest`, `ProvisionierungsspeicherTest`, `KeycloakDurchstichTest`) | geprüft, ohne Befund: jeder neue Fall wird unter seiner Mutation rot |
| Plan slice-041, `docs/developer/bauen-und-testen.md` | geprüft, ohne Befund: Nr. 5 ohne „Herausfiltern“, Nr. 14, 18, 19 neu, §6 um zwei Punkte ergänzt; Doku ohne „Test-Default“ |
| Kommentare (`AGENTS.md` §3.7), Suppression (§3.2) | geprüft, ohne Befund: Zusage, Grenze, Kopplung im Indikativ; keine Inline-Suppression |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 2 |

F-1 bis F-6 geschlossen. **Finding-Klassen dieses Laufs:** Fehlerklasse am Rand der Transportabsicherung · Schutzwirkung
über eine Naht abschaltbar · Rechtegrenze lässt Zustandsänderung offen

## Verdikt

**Merge-blockierend:** ja, allein wegen N-1 (MEDIUM). Kein HIGH ist offen; F-1 bis F-6 sind geschlossen.

**Übergabe:** N-1 an den Implementer, N-2 und N-3 an den Planner. Die Finding-Klassen gehen in die Closure-Notiz §7.

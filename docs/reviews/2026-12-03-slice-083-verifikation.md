# Verifikation slice-083: Rückrufprüfung des Keycloak-Ziels — 2026-12-03

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§1, §3, §6)
und die Zusagen von `SPEC-267` Nr. 7 a) und `SPEC-293` mit
[LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) und
[LH-RB-14](../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben), nach dem
[Review](2026-12-03-slice-083.md) (F-1 bis F-5, A-3, A-9).

**Vorbehalt:** Der Verifier hat weder gebaut noch reviewt. Gebaut hat slice-083 open-iam-w3, das Review hat w2
geschrieben. Keine Aussage des Plans oder des Reviews ist ohne eigenen Lauf oder eigenes Lesen übernommen; was ich nicht
selbst gefahren habe, steht unter „Nicht eigen gefahren“. Arbeitsbaum `/Development/open-iam-ver083` (detached), die
Mutationen liefen in einem `git clone` davon.

**Stand:** `fdfc3a0a` (`origin/main` bei Beginn und am Ende; seit dem Stand der Anfrage keine Änderung an Code,
Werkzeugen oder Harness). Der Arbeitsbaum war nach allen Läufen sauber, `docker ps -a` vor und nach den Läufen leer.

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

**Ergebnis:** Der Code hält, was die DoD zusagt, mit einer Ausnahme der Wortlaute: Die gestapelte OCSP-Antwort sagt die
erste DoD-Zeile zu, §3 führt sie als „benannt statt gebaut“ (V-1, MEDIUM, ein Befund an der DoD, nicht am Code).
Neun von neun eigenen Mutationen rot, `make gates` und die drei Durchstiche Exit 0. Offen sind die Closure und die
Nachzüge der DoD durch den Planner.

## Zählung

| HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|
| 0 | 1 | 3 | 3 |

## Befunde

- **V-1 MEDIUM — DoD Zeile 1 sagt die gestapelte OCSP-Antwort zu, §3 führt sie als nicht gebaut.** DoD: „gestapelte
  OCSP-Antwort, sonst OCSP, sonst Sperrliste“. §3 (Verfeinerung nach dem Review, F-4) und §6 führen sie ohne Fall, mit
  Trigger, Ausgang „weiter offen“; KDoc von `KeycloakTarget` und `RevocationCheck.trustManagers` nennen die Grenze. Der
  Plan sagt selbst, die DoD ziehe der Planner bei der Closure nach. Der Code ist nicht der Fehler (der Prüfer der
  Plattform wertet die Antwort, `SOFT_FAIL`, `NO_FALLBACK` und `ONLY_END_ENTITY` sind nicht gesetzt);
  die Zeile sagt mehr
  zu, als der Slice hält. Ohne Nachzug ist die Zeile nicht ehrlich ankreuzbar.
- **V-2 LOW — der Satz zur Testinstanz sagt nicht, dass der Durchstich die Rückrufprüfung nicht übt.** Gesucht in KDoc,
  `docs/developer/bauen-und-testen.md`, `harness/README.md` §Sensors, `tools/repo/durchstich-keycloak.sh`: Die KDoc
  sagt „Ein Zertifikat, das selbst Vertrauensanker ist, prüft die Plattform ohne Pfad und damit ohne Rückruf“, §3 sagt
  „die Testinstanz bleibt unberührt“. Dass `make durchstich-keycloak` und `make durchstich-ganzer-weg` die
  Rückrufprüfung
  nicht ausüben (die Testinstanz ist selbstsigniert und zugleich Anker), steht nirgends als Satz; Beleg der Zusage ist
  der Fall „ein Zertifikat, das selbst Vertrauensanker ist, wird ohne Verteilpunkt angenommen“ und der grüne Durchstich
  mit der Voreinstellung `REQUIRE`. Satz in `bauen-und-testen.md` oder in die KDoc nachziehen.
- **V-3 LOW — KDoc „endet der Aufruf als `RETRYABLE`“ gilt für lesende Aufrufe.** `transmit` bildet
  `HttpTimeoutException` (eine `IOException`) bei `write = true` auf `OUTCOME_UNKNOWN` ab. Ein neuer Handshake während
  eines schreibenden Aufrufs (Verbindung nach dem Token nicht wiederverwendet) mit Statusdienst über der Zeitgrenze
  endet also nicht als `RETRYABLE`, obwohl nichts gesendet ist. Am Code gelesen, nicht gefahren; die Fälle prüfen
  `readState`.
- **V-4 LOW — „Gesehen“-Zahlen der Tabelle §3 stammen vom Stand mit 17 Fällen.** Die Klasse hat 21 Fälle
  (`grep -c @Test`). Eigene Zahlen (eindeutige Fälle, beide JDKs): Prüfer entfällt 13 (Tabelle 9), `SOFT_FAIL` 3 (2),
  `OFF` als Voreinstellung 4 (9), Modus nicht weitergereicht 2 (1), `ONLY_END_ENTITY` 3 (3). Das Verhalten (rot) stimmt
  in jeder Zeile; der Kopf der Tabelle nennt den Zählstand, die Zeilen 1 bis 7 tragen ihn nicht fort. Die Abnahme der
  Voreinstellung hängt an vier Fällen, weil der Hilfsaufruf `failureWith` `REQUIRE` ausdrücklich setzt.
- **V-5 INFO — Mutation am Hostnamen nur an einem Fall rot.** `endpointIdentificationAlgorithm = null` macht allein
  „die Eigenschaft der JDK gegen die Prüfung des Servernamens wirkt nicht“ (`KeycloakTargetTest`) rot; „mit OFF weist
  der Connector … falschem Namen weiter ab“ bleibt grün. Der Fall unterscheidet sich vom Fall „mit OFF nimmt … an“
  allein
  in der Adresse des Blatts und ist damit nicht leer; dass er unter dieser Mutation grün bleibt, liegt daran, dass die
  Plattform die Namensprüfung beim `HttpClient` unabhängig von der Einstellung vornimmt (nicht weiter verfolgt,
  Vermutung).
- **V-6 INFO — `make gates` fuhr die Tests nicht.** 65 s, 30 Stempel „uebernommen PASS“
  ([ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md)), darunter
  `test-open-iam-connector-keycloak-jdk21` und `-jdk25`. Die Dauer ist die Dauer mit Stempeln; die Tests liefen in den
  Mutationsläufen (Änderung am Quelltext ändert den Hash).
- **V-7 INFO — `OFF` kommt nur in Fällen vor.** `grep RevocationCheck.OFF` außerhalb von Fällen: kein Treffer;
  `Basiskomposition`, `ProzessTest`, `KeycloakDurchstichTest`, `GanzerWegTest`, `TargetTestBase`, `KeycloakTargetTest`,
  `KeycloakTargetKindsTest` rufen `KeycloakTarget` ohne `revocation`. Die Zeile von `wave-006-adapter` in der Roadmap
  nennt „Sichtbarkeit des abgeschalteten Rückrufs (`OFF` am Konstruktor … `SPEC-267` Nr. 11 f))“.

## DoD Zeile für Zeile

Kästchen setze ich nicht.

| Zeile | Zusage | Beleg (gelesen oder gefahren) | bestätigt |
|---|---|---|---|
| 1 | Prüfer eingeschaltet; zurückgerufen und nicht ermittelbar enden `TRANSPORT_NOT_SECURED` vor dem Geheimnis; Fall je Ausgang, unter Mutation rot | `RevocationCheck.checked`: `PKIXBuilderParameters`, `isRevocationEnabled = false`, `PKIXRevocationChecker` ohne Option (kein `SOFT_FAIL`); `REQUIRE` über `CertPathTrustManagerParameters`; `SSLException` → `TRANSPORT_NOT_SECURED`; `assertRejected` prüft Server-Zähler 0; Fälle: Blatt OCSP, Blatt Sperrliste, Zwischenzertifikat, kein Verteilpunkt (Blatt, Zwischenzertifikat), Statusdienste ohne Antwort, `unknown`; V1, V2, V7, V8 rot | ja, bis auf die gestapelte OCSP-Antwort (V-1) |
| 2 | Test-PKI mit OCSP und Sperrliste je Zertifikat der Kette; Fall gültige Kette | `TestPki`: Wurzel, Zwischenstelle, Blatt, je Aussteller `HttpServer` für OCSP und Sperrliste, frische Schlüssel, Antwortprotokoll; Fälle „gültig mit OCSP und Sperrliste“, „nur Sperrliste“, „nur OCSP“ (Basis grün über Stempel, Mutationsläufe zeigen sie grün bei V3 bis V7) | ja |
| 3 | `OFF` als Parameter, Voreinstellung `REQUIRE`; mit `OFF` entfällt allein der Rückruf, Name und Gültigkeit gelten; `make durchstich-keycloak` grün | Konstruktor `revocation = REQUIRE`; Fälle `OFF` nimmt zurückgerufenes Blatt an, weist falschen Namen, abgelaufenes Zertifikat und fremde Kette ab; V3, V4 rot; Aufrufer: alle ohne Angabe (V-7); `make durchstich-keycloak` Exit 0 | ja |
| 4 | `make gates` grün | Exit 0, 65 s | ja |
| 5 bis 10 | Review, Doku, Closure, Register, Risiken, Paarungen | Review liegt; Closure-Notiz, Register und Ausgänge offen („bei Closure“) | Review ja, übrige offen |

## Gegen die Aufträge

| Punkt | Ergebnis |
|---|---|
| `REQUIRE` für jeden Aufrufer | `grep` jedes Konstruktoraufrufs (alle Aufrufer): kein `OFF` außerhalb von `KeycloakTargetRevocationTest` |
| `PKIXRevocationChecker` ohne `SOFT_FAIL`, kein Rückfall | Code ohne Option; V2 (`SOFT_FAIL`) 3 rot, V8 (`NO_FALLBACK`) 7 rot |
| Hostname unter beiden Modi | `REQUIRE`: `KeycloakTargetTest` (Servername, Voreinstellung); `OFF`: Fall mit falschem Namen; siehe V-5 |
| Abweisung vor dem Geheimnis | `assertRejected` zählt 0 Anfragen am Server; `WaitProbe` meldet `0` |
| `RETRYABLE` unter der Grenze, `TRANSPORT_NOT_SECURED` darüber | Fälle `connect` 1 s und `request` 1 s: `RETRYABLE`, Zähler 0; `WaitProbe` mit Plattform-Wartezeit 2 s: `PERMANENT TRANSPORT_NOT_SECURED 0`; V9 und V6 rot; KDoc stimmt für lesende Aufrufe, siehe V-3 |
| Grenzen mit Trigger | gestapelte OCSP-Antwort: KDoc, §6, ohne Fall; leerer Anker-Speicher: Fall (`InvalidAlgorithmParameterException` bei `REQUIRE`, `OFF` baut), Trigger in KDoc und §6; stilles `OFF`: KDoc, §6, Zeile `wave-006-adapter` der Roadmap |
| Satz zur Testinstanz | siehe V-2 |
| Plan gegen Code | Dateien des Slice: `KeycloakTarget.kt`, `RevocationCheck.kt` (neu), `Der.kt`, `TestPki.kt`, Fallklasse; `durchstich-keycloak.sh` unberührt, im Plan als Ergebnis des Falls begründet; „Ausdrücklich NICHT“ (Profil, Nr. 11 b) bis f), andere Verbindungen, Betreiberanleitung) nicht gebaut |
| Kommentare, `@Suppress` | kein `@Suppress`/`@SuppressWarnings` im Modul (`grep`); KDoc im Indikativ, keine Abwägung im Konjunktiv gefunden; Markdown des Slice: Zeilen über 120 allein Tabellenzeilen; `make docs-check` (in `make gates`) grün |

## Mutationen

Eigene Wegwerfkopie (`git clone` des Stands, `git checkout --detach fdfc3a0a`), je `bash tools/repo/gradle.sh test`
(beide JDKs, Basis ohne Mutation Exit 0 über Stempel). Rot heißt Gradle-Exit 1, null `e:`-Zeilen.

| # | Mutation | rot? | Fälle (eindeutig) |
|---|---|---|---|
| V1 | `REQUIRE` baut den Trust-Manager ohne Prüfer | ja | 13 |
| V2 | Option `SOFT_FAIL` | ja | 3 |
| V3 | `OFF` ist die Voreinstellung | ja | 4 |
| V4 | Modus am Konstruktor nicht weitergereicht (immer `REQUIRE`) | ja | 2 |
| V5 | `endpointIdentificationAlgorithm = null` (eigene) | ja | 1 (V-5) |
| V6 | `SSLException` endet mit `OPERATION_REJECTED` | ja | 18 |
| V7 | Option `ONLY_END_ENTITY` | ja | 3 |
| V8 | Optionen `NO_FALLBACK` und `PREFER_CRLS` | ja | 7 |
| V9 | `connect` gilt nicht für den Handshake (fest 100 s) | ja | 2 |

Neun von neun rot, Mutationen aus der Tabelle: Zeilen 1, 2, 3, 4, 5, 10, 12 (V6 in einer Variante) und V8 als
Abwandlung von Zeile 7. Nicht gefahren: Zeilen 6, 8, 9, 11.

## Läufe

| Lauf | Exit | Dauer |
|---|---|---|
| `docker ps -a` vorher | leer | — |
| `make gates` | 0 | 65 s |
| `make durchstich` | 0 | 21 s |
| `make durchstich-keycloak` | 0 | 44 s |
| `make durchstich-ganzer-weg` | 0 | 43 s |
| `docker ps -a` nachher | leer | — |

Seriell auf `fdfc3a0a`; ein Lauf der drei Durchstiche je Exit 0 erfüllt
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a). Die Vorgabe, `make gates`
bleibe schnell, hält (65 s, mit Stempeln).

## Nicht eigen gefahren

Mutationen Tabelle §3 Zeilen 6, 8, 9, 11; die Dauerläufe des Reviews (F-2: 318 Läufe unter Last); Flackern des Falls
zum Antwortprotokoll (ein Lauf je Mutation, ein grüner Basislauf über Stempel); `JDK`-Zeiten der `WaitProbe`
(5,4 s/5,3 s); Fall „gestapelte OCSP-Antwort“ (keiner vorhanden).

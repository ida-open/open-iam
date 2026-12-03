# Verifikations-Report: slice-056 — 2026-12-03

**Rolle:** Verifier (Modul 11). Frage: Bauen wir es richtig, gegen Plan und DoD. Kein zweites Review, keine Validierung.
Bezug: [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung).

**Vorbehalt:** gleiche Maschine, anderer Kontext (Modul 8). Bauer, Reviewer und Verifier sind w3-Subagenten derselben
Maschine, je mit frischem Kontext. Kontext getrennt, Maschine und Modell nicht; ein blinder Fleck, den alle drei Läufe
aus derselben Quelle teilen, ist dadurch nicht ausgeschlossen. Kein Beleg des Bauers ist ungeprüft übernommen; was
nicht gefahren ist, steht unter „Nicht gefahren“.

**Stand:** `origin/main` `e2664b79` (Arbeitsbaum `../open-iam-ver056`). Gegenstand ab `39ca097a`: Code `617e1c9f`
(davor `16540348`, `561ea863`, `c4d4c962`), Spezifikation `66becb33`, Plan `5ddfd822`, Stempel `39ca097a`. Seit
`39ca097a` ändert `origin/main` keine Datei außer Markdown (`git diff --name-only 39ca097a origin/main`, gefiltert auf
`.md`: leer). **Modell:** claude-sonnet-5-5.

**Gegenstand:** Plan `docs/plan/planning/in-progress/slice-056-secretprovider-in-der-komposition.md`, Review
`docs/reviews/2026-12-03-slice-056.md` (`7112ee0b`, 0 HIGH, 3 MEDIUM, 2 LOW, 5 INFO), Carveout
[CO-007](../plan/carveouts/CO-007-secretprovider-ohne-arten-und-anbindung.md).

## Gefahrene Läufe

| Lauf | Ergebnis |
|---|---|
| Wegwerfkopie von `origin/main` (`git archive`, nicht im Hauptbaum, nicht im eigenen Arbeitsbaum), M0 | `:blf-api:test`, `:open-iam-provisioning:test`, `:referenzanwendung:test` grün (11 s) |
| Mutationen P1, P2, P3, P4, N17, N19, N21, M14, M15, M17 (Auftrag) | je rot, siehe Tabelle |
| Mutationen M3, M4, M11, M16, M20, N2, N4, N8, N26, F9a, F9b, L1 (zusätzlich) | je rot, siehe Tabelle |
| `make solid-check` | `7 Befund(e), davon 0 FAIL` (sieben Ausnahmen `AUS-001` bis `AUS-007`, keine aus diesem Slice) |
| `make architecture-check` | `gesamt: 0 Befund(e)` |
| `bash tools/harness/working-tree-hash.sh` im Hauptklon (HEAD `39ca097a`, sauber) gegen `gates-passed.diffsha` | gleich (`596f801b…`); `gates-passed.head` nennt `39ca097a` |
| Greps im Diff `d7aab30f..39ca097a` (Code und Skripte) | siehe Negativbefunde |

**Nicht gefahren:** `make gates` (es schriebe den Nachweis unter `.harness/state/`, den der Arbeitsbaum
mit dem Hauptklon teilt), die drei Durchstiche (Auftrag: Beleg des Bauers), `make stempel-check`,
die JDK-Matrix von `make test` (die Wegwerfkopie fuhr den Test-Task je Projekt auf der Standard-JDK).

## Mutationen in der Wegwerfkopie

Je Lauf eine Mutation in einer Kopie des committeten Stands, danach die Datei zurückgesetzt; Stempel und Hash-Plan
des Gradle-Plugins ausgeschaltet (nur der Test-Task, ohne `stempelPlan`). „Rot“ nennt die roten Fälle.

| Nr. | Mutation | Rot | Wie im Plan |
|---|---|---|---|
| P1 | `OrderProcessor.read`: Fang auf `IOException` verengt | 1: `ProviderAusfallTest` (Lesen) | 1, gleich |
| P2 | `OrderProcessor.execute`: Fang auf `IOException` verengt | 2: `ProviderAusfallTest` (vor und nach dem Schreiben) | 2, gleich |
| P3 | `execute`: stets `RETRYABLE` statt `OUTCOME_UNKNOWN` | 1: `ProviderAusfallTest` (nach dem Schreiben) | 1, gleich |
| P4 | `targetThrew` nennt die Meldung der Ausnahme | 3: `ProviderAusfallTest` (alle drei) | 3, gleich |
| N17 | `keycloak(...)`: Voreinstellung `revocation = OFF` | 1: `BasiskompositionTest` (Rückruf) | 1, gleich |
| N19 | `revocation` nicht an `KeycloakTarget` gereicht | 1: `BasiskompositionTest` (Rückruf) | 1, gleich |
| N21 | `files[ref] ?: files.values.firstOrNull()` | 1: `DateiSecretProviderTest` (zwei Referenzen) | 1, gleich |
| M14 | `binden`: Referenz ohne Provider durchgelassen | **2**: „ohne Provider“, „abgeleitete Konfiguration“ | 1 |
| M15 | `targetBindings` nach dem Vorrat der Verbindungen | 2: „ohne Provider“, „ohne Pfad“ | 2, gleich |
| M17 | Prüfung der Pfade des `DateiSecretProvider` entfernt | **2**: „ohne Pfad“, „Referenz in Konfiguration und Bindung“ | 1 |
| M16 | `binden` reicht `NO_SECRETS` statt des Providers | 1: `BasiskompositionTest` (reicht ihren Provider) | 1, gleich |
| M20 | anderer Fehlercode statt `PORT_NOT_CONFIGURED` | **3**: „ohne Provider“, „ohne Pfad“, „abgeleitet“ | 2 |
| M3 | `ClientCredentials.toString` nennt `clientSecret` | 1: `SecretValueTest` (CLIENT_CREDENTIALS) | 1, gleich |
| M4 | `KeyAndCertificateChain.toString` nennt den Schlüssel | 1: `SecretValueTest` (KEY_AND_CERTIFICATE_CHAIN) | 1 |
| M11 | Text außerhalb der PEM-Blöcke angenommen | 1: `DateiSecretProviderTest` (Mängel der Art) | 1, gleich |
| N2 | Feldtyp `value?.toString()` statt `as? String` | 1: `DateiSecretProviderTest` (Abweichungen) | Zelle zerstört (V-1) |
| N4 | Verfahren der Schlüssel nur `EC` | 1: `DateiSecretProviderTest` (RSA-Schlüssel) | Zelle zerstört (V-1) |
| N8 | `ZielKonfiguration.mit` verliert `secretRefs` | 1: `BasiskompositionTest` (abgeleitet) | 1, gleich |
| N26 | `keycloak(secret = …)` bindet fest `KEYCLOAK_SECRET` | 1: `BasiskompositionTest` (Referenz des Ziels) | 1, gleich |
| F9a | `bytes.size >= MAX_BYTES` | 1: `DateiSecretProviderTest` (Grenze) | Zelle zerstört (V-1) |
| F9b | `readAllBytes` statt begrenztem Lesen | rot als Absturz des Test-Executors (V-7) | Zelle zerstört (V-1) |
| L1 | Log in `unavailable` entfernt | 1: `DateiSecretProviderTest` (Log) | Zelle zerstört (V-1) |

Nicht nachgefahren: M1, M2, M5 bis M10, M12, M13, M22 bis M24 und D1 (Durchstich, Docker; der Auftrag nahm die
Durchstiche aus).

## DoD, Zeile für Zeile

Die Häkchen im Plan sind alle offen; gesetzt wird sie nicht vom Verifier. Bestätigt heißt: Beleg gesehen.

1. **`SecretValue` führt vier Arten; keine Textform nennt einen geheimen Wert; Fall je Art — bestätigt.**
   `Secrets.kt` führt `Password`, `BearerToken`, `ClientCredentials`, `KeyAndCertificateChain`, keine `data class`; die
   Textformen nennen die Art (`ClientCredentials` zusätzlich die `clientId`, `KeyAndCertificateChain` nur die Zahl der
   Zertifikate). `SecretValueTest` hält je Art die Textform; M3 und M4 färben ihn rot. `DateiSecretProviderTest` hat je
   Art einen Fall mit allen Feldern. **Die Zeile ist nach dem Review geändert** (F-8): „geheimen“ steht neu im Wortlaut,
   dazu die Klammer „die `clientId` ist die öffentliche Kennung des Clients und kein geheimer Wert“; §6 trägt es als
   „geklärt (Entscheid des Architects)“. Das ist vor der Closure erlaubt. Bleibt offen: V-4.
2. **Komposition nimmt den `SecretProvider` an, reicht ihn an die Connectoren, `PORT_NOT_CONFIGURED` rot unter
   Mutation; Provider liest nach [ADR-0037](../plan/adr/0037-aufbau-der-referenzanwendung.md) Nr. 9 aus Dateien —
   bestätigt.** `Basiskomposition(secrets: SecretProvider?, targets: List<ZielKonfiguration>)`; `binden` steht vor
   `PostgresConnectionPool` (M15 rot, `untouched`-Verbindung wirft). Ohne Provider und mit Referenz, mit
   `DateiSecretProvider` ohne Pfad: `BlfException(PORT_NOT_CONFIGURED)`; rot unter M14, M15, M17, M20; Weitergabe an den
   Connector rot unter M16. `DateiSecretProvider` liest bei jedem `resolve` (Rotationsfall, M5 laut Plan). Ob der
   Provider im Durchstich tatsächlich die Datei des Skripts liest, trägt allein der Beleg des Bauers (V-5).
3. **`make gates` grün — bestätigt für den Stand `39ca097a`, nicht neu gefahren.** Der Nachweis im Hauptklon
   (`gates-passed.diffsha`) gleicht dem Inhalts-Hash des Baums von `39ca097a` (selbst gerechnet), und `record-gates`
   läuft nur nach grünen Gates. `make solid-check` und `make architecture-check` fuhr ich zusätzlich: grün.
   Seit `39ca097a` änderte sich keine Nicht-Markdown-Datei.
4. **Review durchgeführt, Report liegt vor — bestätigt.** `docs/reviews/2026-12-03-slice-056.md`; F-1 bis F-10 siehe
   unten.
5. **Doku-Update — bestätigt.** `docs/developer/bauen-und-testen.md` nennt die Datei des Laufs
   (`DateiSecretProvider`, Art `CLIENT_CREDENTIALS`, Verzeichnis des Laufs außerhalb des Arbeitsbaums, Eigenschaft
   `openiam.keycloak.secretFile`) und `PORT_NOT_CONFIGURED`; das stimmt mit `durchstich-keycloak.sh`, `gradle.sh` und
   `build.gradle.kts` überein. `harness/README.md` §Sensors: die Zeilen von `make durchstich-keycloak` und
   `make durchstich-ganzer-weg` tragen die Bindung an
   [ADR-0037](../plan/adr/0037-aufbau-der-referenzanwendung.md) (Diff in beiden Zeilen, sonst nichts).
   Keine neue Zahl in den Zeilen oder der Doku; die „26“ und „10 von 13“ stehen nur im Plan (§3, §6). Nutzerdoku
   (`docs/user/komposition.md`, `eigenen-adapter-schreiben.md`) nennt die vier Arten und `PORT_NOT_CONFIGURED` schon.
6. **Closure-Notiz mit Lerneintrag — nicht bestätigt.** §7 trägt „offen bis zur Closure“; Aufgabe der Closure.
7. **Beobachtungs-Register fortgeschrieben — nicht bestätigt.** Unter `docs/plan/planning/observations/` steht
   `slice-056` allein in der Datei `evidence/slice-048.md` einer anderen Beobachtung; keine neue Datei, §7 offen.
   Kandidaten aus diesem Lauf: `plan-tabelle-neben-dem-code` (V-1) und `randwert-ohne-fall` (V-2).
8. **Jedes Risiko aus §6 trägt einen Ausgang — teilweise.** Acht tragen einen Ausgang (entfallen, akzeptiert mit
   Trigger, weiter offen mit Träger, geklärt). Das erste („[ADR-0037](../plan/adr/0037-aufbau-der-referenzanwendung.md)
   wird anders angenommen“) trägt „bei Closure“; die ADR steht auf `Accepted`, vorgeschlagener Ausgang: entfallen. Der
   Planner setzt ihn bei der Closure. Die Träger der Ausgänge sind belegt: Roadmap-Zeile `wave-003-persistenz` nennt
   „die Belegung der Zugangsdaten je Mandant“; die Spezifikation führt die Signatur (`SPEC-095` f)) und die ungeprüfte
   Paarung (`SPEC-187` Nr. 13 a)).
9. **Drei Paarungen (Anker · Folge-Slice · Register) — nicht bestätigt**; fällt mit der Welle-Closure an.

## CO-007

| Zeile des Carveouts | Erledigt durch den Diff |
|---|---|
| Fall je Art und Fall `PORT_NOT_CONFIGURED`, rot unter Mutation | ja (siehe Mutationen); Haken setzt die Closure |
| `slice-056` liegt in `done/` | offen (Closure) |
| `make gates` grün | ja für `39ca097a` (DoD 3) |
| `git mv` nach `done/` | offen (Closure) |
| Geltungs-Konfiguration: `Secrets.kt` „allein `ClientCredentials`“ | erledigt: vier Arten; die KDoc nennt keine Abweichung mehr |
| Geltungs-Konfiguration: `Basiskomposition.kt` `keycloak`/`KEYCLOAK_SECRET` | erledigt: die Konfiguration nennt die Referenz, die Komposition prüft sie |

Auflösungs-Trigger („`slice-056` liegt in `done/`, und es gilt …“): der Teil „es gilt“ ist durch den Diff belegt,
der Teil „in `done/`“ folgt der Closure.

## Plan §3 gegen den Diff

Dateitabelle gegen `git diff d7aab30f 39ca097a` (Code, Skripte, Doku des Slice): jede geänderte Datei steht in
der Tabelle oder in ihrer Sammelzeile (`Errors.kt`, `Secrets.kt`, `OrderProcessor.kt`, `DateiSecretProvider.kt` neu,
`ZielKonfiguration.kt` neu, `Basiskomposition.kt`, die drei Durchstich-Tests, `durchstich-keycloak.sh`, `gradle.sh`,
`build.gradle.kts`, die vier Testdateien und `Doubles.kt`, `harness/README.md`, `bauen-und-testen.md`, `stempel/`,
Spezifikation). Der Rest des Diffs (`.viper.sh`, `.claude/commands/`, `docs/user/`, andere Slices und ADRs) gehört
anderen Läufen. `open-iam-connector-keycloak` ist unverändert (kein Diff). „Gelesen“ nennt nur Gelesenes. Die Fälle je
Zusage haben je einen Träger im Code; die Mutationstabelle weicht an den in V-1 genannten Stellen vom Lauf ab. §1 „Nicht
in diesem Slice“ (Verwahrung, Rotation, Verbindungen nach `SPEC-267` Nr. 1, gegenseitige Authentisierung) ist im Diff
nicht gebaut; keine DoD-Zeile sagt es zu (geprüft gegen §1 und „Benannt statt gebaut“, ohne Befund). Die Klasse
`dod-sagt-ungebautes-zu` aus dem Register trifft nicht zu.

## Review-Befunde F-1 bis F-10

| # | Behandlung | Beleg |
|---|---|---|
| F-1 | behoben | `ProviderAusfallTest`: Lesen `RETRYABLE`, `apply` vor dem Schreiben `RETRYABLE`, nach dem Schreiben `RECONCILING` mit `outcomeUnknown`; Log (`WARNING`) nennt die Klasse der Ausnahme, nie die Meldung (`entry.thrown == null`, Test auf `secretText`). P1 bis P4 rot |
| F-2 | behoben | Voreinstellung `REQUIRE`, Weitergabe an `KeycloakTarget`; N17 und N19 je rot. `OFF` ohne Begründung am Aufruf: V-9 |
| F-3 | behoben | Fall mit zwei Referenzen und einer dritten ohne Pfad; N21 rot |
| F-4 | behoben | `BEARER_TOKEN` mit sieben Negativfällen, „Feld kein Text“ allein mit falschem Typ (`{"password":42}`, Liste, `null`), RSA-Schlüssel; N2 und N4 rot. Rest: V-2 |
| F-5 | behoben | Fälle für `mit` und `keycloak(secret = …)`; N8 und N26 rot |
| F-6 | behoben | §6 „weiter offen; Träger: Roadmap, Zeile `wave-003-persistenz`“; die Zeile nennt die Belegung je Mandant |
| F-7 | behoben | Die Lücken stehen mit Ausgang in §6 (entfallen, akzeptiert mit Trigger); Spezifikation führt Signatur und Paarung |
| F-8 | behoben durch DoD-Wortlaut | „geheimen“ und Klammer in DoD Zeile 1; Textform und Test bleiben; V-4 |
| F-9 | behoben | `readNBytes(MAX_BYTES + 1)` nach der Größenprüfung; Fälle `MAX_BYTES` genau, ein Byte mehr, `/dev/zero`; F9a und F9b rot |
| F-10 | behoben | `umask 077` im Unterprozess und `chmod 600`; `trap cleanup EXIT` entfernt das Verzeichnis. Ein Fall hält es nicht (das Skript ist kein Gate; Beleg allein der Durchstich-Lauf) |

## Findings

| # | Kat. | Befund | Beleg · Ort |
|---|---|---|---|
| V-1 | MEDIUM | Die Mutationstabelle in §3 stimmt an acht Zeilen nicht mit dem Lauf überein. Die Zeilen N2, N4, F9a, F9b und L1 tragen in der Spalte „Rot“ ein zerstörtes Ende (`ProviderAusfallTest` (Lesen)0 bis (Lesen)4) statt Test und Fall; tatsächlich färben N2, N4, F9a, L1 je einen Fall von `DateiSecretProviderTest`, F9b stürzt den Test-Executor. M14 und M17 zählen 1 rote Fälle, der Lauf 2; M20 zählt 2, der Lauf 3. Die Tabelle ist der Beleg der Zusage „rot unter Mutation“ (DoD 2); wer sie nachfährt, sucht den roten Fall in der falschen Klasse. Der Planner stellt sie vor der Closure richtig. | Plan §3 „Mutationen“; Läufe oben |
| V-2 | LOW | Die Fitness-Zeile von [ADR-0037](../plan/adr/0037-aufbau-der-referenzanwendung.md) („je Art: eine leere, eine abgeschnittene und eine ungültige Datei“) trägt nicht jede Art: `PASSWORD` und `BEARER_TOKEN` haben leere und abgeschnittene Datei; `CLIENT_CREDENTIALS` nur „clientSecret fehlt“ und „clientId leer“; `KEY_AND_CERTIFICATE_CHAIN` keine leere und keine abgeschnittene Datei (nur Mängel der PEM-Blöcke). Der Pfad bis `JsonReader` ist für alle Arten derselbe (`load`), eine art-spezifische Mutation ist nicht gefahren; die Zeile der ADR sagt „je Art“. | `DateiSecretProviderTest` „jede Abweichung …“ |
| V-3 | LOW | Eine neue Zeile ist 121 Zeichen lang (`override fun log(level: …, p: Array<out Any?>?) {`), obwohl `c4d4c962` „Zeilen höchstens 120 Zeichen in den neuen Dateien“ nennt; kein Gate prüft Kotlin-Zeilen. | `DateiSecretProviderTest.kt` Z. 236 |
| V-4 | LOW | DoD Zeile 1 sagt „keinen geheimen Wert“, `SPEC-095` f) (3) sagt „Kein Wert erscheint in Log, Trace, Audit, Auftrag oder Bericht“, und `SPEC-187` Nr. 13 a) nennt jedes Feld der Datei „Wert“, auch `clientId`. Der Code folgt dem Entscheid des Architects (Textform nennt die `clientId`); die DoD wurde nach dem Review dem Code angepasst, die Spezifikation nicht. Kein Widerspruch im Verhalten, aber ein Satz der Spezifikation, den eine Textform mit `clientId` lesbar verletzt. Träger: Architect (Spezifikation präzisiert „Wert“ als geheimen Wert) oder Closure-Notiz nennt die Auslegung. | `Secrets.kt` `ClientCredentials.toString`; Plan DoD 1, §6 |
| V-5 | INFO | Die drei Durchstiche sind Beleg des Bauers; ich fuhr sie nicht. Der Lauf des Bauers lag auf `f10747b6`, das nach dem Rebase nicht auf dem Hauptzweig liegt (`merge-base --is-ancestor`: nein). `git diff --name-only f10747b6 39ca097a` listet keine Nicht-Markdown-Datei, `39ca097a..origin/main` ebenso; der Beleg deckt den Code des Hauptzweigs also, sobald die Closure-Notiz ihn mit „Vorgänger `f10747b6`, seither keine Nicht-Markdown-Datei geändert“ oder neu mit `39ca097a` nennt (`AGENTS.md` §6). Im Repo liegt kein Beleg-Text; der Plan trägt ihn noch nicht. | `AGENTS.md` §6; Plan §7 offen |
| V-6 | INFO | Nicht nachgefahren sind M1, M2, M5 bis M10, M12, M13, M22 bis M24 und D1 („10 von 13“ im Durchstich). Die gefahrenen Mutationen decken jede Zusage der DoD Zeilen 1 und 2 (Textform je Art mit M3 und M4, Fehlercode, Reihenfolge, Provider-Weitergabe, Pfad). | Läufe oben |
| V-7 | INFO | F9b (`readAllBytes` statt begrenztem Lesen) wird rot, weil der Fall `/dev/zero` den Test-Executor abstürzen lässt (`Gradle Test Executor 1 FAILED`, Speicher), nicht durch eine Zusicherung. Der Fall hält die Zusage, aber nur als Absturz; ein Fall mit einer großen, endlichen Datei trüge sie als Zusicherung (der Fall „MAX_BYTES + 1 Byte“ trägt F9a). | `DateiSecretProviderTest` „Gerät ohne Ende“ |
| V-8 | INFO | §6 trägt für das Risiko „[ADR-0037](../plan/adr/0037-aufbau-der-referenzanwendung.md) wird anders angenommen“ noch „bei Closure“; die ADR steht auf `Accepted` mit Nr. 9. Vorschlag für die Closure: entfallen. Die Zeilen von `make durchstich-keycloak` und `make durchstich-ganzer-weg` nennen die Datei des Laufs nicht (Bindung ja, Beschreibung nein); `bauen-und-testen.md` trägt sie. | Plan §6; `harness/README.md` §Sensors |
| V-9 | INFO | `keycloak(..., revocation = RevocationCheck.OFF)` ist am Aufruf ohne Begründung und Audit-Ereignis setzbar, `SPEC-293` nennt `OFF` eine Lockerung mit beidem. Das ist der Entscheid „OFF nur ausdrücklich“ (Architect); der Connector hält die Verantwortung für die Verbindung. Ein Fall hält allein Voreinstellung und Weitergabe. | `Basiskomposition.kt` `keycloak` |

## Negativbefunde

| Gesucht | Ergebnis |
|---|---|
| Wert in `toString`, Meldung, Ursache, Log | Diff gegrept auf `println`, `printStackTrace`, `.message`, `cause`, `.log(`, Logger: `SecretUnavailable` und `BlfException` nennen Referenz (und Pfad), keine Ursache angehängt (Test `assertNull(failure.cause)`), das Log des Aufrufers nennt allein die Klasse; kein Befund |
| Pfadbildung der Referenz (Traversal) | Der Pfad steht in der `Map<SecretRef, SecretFile>` des Betreibers; kein Code bildet einen Pfad aus `scope` oder `name`; kein Befund |
| Zugangsdaten im Repo | Testwerte `test-…-4711`, `GEHEIMER-INHALT-4711`, `test-store-4711` sind künstlich; Schlüssel und Zertifikate erzeugt `keytool` der JDK je Lauf; im Skript erzeugt `random()` den Wert je Lauf; kein PEM-Block im Diff; kein Befund |
| Datei im Laufverzeichnis | `mktemp -d`, `umask 077` im Unterprozess, `chmod 600`, `trap cleanup EXIT` mit `rm -rf "$tls"`; `printf` ist Builtin, der Wert steht nicht in der Prozessliste; kein Befund (Mount in Keycloak: akzeptiertes Risiko §6) |
| `@Suppress`, `@SuppressWarnings`, `noqa`, `nolint` | im Diff keines; `make solid-check` 0 FAIL |
| Commit-Messages | alle 15 Commits des Slice nennen [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) und keine `SPEC-`/`ARC-`-Kennung (`git log` gegrept) |
| Kommentare (§3.7) | KDoc von `DateiSecretProvider`, `ZielKonfiguration`, `Basiskomposition`, `Secrets.kt`, `OrderProcessor.targetThrew` und die Skriptkommentare sind Indikativ über den Ist-Zustand; kein Konjunktiv über eine verworfene Alternative, kein „früher“ |
| Zeilenlänge ≤ 120 | eine neue Zeile mit 121 (V-3); die übrigen längeren Zeilen im Diff (`Basiskomposition.kt` 138, 152, 176 Zeichen; `Doubles.kt` 128) sind bestehende Zeilen, deren Inhalt der Slice nur umbenannte |
| Werkzeuge im Skript (§3.1) | neu `printf`, `umask` (Builtins) und `chmod`; `chmod` steht in `tools/repo/environment-inventory.txt` mit `durchstich-keycloak.sh`; kein neues Kommando |
| Spezifikation: Decken-Regel | `66becb33` nennt keine ADR, keinen Slice, keine Welle; keine Anforderung am falschen Ort |
| Plan gegen „Benannt statt gebaut“ | keine DoD-Zeile sagt Ungebautes zu |
| Zahl in einer Target-Zeile oder Sensor-Beschreibung | keine neue |

## Spec-Commit `66becb33`

Der Commit legt in `SPEC-095` f) die Signatur der vierten Art fest (`PrivateKey` und Liste von `X509Certificate`, das
eigene Zertifikat zuerst) und in `SPEC-187` Nr. 13 a), dass die Paarung von Schlüssel und erstem
Zertifikat nicht geprüft wird; beides präzisiert, ohne zu erweitern, nennt keine ADR und keinen Slice,
trägt je eine Historie-Zeile, und der Code (`KeyAndCertificateChain`, `certificateChain`)
folgt dem Wortlaut; den Satz „eine Fehlpaarung zeigt sich beim Aufbau der
TLS-Verbindung“ hält kein Fall dieses Slice.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 3 |
| INFO | 5 |

**DoD-Zeilen nicht bestätigt:** 6 (Closure-Notiz), 7 (Register), 9 (Paarungen) — Aufgaben der Closure; Zeile 8
teilweise (ein Ausgang „bei Closure“). Die Zeilen 1 bis 5 sind bestätigt.

## Verdikt

Der Stand `39ca097a` erfüllt die Zusagen der DoD Zeilen 1 bis 5; kein HIGH. Vor der Closure: V-1 (Mutationstabelle im
Plan berichtigen, Planner), V-4 (Auslegung von „Wert“ klären, Architect, oder in der Closure-Notiz nennen), die
Durchstich-Belege mit Commit auf dem Hauptzweig in §7 (V-5) und die Ausgänge aus §6 (V-8). V-2 und V-3 sind kleine
Nachzüge am Code, kein Blocker.

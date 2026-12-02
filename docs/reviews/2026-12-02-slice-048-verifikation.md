# Verifikation slice-048: Mandantenbindung und Verbote am Keycloak-Ziel — 2026-12-02

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§3, §6) und die
Zusagen von `SPEC-453` Nr. 2, `SPEC-357` Nr. 2 a) und Nr. 5, `SPEC-220` Nr. 6 und Nr. 8 c), `SPEC-141` Nr. 5,
`SPEC-139`, `SPEC-210`, `SPEC-166` mit
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) und
[LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung); nicht gegen den Diff, den hat
das [Review](2026-12-02-slice-048.md) getan. Die DoD-Zeilen sind zusätzlich gegen die Listen „Benannt statt gebaut“ und
„Ausdrücklich NICHT“ des Plans und gegen die benannten Grenzen der Vorgänger-Slices gehalten (slice-113).

**Vorbehalt:** Der Verifier hat weder gebaut noch reviewt. Gebaut hat slice-048 w3, reviewt hat w2 (0 HIGH, 7 MEDIUM,
5 INFO, Stand `181ad78`); die Einarbeitung von F-1 bis F-7 steht in `4d06b04`, `79d0932`, `0f66240`, `ef9cec2`,
`b668e04`, `0988f9a`. Eine Implementer-Datei liegt nicht vor; die Behauptung sind die DoD, die Commit-Folge,
§3 des Plans und der Review-Report. Keine Aussage daraus ist ohne eigenen Lauf übernommen.

**Stand:** `0988f9a`. Arbeitsbaum `/Development/open-iam-verif-048` (detached), nach allen Läufen sauber (`git status`:
nur der Link `.harness/state`). Mutationen liefen allein in einer Wegwerfkopie (Klon des Stands im Scratchpad), nie im
Arbeitsbaum. `docker ps -a` war vor dem ersten Durchstich und nach jedem Lauf leer. **Maschine:** open-iam-w1.

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-02

**Ergebnis:** Alle Liefer-Punkte der DoD sind bestätigt; die drei Durchstiche (`make durchstich-keycloak` zweimal) und
`make gates` enden mit Exit 0, und 18 eigene Mutationen am Produktcode sind alle rot. Befunde: 0 HIGH, 0 MEDIUM, 2 LOW,
3 INFO; die offenen Punkte sind die Closure-Punkte.

## Zählung

| HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|
| 0 | 0 | 2 | 3 |

## DoD Zeile für Zeile

| DoD-Zeile (§2) | Ergebnis | Beleg (eigener Lauf) |
|---|---|---|
| (1) Zielkonfiguration und Bindung gelten allein im Mandanten; `TargetRef.tenantId` und `access` aus der Bindung; Fall mit zwei Mandanten, rot unter Mutation; Auftrag ohne Bindung `RETRYABLE`, Worker läuft weiter; Zugangsdaten und Gegenstelle „Benannt statt gebaut“ | bestätigt, siehe V-1, V-3 | Code: `ProvisioningTargetBinding(tenantId, …)` mit `ref()` ohne Parameter; `DesiredStateRecorder` gruppiert `bindings.groupBy { it.tenantId }` und nimmt `bindings[tenantId].orEmpty()`; `OrderProcessor` schlüsselt `it.tenantId to it.targetId`; `Basiskomposition.keycloak(tenantId, endpoint, target, secret)` mit Mandant als erstem Parameter. `MandantenbindungTest` (zwei Mandanten, gleiche `targetId`, gleiche `SecretRef`, zwei Ziel-Doubles) prüft je Ziel `tenantId` und `access`. Mutationen V1, V2, V3 rot. Die DoD sagt ehrlich, was gebaut ist („Was hinter einer Referenz … ist Benannt statt gebaut“); „nur gegenüber dieser Gegenstelle“ steht in §3 mit Trägern `wave-003-persistenz` (Belegung je Mandant, `SPEC-357` Nr. 2 a)) und `wave-005-iam` (Bindung an die Gegenstelle), beide in Zeilen 35 und 37 der Roadmap genannt |
| (2) `service-account-` in `apply` vor jedem Aufruf `MAPPING_VIOLATION`, kein Benutzer in Keycloak; Standard-Rolle `default-roles-<realm>` nie zugeordnet | bestätigt, siehe V-2 | `KeycloakTarget.create`: `username.startsWith("service-account-", ignoreCase = true)` steht vor Kennzeichen (`markerField`, `recordCreation`), `beforeWrite` und `POST`; `KeycloakTargetVerbotTest` prüft drei Schreibweisen: `calls.isEmpty()`, `tokens == 0`, kein Kennzeichen; der Vorab-Abgleich liest davor (Test „liest ohne Treffer“); Grenzfälle `service-accounts@…`, `ada@service-account-x.org`, `xservice-account-1`, `service-account` legen an. `KeycloakDurchstichTest`: Auftrag `QUARANTINED` mit `MAPPING_VIOLATION`, kein Benutzer in Keycloak, kein Konto in `obj_account`. `UserGrants.plan(realm, …)` blockiert `standardRole(realm, it)` auch außerhalb der Positivliste, ohne Groß/Klein, mit `call.realm`. Mutationen V4, V4b, V8, V9, V10 rot |
| (3) Weiterleitung: anderer Server `SCOPE_VIOLATION`, niedrigere Transportsicherheit `TRANSPORT_NOT_SECURED`, vor dem Folgen, dauerhaft | bestätigt | `Call.check`: `status in REDIRECTS -> permanent(redirectReason(location))`; `HttpClient.Redirect.NEVER`. Fälle: anderer Host und Port für 301/302/303/307/308, `//`-Ort, Unterstrich, IDN, `\@`, Port ohne Zahl, IPv6, Standardport mit und ohne `:`, `http`/`ftp` auf anderem Server (Vorrang `SCOPE_VIOLATION`), `http` am selben Host `TRANSPORT_NOT_SECURED`, selber Server, Userinfo, Punkt am Ende, relativ, leer, ohne Autorität, ohne `Location` je `OPERATION_REJECTED`; lesend, schreibend und beim Token-Endpunkt; jeweils ein Aufruf. Mutationen V5, V5b, V11 bis V14 rot |
| (4) Auftrag ohne Bindung: `RETRYABLE` ohne Zielwirkung, `SPEC-210`-Zählung, danach `QUARANTINED` mit `RETRIES_EXHAUSTED`; Worker fängt je Mandant | bestätigt, siehe V-3 | `OrderProcessor.releaseUnbound` ruft `OrderStateMachine.readFailed` mit `RETRYABLE`: `attempts` bleibt 0, `readRetries` 1, `nextRunAt` nach `now`, Lease frei, kein Aufruf des Ziels (Test beider Reihenfolgen `[other, tenant]` und `[tenant, other]`); nach `MAX_READ_RETRIES + 1` Läufen `QUARANTINED`, `RETRIES_EXHAUSTED`, `attempts` 0. `ProvisioningWorker.runOnce` fängt `RuntimeException` je Mandant, schreibt Log und `lastFailure`, läuft weiter (Test in beiden Reihenfolgen). Mutationen V6, V7, V15, V16 rot |
| `make gates` grün | bestätigt | Exit 0, 48 s. 28 von 30 stempelbaren Einheiten übernommen, Stichprobe `test-blf-security-jdk21` und `test-open-iam-provisioning-jdk25` gefahren (PASS); `compose-pin-check`, `solid-check` (7 Befunde, 0 FAIL), `stempel-check` gültig |
| Review durchgeführt, Report liegt vor | bestätigt | `docs/reviews/2026-12-02-slice-048.md` (w2, 0 HIGH, 7 MEDIUM, 5 INFO) |
| Doku-Update, falls ein öffentlicher Vertrag berührt ist | bestätigt | Zeile von `make durchstich-keycloak` in `harness/README.md` §Sensors nennt „Mandant, Dienstkonto“ und bindet [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung); keine Zahl aus dem Bestand. Die Schärfung der Spezifikation trägt laut Plan `slice-108` (Benannt statt gebaut) |
| Closure-Notiz mit Steering-Loop-Lerneintrag | offen | §7 trägt „offen bis zur Closure“ |
| Beobachtungs-Register fortgeschrieben oder „keine Beobachtung“ in §7 | offen | §7 nennt es „offen bis zur Closure“ |
| Jedes Risiko aus §6 trägt einen Ausgang | offen | vier Risiken, alle „Ausgang: bei Closure“ |
| Die drei Paarungen prüft die nächste Welle-Closure | offen | Zusage an die Welle, nicht jetzt prüfbar |

Alle Kästchen in §2 stehen auf `[ ]`, auch die der bestätigten Zeilen; abzuhaken ist Sache der Closure.

### Vergleich mit „Benannt statt gebaut“ und „Ausdrücklich NICHT“

| DoD-Zeile | Steht dort | Ergebnis |
|---|---|---|
| (1) Mandant trennt Bindungen | NICHT: Zielkonfiguration über die Bindung je Mandant hinaus (`SPEC-453` Nr. 2 und 3); Benannt: Belegung der Zugangsdaten, Gegenstelle, Prüfung der Liste, Grenze der Komposition | DoD sagt allein „Ein Mandant kann die Referenz eines anderen im Aufruf nicht nutzen“ und verweist den Rest auf §3: keine Zusage über die Listen hinaus (F-1 und F-6 des Reviews sind in DoD und Plan eingearbeitet) |
| (1) `RETRYABLE` ohne Bindung | Benannt: Auftrag bleibt fällig bis Bindung oder `RETRIES_EXHAUSTED`; viele Aufträge belegen die Gruppe | DoD sagt nicht mehr als gebaut |
| (2) vor jedem Aufruf | Benannt: gilt für die Aufrufe von `apply`, der Vorab-Abgleich liest zuvor; übrige Buchstaben von `SPEC-220` Nr. 8 | DoD trägt die Klammer „(der Vorab-Abgleich liest zuvor)“ (F-2 eingearbeitet); der Fall eines vorhandenen Benutzers mit diesem Namensanfang ist benannt |
| (2) Standard-Rolle | Benannt: Ausgang `MAPPING_VIOLATION` ist Lücke in `SPEC-220` Nr. 6 a), `checkMapping` ist `wave-006-adapter` | DoD sagt „ordnet sie nie zu“, nicht `checkMapping` |
| (3) Weiterleitung | NICHT: Folgen innerhalb des Zielservers (`wave-006-adapter`); Benannt: Vorrang und „anderer Server“ als Lücke von `SPEC-141` Nr. 5 (`slice-108`), textlicher Host-Vergleich | DoD nennt allein die zwei Grund-Codes vor dem Folgen |
| Vorgänger | Keine Grenze in `slice-054`, `slice-058`, `slice-060` und in der Closure von `wave-010-durchstich` widerspricht einer Zeile; die Closure ordnet V-2, V-3, V-5 und R-30 diesem Slice zu | kein Befund an der DoD |

## Mutationen

Gefahren in einem Klon des Stands `0988f9a` im Scratchpad (nicht im Arbeitsbaum), je eine Mutation, danach
`git checkout`. Lauf: Gradle `test` des betroffenen Moduls auf der Standard-JDK, offline, mit Prüfsummen. „Rot“ zählt
die verschiedenen roten Fälle. Alle 18 sind rot; der Plan-Bezug nennt die Nummer der Mutationstabelle in §3, soweit
sie dieselbe Stelle trifft.

| Nr. | Mutation | Plan | Rot | Roter Fall |
|---|---|---|---|---|
| V1 | `OrderProcessor`: Bindungen allein unter `targetId` (Mandant aus der Bindung entfernt) | M2 | ja, 4 | `MandantenbindungTest`: zwei Mandanten; Auftrag ohne Bindung in beiden Reihenfolgen; `RETRIES_EXHAUSTED` |
| V2 | `DesiredStateRecorder`: Bindungen aller Mandanten | M1 | ja, 1 | `MandantenbindungTest`: Meldung ohne Bindung ergibt weder Paar noch Auftrag |
| V3 | `ref()`: fester Mandant `t-1` im `TargetRef` | M3 | ja, 1 | `MandantenbindungTest`: zwei Mandanten (Plan nennt zwei rote; hier einer, `BasiskompositionTest` nicht mitgelaufen) |
| V4 | `service-account-` nur am Ende (`endsWith`) | — | ja, 2 | `KeycloakTargetVerbotTest`: vor jedem Aufruf; Vorab-Abgleich |
| V4b | Prüfung auf `service-account-` entfernt | M5 | ja, 2 | `KeycloakTargetVerbotTest`: vor jedem Aufruf; Vorab-Abgleich |
| V5 | `HttpClient` folgt Weiterleitungen (`ALWAYS`) | M15 | ja, 9 | `KeycloakTargetVerbotTest`: alle Weiterleitungsfälle, Token, schreibend |
| V5b | Zweig der Weiterleitung in `check` entfernt | M11 | ja, 7 | `KeycloakTargetVerbotTest`: anderer Server, Transport, Vorrang, schreibend, Token |
| V6 | `ProvisioningWorker` fängt die Ausnahme nicht (`catch` auf andere Klasse) | N2 | ja, 2 | `MandantenbindungTest` (Worker), `KontoTest` |
| V7 | Worker bricht beim ersten Fehler eines Mandanten ab (Reihenfolge der Mandanten) | — | ja, 1 | `MandantenbindungTest`: Ausnahme eines Mandanten beendet nur dessen Lauf (Fall `[other, tenant]`) |
| V8 | `plan` mit festem Realm `master` (lesend und in `apply`) | M18, M19 | ja, 2 | `KeycloakTargetVerbotTest`: Standard-Rolle, beide Fälle |
| V9 | Standard-Rolle nicht blockiert | M9 | ja, 2 | `KeycloakTargetVerbotTest`: Standard-Rolle, beide Fälle |
| V10 | Standard-Rolle nur bei Nennung in der Positivliste blockiert | M10b | ja, 1 | `KeycloakTargetVerbotTest`: außerhalb der Positivliste |
| V11 | Host der Weiterleitung nicht verglichen | N15 | ja, 3 | `KeycloakTargetVerbotTest`: anderer Server, URI-Randformen, Vorrang |
| V12 | Port der Weiterleitung nicht verglichen | N16 | ja, 3 | `KeycloakTargetVerbotTest`: anderer Server, URI-Randformen, Standardport |
| V13 | Ort ohne `https` ergibt `OPERATION_REJECTED` statt `TRANSPORT_NOT_SECURED` | N17 | ja, 1 | `KeycloakTargetVerbotTest`: niedrigere Transportsicherheit |
| V14 | Transportsicherheit vor „anderer Server“ | N12 | ja, 1 | `KeycloakTargetVerbotTest`: Vorrang |
| V15 | Auftrag ohne Bindung endet dauerhaft statt `RETRYABLE` | N3 | ja, 3 | `MandantenbindungTest`: beide Reihenfolgen, `RETRIES_EXHAUSTED` |
| V16 | Auftrag ohne Bindung: Ausnahme statt Freigabe | N1 | ja, 3 | `MandantenbindungTest`: beide Reihenfolgen, `RETRIES_EXHAUSTED` |

Nicht nachgefahren sind M3b, M4, M6 bis M8b, M10, N4, N7 bis N11, N13, N14 sowie D1 und D2 gegen Keycloak; ihre
Zeilen stammen aus dem Plan und aus dem Review, nicht aus einem Lauf des Verifiers (siehe Grenzen).

## Läufe (Pflicht nach [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a))

Der Slice ändert Kotlin-Dateien außerhalb von `docs/`, `spec/`, `stempel/`, `.claude/` und `.harness/`; der Beleg der
drei Durchstich-Targets ist damit gefordert. Alle liefen seriell auf `0988f9a` im Arbeitsbaum, `docker ps -a` vorher und
nach jedem Lauf leer (Zahl der Container: 0).

| Nr. | Target | Exit | Dauer |
|---|---|---|---|
| 1 | `make durchstich` | 0 | 55 s |
| 2 | `make durchstich-keycloak` | 0 | 48 s |
| 3 | `make durchstich-keycloak` (zweiter Lauf) | 0 | 44 s |
| 4 | `make durchstich-ganzer-weg` | 0 | 37 s |
| 5 | `make gates` | 0 | 48 s |

Die Gradle-Aufgaben `durchstichTest`, `keycloakTest` und `ganzerWegTest` liefen jeweils (kein `UP-TO-DATE`). Der Bezug
des Reviews (F-10, Läufe des Bauers vor dem Rebase) ist damit durch eigene Läufe auf dem verifizierten Stand ersetzt.

## Review-Befunde: Ausgang je Befund

| Befund | Ausgang | Beleg |
|---|---|---|
| F-1 (DoD sagt mehr als der Träger trägt) | in DoD und Plan eingearbeitet; Träger in der Roadmap | DoD (1) nennt das Benannte; Roadmap Zeile `wave-003-persistenz` (Belegung der Zugangsdaten je Mandant) und `wave-005-iam` (Bindung an die Gegenstelle); `CO-002` bleibt `Aktiv`, Rest in der Closure, siehe V-4 |
| F-2 („vor jedem Aufruf“) | DoD angeglichen | DoD (2): „(der Vorab-Abgleich liest zuvor)“ |
| F-3 (Giftauftrag bricht den Worker) | gebaut, Fall in beiden Reihenfolgen | `releaseUnbound`, `ProvisioningWorker.lastFailure`; V6, V7, V16 rot |
| F-4 (Wächter-Rand der Weiterleitung) | gebaut | `redirectReason` liest die Autorität im Text; Fälle Unterstrich, IDN, `\@`, Port ohne Zahl, IPv6 |
| F-5 (tragende Stellen ohne Fall) | Fälle ergänzt | selber Server mit Code, Standardport, ohne Autorität, ohne `Location`; Tabelle N7 bis N17 in §3 |
| F-6 (Plan-Satz zur `targetId`) | Plan berichtigt | §3 „Die Bindung ist die Liste der Komposition. `SPEC-453` Nr. 2 verlangt je Installation eine `targetId`“; Prüfung der Liste in der Roadmap bei `wave-005-iam` |
| F-7 (Default `secret`) | benannt, kein Code | §3 „Grenze der Komposition“ und KDoc von `Basiskomposition.keycloak`; keine Prüfung hält es (benannt) |
| F-10 (Pflichtlauf-Bezug) | durch diese Verifikation erledigt | Läufe 1 bis 5 |
| F-11 (`CO-002`) | bleibt `Aktiv`, Closure | `CO-002`: `Status: Aktiv`, Trigger 1 verlangt `slice-048` in `done/`; unverändert im Diff |
| R-30 von `CO-008` | im Code behoben (V9, V10 rot), Zeile noch ohne „aufgelöst“ | Zeile R-30 nennt als Folge-Slice `slice-048`; die Auflösung gehört zur Closure, siehe V-4 |
| F-8, F-9, F-12 (INFO) | F-12 behoben (§3 nennt `redirectReason`); F-8, F-9 ohne Aktion | Review: „keine Zusage hängt an ihnen allein“, Beleg nach `SPEC-170` |

## Befunde

### V-1. LOW — Datei-Tabelle in §3 nennt `ProvisioningWorker` nicht

- `pfad`: Plan §3, erste Zeile der Datei-Tabelle („`ProvisioningTargetBinding`, `DesiredStateRecorder`,
  `OrderProcessor`“); Diff: `ProvisioningWorker.kt` (neues `lastFailure`, Fang je Mandant)
- `befund`: Der Worker steht im Ansatz („`ProvisioningWorker` fängt die Ausnahme eines Mandanten“) und in den
  Mutationen (N2), nicht in der Tabelle der Dateien. Der Diff trägt ihn, Plan-vs-Code stimmt sonst: alle Zeilen der
  Tabelle haben eine Änderung (`harness/README.md`, `Grants.kt` für `UserGrants`, `KeycloakTarget.kt`,
  `Basiskomposition.kt`, Tests und `Mandanten.kt`), und keine Änderung liegt außerhalb des Plans.
- `verifizierbar`: ja (Diff gegen §3). Ohne Folge für das Verhalten.

### V-2. LOW — `KeycloakTargetVerbotTest` nennt „vor jedem Aufruf“, der Fall prüft `apply` allein

- `pfad`: `KeycloakTargetVerbotTest.kt` · Name „wird in apply vor jedem Aufruf abgewiesen“
- `befund`: Der Fall prüft `calls.isEmpty()` nach `apply`; die Suche des Vorab-Abgleichs steht im zweiten Fall. Der
  Name sagt „vor jedem Aufruf“, die DoD sagt es mit der Klammer richtig. Der Name ist enger als der Satz der DoD („in
  `apply`“) und deckt sich mit §3; es bleibt eine Lesehilfe, kein Verhaltensfehler. Der Fall eines Benutzers mit
  bekannter `externalId` und Namen `service-account-…` geht an `change` (kein Anlegen) und ist in §3 benannt. Die
  Spezifikation deckt es: Das Framework übergibt `externalId = match?.externalId`, nach einem 404 des Vorab-Abgleichs
  ohne Treffer also `null`, und `create` weist ab (`OrderProcessor` Zeile 203).
- `verifizierbar`: ja

### V-3. INFO — `CONNECTOR_RETRYABLE` steht in §3 und im Auftrag, kein Fall und kein Feld trägt ihn

- `pfad`: Plan §3 Ansatz („`CONNECTOR_RETRYABLE` (`SPEC-139`, „Temporär, ohne Zielwirkung“)“);
  `OrderStateMachine.readFailed`, Zweig `RETRYABLE`
- `befund`: Der Zweig setzt `RETRYABLE`, `readRetries`, `nextRunAt` und löst die Lease; er schreibt keinen
  `reasonCode`. Der Code `CONNECTOR_RETRYABLE` ist die Abbildung der Fehlerklasse nach `SPEC-139` und kein gespeichertes
  Feld des Auftrags; kein Fall prüft ihn, und keiner kann es, solange der Auftrag ihn nicht trägt. Die DoD sagt allein
  `RETRYABLE`. Der Zustand, der Backoff und der Zähler sind je rot unter Mutation (V15, V16, `RETRIES_EXHAUSTED`).
  Zusätzlich fängt der Worker `RuntimeException`; ein `Error` (etwa Speichermangel) beendet den Lauf weiter, was dem
  Satz „fängt die Ausnahme eines Mandanten“ in §3 entspricht, nicht dem Wort „jede“.
- `verifizierbar`: ja. Keine erwartete Aktion.

### V-4. INFO — Closure-Punkte: `CO-002`, R-30, Zeile „Gegenstelle“

- `pfad`: `CO-002` („Verifikation (nach Auflösung)“, erstes Kästchen offen); `CO-008` Zeile R-30; Plan §6
- `befund`: Der Diff ändert beide Carveouts nicht. `CO-002` bleibt `Aktiv`, bis `slice-048` in `done/` liegt; die
  Zeile zu „Gegenstelle“ (Rest von V-3) hat Träger in der Roadmap, aber keinen Slice in `open/`: Folge-Slice oder
  Zeile im Carveout entscheidet der Planner in der Closure (§6, dritter Punkt). R-30 ist im Code behoben (V9, V10 rot)
  und trägt noch kein „aufgelöst“. Die Geltungs-Konfiguration von `CO-002` nennt Zeilen des Stands `d14d7a0`
  (`DesiredStateRecorder`, `OrderProcessor`, `Basiskomposition.keycloak`, `KeycloakTarget` `create` und
  `followRedirects`), die mit der Auflösung entfallen.
- `verifizierbar`: nein (Closure)

### V-5. INFO — Mutation V3 am `TargetRef` liefert einen roten Fall, die Tabelle nennt zwei

- `pfad`: Plan §3, Mutation M3 („2: `MandantenbindungTest` (zwei Mandanten), `BasiskompositionTest`“)
- `befund`: Im Lauf des Verifiers fiel allein `MandantenbindungTest` rot (V3, eigener Lauf nur an
  `open-iam-provisioning`); `BasiskompositionTest` liegt in `referenzanwendung` und lief nicht mit. Kein Widerspruch
  zur Tabelle, nur eine Lücke im Nachlauf des Verifiers (siehe Grenzen).
- `verifizierbar`: ja

## Grenzen

- Der Verifier hat 18 Mutationen gefahren, nicht alle der Tabelle (siehe oben). D1 und D2 (gegen Keycloak) sind
  nicht nachgefahren; der Beleg ist, dass `make durchstich-keycloak` auf dem Stand grün ist und der Fall „kein Benutzer
  in Keycloak“ dort vorliegt, nicht, dass er unter Mutation rot wird.
- Die Mutationen liefen mit der Standard-JDK und nur im Modul der Mutation, nicht in der Matrix und nicht in
  `referenzanwendung`.
- Der Lauf von `make gates` übernahm 28 von 30 Einheiten über Stempel und fuhr zwei als Stichprobe. Der Lauf schreibt
  den Nachweis des letzten grünen Laufs nach `.harness/state` (verlinkt auf den Hauptbaum); das ist die vorgesehene
  Wirkung des Targets, kein Eingriff in dessen Quellen.
- Ob Keycloak einen `username` mit Leerraum am Anfang beim Anlegen kürzt (F-9 des Reviews), ist nicht gemessen.
- Die Wahl von `SCOPE_VIOLATION` vor `TRANSPORT_NOT_SECURED` und der Ausgang `MAPPING_VIOLATION` für die Standard-Rolle
  sind Entscheidungen des Architect in §3; der Verifier hat sie nicht gegen die Spezifikation entschieden, nur gegen den
  Plan gehalten. Die Schärfung der Spezifikation trägt `slice-108`.
- Die Durchstich-Targets laufen mit dem Testserver und der Testinstanz dieses Repos; eine Aussage über eine andere
  Keycloak-Version ist daraus nicht abzuleiten (`SPEC-170`).


# Verifikationsbericht: slice-054 — 2026-12-02

**Rolle:** Verifier (Modul 11), Maschine w1. **Stand:** `cecc254` (Spitze von `main` mit slice-054, detached im
Arbeitsbaum `/Development/open-iam-verif-054`).

**Vorbehalt:** Der Verifier hat slice-054 weder gebaut (w3) noch reviewt (w2: [Review](2026-12-02-slice-054.md) und
[Nachschau](2026-12-02-slice-054-nachschau.md)). Keine Angabe des Implementers ist übernommen: Die Läufe von w3 (20 s,
38 s, 31 s) sind im Repo nicht belegt, die drei Durchstiche sind deshalb auf `cecc254` selbst gefahren. Die Nachschau
hat die Durchstiche nach den Korrekturen nicht erneut gefahren; das holt dieser Bericht nach. Der Verifier setzt keine
DoD-Kästchen und repariert nichts. Plan:
[slice-054](../plan/planning/done/slice-054-keycloak-ziel-vertrauensanker-deaktivieren-schreibbudget.md).

**Ergebnis:** DoD **teilweise bestätigt** — alle Liefer-Punkte, `make gates`, der Review und der Pflichtlauf der drei
Durchstiche nach [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)
Nr. 3 a) sind bestätigt; die vier Closure-Pflichten (Closure-Notiz, Register,
Ausgang der Risiken, Paarungen) sind noch nicht geschrieben und gehören dem Planner nach dieser Verifikation.

Befunde: HIGH 0 · MEDIUM 0 · LOW 2 · INFO 5.

## DoD je Punkt (§2 des Plans)

| Nr. | Behauptung (Kurzform) | Beleg (eigener Lauf oder eigene Lesung) | bestätigt |
|---|---|---|---|
| 1 | Nach Abweisung `apply` allein mit Entzügen; Deaktivieren ohne Rollenentzug gesendet | Code `Revocations`, `OrderProcessor`; Mutationen A1 bis A7 je rot | ja |
| 2 | Vertrauensanker statt `SSLContext`; Trust-Manager `PKIX` prüft Kette und Namen | `KeycloakTarget`; Mutationen B1 bis B5, C1 bis C5 | ja |
| 3 | Zeitgrenzen konfigurierbar; Budget und Connector gleiche Werte; Lease verlängert; Gruppe 500 | Mutationen D1 bis D12 je rot; Rest: V-1, V-2 | ja, mit V-1, V-2 |
| 4 | `make gates` grün | Exit 0, 37 s auf `cecc254`, `d-check` 542 Dateien 0 Befunde, `solid-check` 0 FAIL | ja |
| 5 | Review durchgeführt, Report liegt vor | zwei Berichte unter `docs/reviews/` (Ausgang der Befunde unten) | ja |
| 6 | Doku-Update, falls Vertrag berührt | Suche in `docs/`, `harness/`, `README.md`: keine Aussage zu `SSLContext`, `WRITE_BUDGET`, `GROUP_SIZE` | ja (entfällt) |
| 7 | Closure-Notiz mit Lerneintrag | §7 des Plans: „offen bis zur Closure“ | nein, offen |
| 8 | Beobachtungs-Register fortgeschrieben | `observations/BEO-ALL/zugesagte-grenze-als-verstellbarer-default/evidence/` ohne `slice-054.md` | nein, offen |
| 9 | Jedes Risiko aus §6 trägt einen Ausgang | §6 trägt ein Risiko, §7 „Risiken aus §6: offen“ | nein, offen |
| 10 | Drei Paarungen getragen | Kästchen leer; [CO-006](../plan/carveouts/done/CO-006-keycloak-ziel-vertrauensanker-deaktivieren-schreibbudget.md) Status „Aktiv“, R-10 und R-10b in [CO-008](../plan/carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) auf slice-054 | nein, offen |

Nr. 7 bis 10 sind Schritte des Planners nach der Verifikation (`.claude/commands/implement-slice.md` Schritt 24); sie
sind weder ein Befund gegen den Code noch erfüllt.

### Lieferpunkte gegen den Code (Auftrag Nr. 1)

| Zusage | Stelle | Prüfender Fall | Ergebnis |
|---|---|---|---|
| Zielvorgabe allein der Entzüge, `state` nur `DISABLED` oder `DELETED`, kein `container` | `Revocations.goal` | `RevocationsTest`, `ProvisioningTest` (Fälle 1 a bis d) | ja |
| Kein Entzug steht aus: kein Aufruf, `PRIVILEGE_EXCEEDED` | `OrderProcessor` · `Revocations.pending` | `steht neben einer verbotenen Zuordnung kein Entzug aus …` | ja (A6 rot) |
| Deaktivieren zuerst, dann Entzug, dann Zuordnung | `KeycloakTarget.change` | `bei DISABLED deaktiviert der Connector zuerst …` | ja (B1 rot) |
| Jede dauerhafte Abweisung nach SPEC-135 hält das andere nicht auf (403, 400); 401 und TLS nicht | `refusable`, `NOT_REJECTIONS` | Fälle 2 f bis i | ja (B2 bis B5 rot) |
| Vertrauensanker; Kette und Servername; kein Konstruktor nimmt Kontext oder Trust-Manager | `tls`, `endpointIdentificationAlgorithm` | Fälle 2 a, b, c, e | ja (C1 bis C5 rot) |
| Schreibbudget = Summe der Zeitgrenzen der Bindung; keine feste Kopie | `OrderProcessor.beforeWrite`, `TargetTimeouts` | `ProvisioningTest` Fälle 3 c | ja (D4 bis D6 rot) |
| Zeitgrenze des Connectors an Token, Schreibaufruf und Verbindungsaufbau | `KeycloakTarget` | Fälle 3 a, b | ja (D1 bis D3 rot) |
| Lease je Schreibzusage verlängert, Verlust stoppt | `OrderStateMachine.renewed` | Fälle 3 d | ja (D7, D8 rot) |
| Gruppengröße 500 (Konstante und Default) | `OrderProcessor` | Fall 3 e | ja (D9, D10 rot) |
| Bindung `keycloak` trägt dieselbe Instanz `TargetTimeouts` wie der Connector | `Basiskomposition.keycloak` | `BasiskompositionTest` | ja (D11 rot) |
| Pflichtfeld `timeouts` der Bindung | `ProvisioningTargetBinding` | kein Fall, allein der Compiler | nur Form, V-1 (D13 grün) |

Feste Kopien: `rg` nach `ofSeconds`, `35`, `WRITE_BUDGET` in `KeycloakTarget.kt`, `OrderStateMachine.kt`,
`OrderProcessor.kt` findet allein `LEASE` (300 s, `SPEC-164`, benannt in §3 Nr. 4) und die Obergrenze des
`Retry-After`; `TargetTimeouts` trägt die Voreinstellungen 5 s und 30 s an einer Stelle.

## Plan §3 gegen den Diff (Auftrag Nr. 2)

Basis `5be7115` (Stand, gegen den §3 misst) bis `cecc254`, begrenzt auf die Commits von slice-054 (`fcd2854`,
`ed4fe1e`, `222cd4b`, `b4a4473`, `a8ed2e9`, `b73961f`, Stempel `d1e97e1`, `684b357`, `cecc254`).
Der Diff `5be7115..cecc254`
enthält daneben Arbeit anderer Slices (slice-066, slice-082, a-check-Pin); sie gehört nicht zu diesem Abgleich.

| Datei laut §3 | im Diff | Art |
|---|---|---|
| `Provisioning.kt` (`TargetTimeouts`) | ja | update |
| `Revocations.kt`, `RevocationsTest.kt` | ja | neu |
| `OrderProcessor.kt`, `OrderStateMachine.kt`, `DesiredStateRecorder.kt` | ja | update |
| `KeycloakTarget.kt`, `KeycloakTargetTest.kt` | ja | update |
| `ProvisioningTest.kt`, `Doubles.kt` | ja | update |
| `Basiskomposition.kt`, `KeycloakDurchstichTest.kt`, `GanzerWegTest.kt`, `ProzessTest.kt` | ja | update |
| `BasiskompositionTest.kt` | ja | neu |

Abweichung in beide Richtungen: keine. Keine Code-Datei im Diff von slice-054, die §3 nicht nennt; keine Zeile in §3
ohne Diff. Zusätzlich liegen Stempel unter `stempel/` (vom Lauf geschrieben, `make stempel-check` grün).
`NeuberechnungTest`
steht im Gesamtdiff, stammt aber von `a668ba4` (slice-066).

## Entscheidungs-Konformität (Auftrag Nr. 3)

| Bezug | Status | Befund |
|---|---|---|
| [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) (Bezug im Kopf des Plans) | Proposed | bindet nicht; der Slice stützt sich auf die Spezifikation, kein Satz hängt an der ADR (V-4) |
| [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) | Accepted | Pflichtlauf der drei Durchstiche: ausgeführt, Exit 0, siehe unten |
| [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) (Stempel) | Accepted | `make stempel-check` grün; kein Stempel von Hand (Arbeitsbaum vor und nach `make gates` sauber) |
| [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p), Boundary „abgewiesener Entzug“ | Lastenheft | gedeckt durch Fälle 1 c, 2 f, 2 g, 2 h |
| [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) Negative „ohne Transportabsicherung nicht aufgebaut“ | Lastenheft | gedeckt durch 2 a, 2 b, C1, C2 |

## Ausgang der Befunde beider Reviews (Auftrag Nr. 4)

| Befund | Klasse | Ausgang | Beleg |
|---|---|---|---|
| F-1 | HIGH | geschlossen im Code | B1, B4 rot; `a8ed2e9` |
| F-2 | MEDIUM | Träger R-34 in [CO-008](../plan/carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md), Folge-Slice [slice-083](../plan/planning/in-progress/slice-083-rueckrufpruefung-des-keycloak-ziels.md) | Zeile R-34 und Datei in `open/` gelesen |
| F-3 | MEDIUM | Fall | A6 rot |
| F-4 | MEDIUM | Fall | D2 rot |
| F-5 | MEDIUM | Fall | D9, D10 rot |
| F-6 | MEDIUM | Fall für `Basiskomposition.keycloak`; Rest N-3 | D11 rot, D13 grün (V-1) |
| F-7 | LOW | Fall, Felder einzeln genannt | `RevocationsTest` (Feldzahl) |
| F-8 bis F-12 | INFO | benannt in §3 Nr. 12 bis 16 | gelesen |
| N-1 | MEDIUM | Ursache im Testserver behoben (§3 Nr. 16) | 10 Läufe ohne Hänger, V-2 |
| N-2 | MEDIUM | Code und Fall (§3 Nr. 17) | B2, B3 rot |
| N-3 | INFO | benannt (§3 Nr. 18) | V-1 |

## Risiken aus §6 (Auftrag Nr. 5)

§6 führt genau ein Risiko: „Eine zugesagte Grenze bleibt als verstellbarer Default stehen“
(`BEO-ALL/zugesagte-grenze-als-verstellbarer-default`). Ausgang: **noch keiner** (§7 „offen bis zur Closure“). Der
Befund aus dem Lauf spricht für „eingetreten“: Der Default `TargetTimeouts()` am Connector und der Pflichtparameter der
Bindung bleiben (Mutation D13 überlebt); Gruppengröße und Budget sind unter Mutation rot. Den Ausgang setzt der Planner.

## Mutationsproben (Auftrag Nr. 6)

Eine Wegwerfkopie (Klon auf `cecc254`) unter dem Scratchpad, je Mutation `make test`, danach `git checkout -- .`; der
Arbeitsbaum ist nicht angefasst. Die Einheiten mit geänderten Eingängen fahren, weil ihr Stempel nicht mehr passt.
Grundlauf der Kopie: Exit 0, 42 s, 26 von 28 Einheiten übernommen.

| Nr. | Mutation | Prüfender Test (JDK 21 und 25) | rot |
|---|---|---|---|
| A1 | `Revocations.goal`: `state` unverändert (ACTIVE bleibt) | `ProvisioningTest` entzieht allein; `RevocationsTest` (2) | ja |
| A2 | `goal`: `assignments` ungefiltert | `ProvisioningTest` (4), `RevocationsTest` | ja |
| A3 | `goal`: `state = null` | `ProvisioningTest` (2), `RevocationsTest` (2) | ja |
| A4 | `goal`: `DELETED` ohne `allowDelete` | `RevocationsTest` DELETED allein | ja |
| A5 | `pending`: allein `REVOKE` | `ProvisioningTest` Deaktivieren ohne Rollenentzug; `RevocationsTest` | ja |
| A6 | `OrderProcessor`: Prüfung `pending` entfernt | `steht … kein Entzug aus, endet der Auftrag ohne Aufruf` | ja |
| A7 | `OrderProcessor`: nach Abweisung volle Vorgabe | `ProvisioningTest` (4) | ja |
| B1 | Connector: Deaktivieren hinter den Entzug | `bei DISABLED deaktiviert … zuerst`; `ohne Anmeldung …` | ja |
| B2 | allein 403 gilt als Abweisung | `jede dauerhafte Abweisung … hier 400` | ja |
| B3 | auch 401 und TLS gelten als Abweisung | `ohne Anmeldung ist das Deaktivieren nicht abgewiesen …` | ja |
| B4 | Abweisung bricht sofort ab | Fälle 400 und 403 beim Deaktivieren | ja |
| B5 | gesammelte Abweisung verschluckt | drei Fälle (400, 403 Deaktivieren, 403 Entzug) | ja |
| C1 | Trust-Manager nimmt alles an | Fremder Anker, anderer Servername, Plattform-Anker, Eigenschaft der JDK | ja |
| C2 | Kennung `HTTPS` entfernt | `die Eigenschaft der JDK gegen die Prüfung des Servernamens …` | ja |
| C3 | Anker der Plattform statt der übergebenen | sechs Fälle (alle über TLS) | ja |
| C4 | Konstruktor mit `SSLContext` mitten in der Liste | Übersetzungsfehler im Test (nicht gewertet) | — |
| C4b | Konstruktor mit `SSLContext` als letzter Parameter | `die Zertifikatsprüfung ist nicht einstellbar …` | ja |
| C5 | Konstruktor mit `TrustManager` | derselbe Fall | ja |
| D1 | `connectTimeout` fest 5 s | `die Zeitgrenze des Verbindungsaufbaus …` | ja |
| D2 | Zeitgrenze des Schreibaufrufs fest 30 s | `die Zeitgrenze des Schreibaufrufs …` | ja |
| D3 | Zeitgrenze des Token-Aufrufs fest 30 s | `die Zeitgrenze je Aufruf … auch beim Token` | ja |
| D4 | Schreibbudget fest 35 s | `das Schreibbudget ist die Summe …` | ja |
| D5 | Schreibbudget allein `request` | `mit einem Rest unter der Summe …`; `ohne Rest der Lease …` | ja |
| D6 | `writeBudget` allein `request` | `die Zeitgrenzen eines Ziels sind …`; `mit einem Rest unter …` | ja |
| D7 | Lease nicht verlängert | `die Lease wird mit jedem Schreiben verlängert …` | ja |
| D8 | gescheiterter Compare-and-Set der Verlängerung ignoriert | `ein Versuch, dessen Lease ein anderer Worker …` | ja |
| D9 | Default `groupSize` 1000 | `ein Aufruf bearbeitet eine Gruppe von höchstens … 500` | ja |
| D10 | Konstante 50 statt 500 | derselbe Fall | ja |
| D11 | Bindung `keycloak` mit eigener `TargetTimeouts()` | `BasiskompositionTest` | ja |
| D12 | Prüfung „Dauer größer null“ entfernt | `die Zeitgrenzen eines Ziels sind … ohne Dauer wird abgewiesen` | ja |
| D13 | `timeouts` der Bindung mit Voreinstellung | keiner; `make test` Exit 0 | **nein** |

Je Wächter drei oder mehr: Entzug allein A1 bis A7, Reihenfolge und Abweisung B1 bis B5, Vertrauensanker C1 bis C5,
Zeitgrenzen D1 bis D3, Budget D4 bis D6, Lease D7, D8, Gruppe D9, D10, Kopplung D11, D13. Lease (D7, D8) und Gruppe (D9,
D10) tragen je zwei, weil die Zusage je zwei Stellen hat (Verlängerung und Verlust; Konstante und Default); die
Kopplung trägt D11 und D13, D13 überlebt (V-1). Die Reviewer haben M8, M10, M12, M13 nicht mehr ausgeführt; sie sind
hier als A6, D2, D9, D11 erneut rot.

## N-1: Test-Hänger der `KeycloakTargetTest` (Auftrag Nr. 7)

Aufruf: `make test STICHPROBE=test-open-iam-connector-keycloak-jdk21,test-open-iam-connector-keycloak-jdk25` in der
Kopie, kein `make gates`. Die Stichprobe erzwingt das Fahren trotz Stempel.

| Lauf | Last | Exit | Dauer | Tests je JDK | Fehler | langsamster Fall |
|---|---|---|---|---|---|---|
| 1 bis 10 | keine | 0 | 26 bis 34 s | 24 | 0 | 1,43 bis 1,87 s (Fall im eigenen Prozess) |
| L1, L2 | 24 Busy-Threads auf 8 Kernen | 0 | 80 s, 86 s | 24 | 0 | 4,7 s, 5,1 s |
| L3 | Last endet nach 200 s | 0 | 50 s | 24 | 0 | 1,5 s |

Kein Stocken von 30 s, kein Rot in 13 Läufen.
Der vierte Lauf unter Last ist durch meinen eigenen `pkill` abgebrochen und
nicht gewertet. Die Nachschau fand das Stocken in 4 von 14 Suite-Läufen unter Last;
zwei volle Lastläufe von mir sind eine
kleinere Stichprobe, das Fehlen des Hängers belegt die Behebung nicht statistisch (V-2).

## Läufe (Auftrag Nr. 8, ADR-0071 Nr. 3 a)) auf `cecc254`

Der Diff von slice-054 ändert Kotlin-Dateien außerhalb von `docs/`, `spec/`, `stempel/`, `.claude/`, `.harness/`; der
Pflichtlauf gilt. Seriell nacheinander im Arbeitsbaum, Docker erreichbar, Images lokal, kein `make build-fetch` nötig.

| Befehl | Exit | Dauer | Ergebnis |
|---|---|---|---|
| `make durchstich` | 0 | 48 s | `DurchstichTest` 7, `NeuberechnungTest` 11, `ProvisionierungsspeicherTest` 3, `ProzessTest` 11, 0 Fehler |
| `make durchstich-keycloak` | 0 | 47 s | `KeycloakDurchstichTest` 5, 0 Fehler |
| `make durchstich-ganzer-weg` | 0 | 36 s | `GanzerWegTest` 1, 0 Fehler |
| `make gates` | 0 | 37 s | `d-check` 542 Dateien 0 Befunde; 26 von 28 Einheiten übernommen; `solid-check` 8 Befunde, 0 FAIL |
| `make docs-check-host` (mit diesem Bericht) | 0 | | 543 Dateien, 0 Befunde |

HEAD blieb `cecc254`, der Arbeitsbaum nach allen Läufen sauber; `make gates` schrieb keinen Stempel um und legte den
Nachweis für `cecc254` an (`.harness/state/gates-passed.head`, im Hauptbaum verlinkt).

## Befunde

| ID | Klasse | Befund | Beleg |
|---|---|---|---|
| V-1 | LOW | Das Pflichtfeld `timeouts` der Bindung hält kein Fall: Mit Voreinstellung an `ProvisioningTargetBinding` bleibt `make test` grün (D13); nur `Basiskomposition.keycloak` ist durch `BasiskompositionTest` gedeckt. Eine andere Bindung kann unbemerkt auf `TargetTimeouts()` fallen, während ihr Connector andere Grenzen trägt. Deckt sich mit N-3, benannt in §3 Nr. 3 und 18; Ausgang des Risikos in §6 steht aus. | Mutation D13 |
| V-2 | LOW | Das Fehlen des Hängers (N-1) ist belegt für 10 Läufe ohne und 3 Läufe mit Last; die Nachschau sah ihn nur unter Last (4 von 14). Der Beleg bestätigt das Verhalten auf `cecc254`, er schließt ein seltenes Stocken nicht aus. | Läufe L1 bis L3 |
| V-3 | INFO | DoD Nr. 3 sagt „konfigurierbar (`SPEC-127` Nr. 1)“. Geliefert ist ein Parameter von `KeycloakTarget` und der Bindung, kein Schlüssel einer Konfiguration und keine Abweisung nach `SPEC-127` Nr. 1; §3 Nr. 3 sagt das offen. | Code, §3 Nr. 3 |
| V-4 | INFO | Der Kopf des Plans nennt [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) (Proposed) als Bezug; nur Accepted-ADRs binden, der Slice stützt sich auf `SPEC-*`. Kein Verstoß. | ADR-Kopf |
| V-5 | INFO | Die Ausnahme `AUS-005` deckt `OrderProcessor.Attempt.run` (Komplexität 24 gegen 15) als Bestand; sie ist je Datei ohne Obergrenze des Werts. Der Wert ist gegenüber dem ersten Review unverändert 24. | `detekt.xml` |
| V-6 | INFO | [CO-008](../plan/carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-34 nennt `KeycloakTarget.kt` Z. 384 bis 386 nach Stand `684b357`; auf `cecc254` steht `tls` auf Z. 390 bis 393. Der Stand ist deklariert, das Feld driftet. | `git show 684b357:…` |
| V-7 | INFO | Die Sensor-Belege des Implementers (Läufe 20 s, 38 s, 31 s) stehen nicht im Repo; erst dieser Bericht belegt die drei Durchstiche auf dem Stand nach den Korrekturen `a8ed2e9` und `b73961f`. | Review, dieser Bericht |

## Grenzen

- Der Rückrufstatus (R-34, `slice-083`) ist bewusst nicht geprüft;
  der Connector nimmt ein zurückgerufenes Zertifikat an.
- Ein Konto, das Keycloak tatsächlich deaktiviert, belegt der Durchstich nicht: Kein Sollzustand des Wegs verlangt
  `DISABLED` oder `DELETED` (§3 Nr. 5); den Entzug allein belegen Testdouble und Connector-Fälle.
- Die Mutationen laufen gegen `make test` (Einheiten), nicht gegen die Durchstiche;
  die Durchstiche sind einmal je Target
  gefahren, nicht wiederholt.
- Ein Lauf nach `make build-fetch` war nicht nötig; ob ein Rechner ohne die abgelegten Werkzeuge den Lauf bestünde, ist
  nicht geprüft. Die Maschine w1 trägt Docker und Netz.
- Die Closure-Pflichten Nr. 7 bis 10 sind nicht beurteilt, nur als offen festgestellt.

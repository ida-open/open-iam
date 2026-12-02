# Verifikation slice-065: Keycloak-Ziel führt alle Arten der Zuordnung — 2026-12-02

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§3, §6) und die
Zusagen der Spec-Stellen, nicht gegen den Diff; den hat das Review getan.

**Vorbehalt:** Verifier ist die Maschine w1. Gebaut hat slice-065 die Maschine w3, reviewt hat w2
([Review](2026-12-02-slice-065.md); die Nachschau `2026-12-02-slice-065-nachschau.md` liegt erst auf `f7cea7e`, nach dem
verifizierten Stand, und ist aus `git show` gelesen). w1 hat weder gebaut noch reviewt. Eine Implementer-Datei liegt
nicht vor; die Behauptung sind die DoD, die Commit-Folge und die beiden Berichte. Keine Aussage der Berichte ist
übernommen, ohne dass ein eigener Lauf sie trägt.

**Stand:** `e1cc3cb` (Arbeitsbaum `/Development/open-iam-verif-065`, detached, sauber). Slice-Commits seit `97612fa`:
`1841c9f` Plan, `d8189cf` Code, `697cc5d` Spec, `7f9a969` Review, `d2378e0` Befunde, `e1cc3cb` Spec. Der
Anspruchs-Commit auf dem Hauptzweig ist `0d7c01c` (reiner Move nach `in-progress/`). Die Rebase-Vorgänger
(`678d2d6`, `511ff23`, `50a5ef4`) liegen nicht auf dem Hauptzweig und tragen keinen Beleg.

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-02 · Rechner open-iam-w1.

**Ergebnis:** Die drei Liefer-Punkte der DoD sind auf `e1cc3cb` bestätigt (28 von 29 Mutationen rot, die übrige
siehe V-1), die drei Durchstich-Targets und `make gates` enden mit Exit 0; vier Closure-Zeilen der DoD
stehen noch aus, ein MEDIUM (V-1, Gruppenpfad ohne Fall) und zwei LOW sind offen, kein HIGH.

## DoD Zeile für Zeile

Bezüge: [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel). Mutationen M-Nr. stehen unten.

| Nr. | Behauptung (§2) | Beleg (selbst gefahren) | bestätigt |
|---|---|---|---|
| 1 | Lesen und Differenz führen `CLIENT_ROLE` und `GROUP` wie `REALM_ROLE`; die Art wird verglichen; Fall je Art, rot unter Mutation | `Grants.kt` `key()` ist `(Art, Client, Name)`, Gruppenpfad ohne `lowercase`; 21 Fälle in `KeycloakTargetKindsTest` (je Art Lesen, Zuordnung, Entzug, Art gleichen Namens, Client gleichen Rollennamens); M-01, M-02, M-04 bis M-08 rot | ja |
| 2 | Zuordnung und Entzug je Art geschrieben und zurückgelesen; `VERIFIED` erst nach dem Zurücklesen; Fall: Entzug einer `CLIENT_ROLE` | `OrderProcessor.verify` setzt `VERIFIED` allein bei `differences.isEmpty()` eines frischen Lesens; Fälle `der Entzug einer Client-Rolle …` (Connector) und `… deren Recht danach im Ziel fehlt, ist verifiziert` (`ProvisioningTest`); M-09, M-10 rot; `acceptWithoutEffect`-Fall endet `RECONCILING` | ja |
| 3a | Art, die das Ziel nicht kennt, Client-Rolle ohne Client, Gruppe ohne absoluten Pfad enden nie `VERIFIED` | `known()` und `plan()`: `MAPPING_VIOLATION` bzw. `TARGET_DEFINITION_MISSING` nach den Entzügen; Fälle `eine Art, die das Ziel nicht kennt …`, `… ohne Client und eine Gruppe ohne Pfad …`; M-11 bis M-15 rot | ja |
| 3b | Rechtegrenze in `OrderProcessor` vergleicht die Art | `filter { it !in positiveList }` ist `TargetGrant`-Gleichheit (Art, Name, Client); Fälle andere Art, anderer Client; M-16 bis M-18 rot | ja |
| 3c | `SPEC-137` Nr. 11 c) im Code wie die Spec: (1) Grund, (2) Entzug nach Fehler, Schreibbudget, 429, (3) Ergebnis, (4) Wiederholung | siehe Tabelle Spec gegen Code; M-19 bis M-29 rot | ja |
| 3d | `make durchstich-keycloak` mit Client-Rolle und Gruppe grün | Exit 0, 45 s; `keycloakTest` 6 Fälle, 0 übersprungen; `KeycloakDurchstichTest` ordnet `reader` von `reports-app` und `/berichte` zu und entzieht | ja |
| 4 | `make gates` grün | Exit 0, 46 s, `solid-check` 0 FAIL, `architecture-check` 0 Befunde, `stempel-check` grün | ja |
| 5 | Review durchgeführt, Report liegt vor | Report und Nachschau von w2 (nicht Bauer w3); Verdikt der Nachschau „annehmbar“ deckt sich mit den eigenen Läufen | ja |
| 6 | Doku-Update, falls Vertrag berührt | `harness/README.md` Zeile `make durchstich-keycloak` nennt Realm-Rolle, Client-Rolle, Gruppe, ohne Zahl; Spec und `CO-002` nachgezogen; `make docs-check-host` siehe Läufe | ja |
| 7 | Closure-Notiz mit Lerneintrag | §7 steht auf „offen bis zur Closure“ | nein, steht aus |
| 8 | Beobachtungs-Register fortgeschrieben | kein Eintrag zu slice-065 unter `docs/plan/planning/observations/` | nein, steht aus |
| 9 | Jedes Risiko aus §6 trägt einen Ausgang | beide Zeilen nennen „Ausgang: bei Closure“; die zweite trägt „weiter offen, Träger `slice-058`“, die erste keinen Ausgang | nein, steht aus |
| 10 | Die drei Paarungen sind getragen | Closure-Pflicht der Welle; nichts zu prüfen vor der Closure | nein, steht aus |

Zu 9: Für das Register-Risiko `tragende-stelle-ohne-fall` zeigt dieser Lauf einen dritten Fall (V-1); der Ausgang
„eingetreten“ gehört in §7 der Closure, nicht in diesen Bericht.

## Spec gegen Code (`SPEC-137` Nr. 11 c), `SPEC-220` Nr. 5 und Nr. 10, `SPEC-135`)

| Zusage der Spec | Stelle im Code | Beleg | bestätigt |
|---|---|---|---|
| (1) Grund: erste Abweisung; nie der Grund eines anderen Teils, solange ein Entzug aussteht | `Collected.outcome`, `OrderProcessor.verify` (`mismatch` statt `privilegeExceeded`) | Fälle in `ProvisioningTest`; M-24, M-27, M-28 rot | ja |
| (1) Lesen nach den Entzügen dauerhaft gescheitert: dessen `reasonCode` | `verify`: `PERMANENT` führt zu `readFailed` | Fall `scheitert das Lesen nach dem Entzug dauerhaft …`; M-26 rot | ja |
| (2) Entzüge nach vorübergehendem oder unbekanntem Ausgang im selben `apply` | `change`: `failures.attempt` je Entzug und beim Deaktivieren | M-23, M-25 rot | ja |
| (2) Jeder Aufruf über `beforeWrite`, `STOP` endet `STOPPED` | `change`, `grow` | Fall `… nur, wenn beforeWrite es zulässt`; M-22 rot | ja |
| (2) 429 zählt vorübergehend, hält nicht an | `TEMPORARY` enthält `RETRYABLE` | Fall `bei 429 …`; M-20 rot | ja |
| (2) Ohne Verbindung oder Anmeldung bricht er ab (Nr. 11 d)) | `NOT_REJECTIONS`, Rethrow | Fall `ohne Anmeldung … kein Entzug folgt` | ja |
| (2) neue Rechte nie nach einem Fehler; Entzüge vor Zuordnungen | `grow` nach `failures.outcome() == null` | M-21 rot (8 Fälle) | ja |
| (3) Erster nicht dauerhafter Fehler, sonst erste Abweisung; Lesefehler gewinnt gegen frühere Abweisung | `Collected.outcome(read)` | Fall `eine Abweisung des Deaktivierens gilt nicht, wenn danach das Lesen …`; M-19 rot (der Fall aus F-1) | ja |
| (4) Wiederholung liest zuerst, sendet allein, was fehlt | `change` liest Benutzer und Zuordnungen neu | Fälle `… die Wiederholung wirkt nicht doppelt` (`writes` bleibt 2), `… holt die Wiederholung es nach` | ja |
| `SPEC-135`/`SPEC-220` Nr. 5 b), Nr. 10 b): unbekannte Art und fehlender Client erst nach den Entzügen | `GrantPlan.blocked`, `differences()` | Fälle `neben einer unbekannten Art …`, `fehlt ein Client, gehen die Entzüge …`; M-14, M-15 rot | ja |
| Spec-Commit ohne Verweis auf Slice, ADR, Welle, Commit | `git show 697cc5d e1cc3cb -- spec`, Muster `slice-`, `ADR-`, `wave-`, `N-M-` | kein Treffer in den hinzugefügten Zeilen, auch nicht in der Historie; Commit-Messages ohne `SPEC-`/`ARC-` | ja |

`SPEC-137` Nr. 11 c) (2) enthält einen unlesbaren Halbsatz („… statt auf den nächsten Versuch zu warten, wo das Ziel
dafür getrennte Aufrufe oder Transaktionen kennt, mit ihnen“); das Review führt ihn als N-2 (LOW), eigene Lesung
bestätigt ihn. Er ändert nichts am Code.

## Review-Befunde: Ausgang je HIGH und MEDIUM

| Befund | Ausgang | Beleg | Ausgang vorhanden |
|---|---|---|---|
| F-1 HIGH | Code und Fall | `KeycloakTarget.change`: `failures.outcome(failure)`; Fall in `KeycloakTargetKindsTest`; M-19 und M-24 rot | ja |
| F-2 MEDIUM | Fall | Fall `scheitert ein Entzug, gehen die nach ihm sortierten dennoch raus …`; M-23 rot | ja |
| F-3 MEDIUM | Fall | Fall `eine Realm-Rolle und eine Gruppe mit demselben Namen sind verschieden`; M-01 rot | ja |
| F-4 MEDIUM | Carveout, Plan §3 und §6, Träger-Slice | [CO-002](../plan/carveouts/CO-002-keycloak-ziel-ohne-mandantenbindung-und-verbote.md) Zeile `view-clients`, Trigger und Verifikation; `slice-058` liegt in `open/` | ja |
| F-5 MEDIUM | Spec und Fall | `TEMPORARY` enthält `RETRYABLE`; Spec ohne Halt bei 429; M-20 rot | ja |
| F-6 MEDIUM (Nachschau: LOW) | Spec zielneutral gefasst; Rest als N-2 | Halbsatz unlesbar, kein Fall für JDBC, kein Träger mit Kennung | teilweise (V-3) |
| F-7 MEDIUM | Spec abgestimmt | `SPEC-135`, `SPEC-220` Nr. 5 b) und Nr. 10 b) im Diff `e1cc3cb`; Code und Fall wie die Spec | ja |
| F-8 MEDIUM | Pflichtfälle in der Spec | `TGT-CT-14`, `PROV-E2E-022`, Formel in `PROV-E2E-019`; im Code trägt sie kein Fall mit Kennung (V-3) | ja (Spec), Code siehe V-3 |

F-9 (LOW): KDoc von `readFailed` nennt `ACCEPTED` (Diff `OrderStateMachine.kt`), gelesen.

## Plan §3 gegen den Diff

Basis `97612fa` bis `e1cc3cb`, 25 Dateien. Aufgeführt und im Diff:
`Grants.kt`, `KeycloakTarget.kt`, `OrderProcessor.kt`,
`Doubles.kt`, `ProvisioningTest.kt`, `RevocationsTest.kt`, `KeycloakTargetTest.kt`, `Basiskomposition.kt`,
`realm-openiam-ziel.json`, `KeycloakDurchstichTest.kt`, `spec/specification.md`, `harness/README.md`. Im Diff, nicht in
der Tabelle: `KeycloakTargetKindsTest.kt`, `TargetTestBase.kt`, `TestTls.kt` (Aufteilung des Tests),
`OrderStateMachine.kt`
(KDoc), `CO-002`, und in der Spec außer `SPEC-137` auch `SPEC-135`, `SPEC-220`, `TGT-CT-14`, `PROV-E2E-019`,
`PROV-E2E-022`; „Berührte Spec-Stellen“ nennt `SPEC-135` und die Szenario-Abschnitte nicht. Generiert
([ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md)): sechs
Stempel. Nicht im Diff und nicht erwartet: ADRs, `.a-check.yml`, Gradle-Prüfsummen, `tools/`. (V-2)

## ADR-Konformität (nur `Accepted`)

| ADR | Prüfung | Ergebnis |
|---|---|---|
| [ADR-0001](../plan/adr/0001-hexagonale-kotlin-module.md), [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md), [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) | `make architecture-check` und `make solid-check` im Gate-Lauf | 0 Befunde, 0 FAIL; kein `@Suppress`, kein `noqa` im Diff; keine Konfiguration geändert |
| [ADR-0063](../plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) | Pins, Prüfsummen | keine Datei unter `gradle/`, `tools/`, `d-check.mk` im Diff; kein neues Werkzeug |
| [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) | Stempel nur von `make test` | `stempel-check` grün; nach meinen Läufen `git status` ohne Änderung |
| [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) | drei Durchstich-Targets | alle Exit 0 auf `e1cc3cb` |
| Alle `docs/plan/adr/*` | Diff | keine ADR geändert (`AGENTS.md` §3.5) |

Die Zeile `view-clients` in der Testinstanz widerspricht `SPEC-212`; sie steht als befristete Ausnahme in `CO-002`,
nicht als Lockerung (`AGENTS.md` §3.6).

## Risiken §6

| Risiko | Ausgang | Stand |
|---|---|---|
| `tragende-stelle-ohne-fall` | „bei Closure“, keiner geschrieben | Eingetreten: F-2, F-3 (geschlossen) und V-1 (offen). Der Ausgang gehört in §7. |
| `view-clients` über der Pflichteinrichtung | „weiter offen, Träger `slice-058`“ | Träger vorhanden (`open/`), `CO-002` trägt die Zeile; Ausgang trägt genau einen Wert. |

## Mutationen

Wegwerfkopie `…/scratchpad/v065` (`git archive e1cc3cb`), je eine Mutation, danach zurückgesetzt, je
`bash tools/repo/gradle.sh test` (die geänderten Einheiten fahren, Stempel passen nicht). Die Spalte nennt die Zahl
roter Fälle (je Fall einmal gezählt, beide JDKs zusammen).

| M | Mutation | rot | Fälle (Auswahl) |
|---|---|---|---|
| 01 | Art aus dem Schlüssel (Realm-Rolle `/team/a` gegen Gruppe `/team/a`) | ja | 1: `eine Realm-Rolle und eine Gruppe mit demselben Namen …` |
| 02 | Client aus dem Schlüssel | ja | 2 |
| 03 | Gruppenpfad ohne Beachtung der Schreibweise | **nein** | 0 (V-1) |
| 04 | Entzug der Gruppen durch leere Liste | ja | 8 |
| 05 | Zuordnung der Gruppen entfällt | ja | 2 |
| 06 | Entzug der Client-Rolle am Realm-Pfad | ja | 3 |
| 07 | Gruppen des Benutzers nicht gelesen | ja | 13 |
| 08 | Client-Rollen nicht gelesen | ja | 6 |
| 09 | `VERIFIED` vor dem Zurücklesen | ja | 11 (`ProvisioningTest`) |
| 10 | Differenz des Zurücklesens ignoriert | ja | 2 |
| 11 | unbekannte Art gilt als bekannt | ja | 2 |
| 12 | Client-Rolle ohne Client gilt als bekannt | ja | 1 |
| 13 | Gruppe ohne absoluten Pfad gilt als bekannt | ja | 1 |
| 14 | unbekannte Art blockiert nicht | ja | 3 |
| 15 | fehlender Client blockiert nicht | ja | 2 |
| 16 | Rechtegrenze vergleicht allein den Namen | ja | 2 |
| 17 | Rechtegrenze ohne Client | ja | 1 |
| 18 | Rechtegrenze allein die Art | ja | 7 |
| 19 | 403 beim Deaktivieren, dann 503 beim Lesen: die Abweisung gewinnt (Fall aus F-1) | ja | 1 |
| 20 | 429 hält an | ja | 1 |
| 21 | neue Rechte vor den Entzügen | ja | 8 |
| 22 | Entzug ohne `beforeWrite` | ja | 2 |
| 23 | Entzüge ohne Sammlung der Fehler | ja | 1 |
| 24 | Ergebnis immer der erste Fehler | ja | 2 |
| 25 | Deaktivieren ohne Sammlung | ja | 7 |
| 26 | dauerhaftes Lesen nach `ACCEPTED` beendet den Auftrag nicht | ja | 1 (erste Fassung kompilierte nicht, wiederholt) |
| 27 | ausstehender Entzug trägt `PRIVILEGE_EXCEEDED` | ja | 1 |
| 28 | Abweisung gewinnt immer gegen den nicht dauerhaften Fehler | ja | 2 |
| 29 | Deaktivieren nach den Entzügen statt davor | ja | 4 |

Die zusätzliche Probe zur Art aus dem Schlüssel ist M-01; „Reihenfolge Entzug/Deaktivieren“ ist M-29 und M-21.

## Läufe

Alle auf `e1cc3cb`, seriell, im Arbeitsbaum `/Development/open-iam-verif-065`, Docker, Maschine w1.

| Befehl | Exit | Dauer | Maßgebliche Zeilen |
|---|---|---|---|
| `make durchstich` | 0 | 67 s | `BUILD SUCCESSFUL`; `durchstichTest` 32 Fälle in vier Klassen, 0 übersprungen |
| `make durchstich-keycloak` | 0 | 45 s | `keycloakTest` 6 Fälle, 0 übersprungen, 0 fehlgeschlagen |
| `make durchstich-ganzer-weg` | 0 | 36 s | `ganzerWegTest` 1 Fall, 0 Fehler |
| `make gates` | 0 | 46 s | `26 von 28 stempelbaren Einheiten uebernommen`; `solid-check: 8 Befund(e), davon 0 FAIL`; `gesamt: 0 Befund(e)` |
| `bash tools/repo/gradle.sh test` mit festem `STICHPROBE` (Keycloak und Provisionierung, beide JDKs), 5 Läufe in der Kopie | 0, 0, 0, 0, 0 | 71, 42, 40, 41, 41 s | je Lauf vier `stichprobe PASS`; `KeycloakTargetTest` 24 und `KeycloakTargetKindsTest` 21 Fälle je JDK, 0 übersprungen |
| `make docs-check-host` mit diesem Bericht | 0 | 2 s | `599 Datei(en) geprüft, 0 Befund(e)`; Bericht nicht committet |

Kein Hänger, keine Streuung in den Fällen (die erste Fahrt trägt die Übersetzung). Der Pflichtlauf nach
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) ist belegt: Der Diff berührt
Code, alle drei Targets liefen auf `e1cc3cb` mit Exit 0.

## Befunde

| ID | Kategorie | Befund | Beleg |
|---|---|---|---|
| V-1 | MEDIUM | Der Vergleich der Gruppen nach dem Pfad ist ohne Fall: Wird er ohne Beachtung der Schreibweise geführt (M-03), bleiben alle Fälle grün. Folge der Mutation: Eine Gruppe außerhalb der Positivliste, die sich nur in der Schreibweise von einer in der Liste unterscheidet, würde entzogen, und eine verlangte Gruppe gälte als vorhanden. Der Plan §3 verlangt „der Gruppenpfad genau“; die DoD-Zeile 1 ist dem Wortlaut nach erfüllt. Klasse `BEO-ALL/tragende-stelle-ohne-fall` (dritte Stelle nach F-2, F-3). Übergabe: Implementer, ein Fall (Pfad `/Team/A` gegen `/team/a`). | M-03 in `Grants.kt` `key()`, Lauf grün |
| V-2 | LOW | Plan §3 und „Berührte Spec-Stellen“ sind nicht auf den gebauten Stand nachgezogen (Dateien und Spec-Stellen siehe „Plan §3 gegen den Diff“). Übergabe: Planner, vor der Closure. | Diff `97612fa..e1cc3cb` |
| V-3 | LOW | Offene Ausgänge ohne Träger mit Kennung: N-2 (Halbsatz in `SPEC-137` Nr. 11 c) (2), „an Architect“), N-1 (`Retry-After`: `retryAfter` liest `open-iam-provisioning` nirgends, `SPEC-166`; „an Planner“), N-3 (`TGT-CT-14`, `PROV-E2E-022` ohne Kennung in einem Test; `grep` in `*.kt` ohne Treffer), F-12 (`Difference` ohne Art). Kein Slice in `open/` nennt sie. Kein HIGH oder MEDIUM, aber „Ausgang mit Kennung“ fehlt. Übergabe: Planner. | `grep` in `docs/plan/planning` und `*.kt` |
| V-4 | INFO | Die Nachschau liegt auf `f7cea7e`, nach dem verifizierten Stand; der Stand `e1cc3cb` trägt allein das Review. | `git log` |
| V-5 | INFO | [CO-008](../plan/carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-25 nennt `slice-065` noch als Träger und die Zeile des Codes „Z. 134, 136“ in der alten Form; die Auflösung gehört zur Closure. | `CO-008` Zeile R-25 |
| V-6 | INFO | `make gates` und die drei Targets sind auf einem Host gefahren, auf dem zeitgleich fremde `make`-Läufe sichtbar waren (`pgrep`); keine Störung beobachtet (alle Exit 0), ein Einfluss auf die Dauern ist nicht ausgeschlossen. | `pgrep` zu Beginn |
| V-7 | INFO | DoD Nr. 7 bis 10 stehen aus; sie sind Closure-Pflichten des Implementers nach dieser Verifikation. | siehe Tabelle |

## Grenzen

- Die Durchstich-Fälle (`KeycloakDurchstichTest`) sind nicht mutiert; die Mutationen laufen gegen die Tests mit dem
  HTTPS-Testserver und gegen `ProvisioningTest`. Ein Fall, den allein der Durchstich trägt, ist nicht belegt.
- Nicht geprüft: Verhalten von Keycloak beim `DELETE` einer nicht gehaltenen Client-Rolle oder Gruppe (die Wiederholung
  nach (4)), Zeitüberschreitung beim Entzug (derselbe Pfad wie 5xx, kein eigener Fall), mehr als eine Seite Gruppen
  (F-13), und ob der Connector unter der Pflichteinrichtung Clients findet (F-4, `slice-058`).
- M-26 ist nach einem Übersetzungsfehler neu gefasst, M-29 ist nachträglich hinzugekommen; die Tabelle nennt die
  gültige Fassung.
- Die Spec ist nur gegen den Code gelesen, nicht gegen das Lastenheft neu geprüft; das hat das Spec-Review nach
  [MR-005](../../harness/conventions/MR-005-spec-review.md) getan.
- Der Bericht ersetzt kein Review und setzt keine DoD-Kästchen.

## Übergabe

Implementer: V-1 (ein Fall), danach Closure (DoD 7 bis 10, §6 mit Ausgängen, Register). Planner: V-2, V-3. Architect:
N-2 und F-12 aus dem Review, mit Kennung des Trägers. Die Finding-Klasse `Tragende Stelle ohne Fall` tritt hier erneut
auf; sie gehört in die Closure-Notiz §7 von slice-065.

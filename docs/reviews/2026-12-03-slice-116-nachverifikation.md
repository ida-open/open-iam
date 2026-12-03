# Nachverifikation slice-116: Abgewiesene Entzüge im Ergebnis von `apply` — 2026-12-03

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§1, §3, §6)
und die Zusagen von `SPEC-450` Nr. 2 h) und Nr. 5, `SPEC-137` Nr. 11 c) (3), `SPEC-138` Nr. 7, `SPEC-452` Nr. 2 e)
mit [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) und
[LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel). Gegenstand ist, was sich seit
`65b4c47` geändert hat, und die offenen Befunde der [ersten Verifikation](2026-12-03-slice-116-verifikation.md),
nach dem [Review](2026-12-03-slice-116.md) (F-1 bis F-5, F-7).

**Vorbehalt:** Der Verifier hat weder gebaut noch reviewt. Gebaut hat slice-116 w3, das Review hat w2 geschrieben,
verifiziert hat w1 auf der Maschine open-iam-w1 (Arbeitsbaum `/Development/open-iam-verif-116b`, detached). Keine
Aussage der Commit-Nachrichten, des Plans oder des Reviews ist ohne eigenen Lauf oder eigenes Lesen übernommen.

**Stand:** `f440884` (`f4408849`), zugleich `origin/main`; Diff `65b4c47..f440884`: Spec-Commits `442485b`,
`4a689c5`, `807364f`, Slice-Commits bis `f440884`. Der Arbeitsbaum war nach allen Läufen sauber (`git status`: allein
`.harness/state`, `stempel/` unverändert). `docker ps -a` war vor und nach den Läufen leer.

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

**Ergebnis:** Alle Zusagen der Nachverifikation sind bestätigt: acht von acht eigenen Mutationen rot, die drei
Durchstiche und `make gates` Exit 0 auf `f440884`, V-1 und V-2 der ersten Verifikation behoben; offen bleiben allein
Closure-Notiz, Ausgänge aus §6 und der Spec-Review durch einen zweiten Leser (hier nur vermerkt).

## Zählung

| HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|
| 0 | 0 | 0 | 4 |

## Offene Befunde der ersten Verifikation

| Nr. | Befund | Stand auf `f440884` | bestätigt |
|---|---|---|---|
| V-1 | Review-Report fehlte | `docs/reviews/2026-12-03-slice-116.md` liegt (Commit `99e8b34`-Linie, im Diff `65b4c47..f440884`), Befunde F-1 bis F-9 gelesen | ja |
| V-2 | Plan §1 sagt „leere Liste“ für ein Ziel ohne Angabe | §1, letzter Punkt: „ein Ziel, das die Angabe nicht liefert, liefert `null` … Die leere Liste ist die Angabe ‚keiner abgewiesen‘“; deckt sich mit `SPEC-450` Nr. 2 h) und dem Code | ja |
| V-3 | Nicht gefahrene Grenzen (Lease nach `apply`, `DELETE` ohne Ziel, `null` über Ziel ohne Angabe) | bleiben benannt (§3 Mutationstabelle N-1, Grenzen unter der Tabelle) | unverändert |
| V-4 | Closure offen | §7 trägt weiter „offen bis zur Closure“ | offen, Stand vor Closure |
| V-5 | Zählweise der Mutationen | §3 nennt die Zählung (ungekürzte Fallnamen); meine G-Zahlen decken sich (siehe Mutationen) | ja |

## DoD Zeile für Zeile

Die DoD setzt keine Kästchen der Verifikation; „bestätigt“ ist das Ergebnis dieser Prüfung.

| Nr. | Zusage | Beleg (selbst geprüft oder gefahren) | bestätigt |
|---|---|---|---|
| F-1 | `Difference { kind, name, grant?, old?, new? }`, `RejectedRevocation { kind, name, grant?, reasonCode }` | `Provisioning.kt`: beide Typen tragen `grant` (Vorgabe `null`); `Difference` zusätzlich `old`, `new` als `List<TypedValue>?` | ja |
| F-1 | `grant` Pflicht bei `ASSIGN` und `REVOKE` | `GrantPlan.differences` und `revoked(...)` setzen `it.grant` bzw. `it` bei `REVOKE` und `ASSIGN`; `DEACTIVATE` ohne (Fall „führt das Lesen bei ASSIGN und REVOKE den grant, bei ACTIVATE keinen“) | ja |
| F-1 | abgewiesener `REVOKE` ohne `grant` macht die ganze Liste `null` | `Collected.rejected()`: `takeUnless { kind == REVOKE && grant == null }`, danach `null !in it`; Fälle Keycloak („ein abgewiesener REVOKE kein grant“) und Framework („nennt das Ziel bei einem REVOKE kein grant“); G-8 rot | ja |
| F-1 | `Revocations.outstanding` vergleicht nach `kind`, `name`, `grant` | `Revocations.kt`: `it.kind == … && it.name == … && it.grant == …`; G-1 und G-2 rot | ja |
| F-1 | P-3: Realm- und Client-Rolle `ops`; Auftrag bleibt `RETRYABLE`, endet mit dem `reasonCode` der Realm-Rolle | `RejectedRevocationsTest` „die Abweisung der Realm-Rolle ops weist den Entzug der gleichnamigen Client-Rolle ops nicht ab“: offen `RETRYABLE`, Client-Rolle gesetzt, danach `INSUFFICIENT_RIGHTS`, Realm-Rolle bleibt; dazu `RevocationsTest` (reine Funktion) | ja |
| F-2 | alle vier Arten zählen; `ATTRIBUTE`: ein Wert aus `old` fehlt in `new`; ohne `new` alle; nur Hinzufügen kein Entzug; Wegfall und Zugang gilt als Entzug | `revokes(...)`: `old.orEmpty().any { new == null \|\| it !in new.orEmpty() }`; `RevocationsTest` stellt sechs Fälle (Wegfall, ohne `new`, Wegfall und Zugang, Hinzufügen, ohne `old`, gleich); `RejectedRevocationsTest` die Fälle „mehrwertiges Feld“ und „allein Werte hinzufügen“; G-9, G-12 rot | ja |
| F-2 | alter Test „Zuordnen, Aktivieren und Attribute sind keine“ nach der Spec geändert | Diff: Name nun „Zuordnen und Aktivieren sind keine“; die `ATTRIBUTE`-Zeile ersetzt der eigene Fall | ja |
| F-3 | `apply` und `readState` nennen denselben Namen und `grant` je Art | `KeycloakTargetRejectedTest` „nennen apply und das Lesen jeden Entzug unter demselben Namen“: Deaktivieren, Realm-Rolle, Client-Rolle, Gruppe; Namen und Menge der `grant` gleich, `DEACTIVATE` ohne `grant` | ja |
| F-4 | Fall bis zur Erschöpfung: acht `apply`-Aufrufe, `QUARANTINED` mit `RETRIES_EXHAUSTED` | Fall „bleibt der angenommene Entzug wirkungslos, läuft der Auftrag bis zur Erschöpfung der Versuche“: `OrderStateMachine.MAX_ATTEMPTS` = 8, `attempts` = 8, 8 `apply`, `readRetries` 0, `lastReasonCode` `RETRIES_EXHAUSTED`; E-2 rot | ja |
| F-4 | die Lücke der Spezifikation (Code der Abweisung bei Erschöpfung) bleibt benannt, nichts geraten | Plan §3 „Lücke der Spezifikation (F-4)“; Fall hält allein das Ende nach `SPEC-165` | ja |
| F-5 | Plan §1 nennt `null` | siehe V-2 | ja |
| F-7 | Zahlen: M-1 zählt ungekürzt | §3 Zählhinweis; Zahlen meiner Läufe decken sich (G-1 3, G-2 2, G-3 6, G-8 1, G-9 2, G-12 2, E-2 7, Fenster 1) | ja |
| F-7 | Y-10 (`TRANSPORT_NOT_SECURED` keine Abweisung), Y-12 (`ALREADY_PRESENT`, `STOPPED` nennen die leere Liste) | Fälle „bricht eine Weiterleitung auf http … ab“ und „nennen die Pfade ALREADY_PRESENT und STOPPED die leere Liste“ im Diff; Mutationen Y-10/Y-12 selbst nicht gefahren | ja, Fälle; Rot unter Mutation nicht eigen gefahren |
| (4) | Plan §3 gegen den Diff; Typänderung am Port benannt | Produktdateien im Diff: `Provisioning.kt`, `Revocations.kt`, `Grants.kt`, `Rejections.kt`; §3 „Fortschreibung“ nennt alle (F-8: Konstruktor und `copy` binär inkompatibel, quellkompatibel durch Vorgabewerte `null`); `OrderProcessor.kt` unverändert seit `65b4c47` | ja |
| (5) | Spec-Commits seit `a69221c` von w2 gelesen | nur vermerkt: Commits `ce03426`, `679af90`, `267ff9e`, `50d5ade` (vorherige Verifikation) und `442485b`, `4a689c5`, `807364f` (neu); kein Slice, keine ADR, keine Welle in den hinzugefügten Zeilen von `spec/specification.md` (0 Treffer) | vermerkt |
| — | `make docs-check` und `make gates` grün | `make gates` Exit 0; `make docs-check-host` Exit 0 (Bericht, siehe Rückgabe) | ja |
| — | drei Durchstiche je Exit 0 auf dem Stand | siehe Läufe | ja |
| — | Review durchgeführt, Report liegt vor | liegt | ja |
| — | Closure-Notiz mit Lerneintrag; Ausgänge der Risiken aus §6 | §7 und §6 tragen „bei Closure“ | nein (offen) |

## Plan gegen Code

- §3 Dateiliste und Fortschreibung gegen den Diff: jede geänderte Produktdatei steht im Plan; keine zusätzliche. Die
  Tests (`Doubles.kt`, `RejectedRevocationsTest`, `RevocationsTest`, `ProvisioningTest`, `KeycloakTargetRejectedTest`)
  liegen im Diff; `harness/README.md` §Sensors ist unverändert, kein Target bekam eine neue Zeile.
- „Ausdrücklich NICHT“ (§1): Backoff, Zahl der Versuche, `reasonCode`-Katalog und Lastenheft im Diff unberührt; kein
  anderes Ziel als Keycloak ändert sich. Die Liste „Benannt statt gebaut“ führt der Plan nicht; die DoD-Zeilen sagen
  nichts zu, was §3 als Grenze nennt (Lease nach `apply`, `ATTRIBUTE` allein über das Double, `DELETE` allein in
  `RevocationsTest`). Kein Befund an der DoD.
- Vorgänger-Grenzen: N-1 und V-5 von slice-113 bleiben als Grenze benannt, keine DoD-Zeile sagt sie zu.

## Mutationen

Eigene Wegwerfkopie des committeten Stands (`git archive`) im Scratchpad, nie im Arbeitsbaum, je
`tools/repo/gradle.sh test` (beide JDKs). Die Kopie trägt kein d-check, deshalb nicht `make test`; Basis ohne Mutation
ist `make gates` Exit 0 auf demselben Stand. Rot heißt Gradle-Exit 1 mit roten Fällen im genannten Modul; kein
Übersetzungsfehler (0 `e:`-Zeilen). Zählung je Fall einmal über beide JDKs.

| # | Mutation | rot? | Fälle (Modul) |
|---|---|---|---|
| G-1 | Vergleich nur nach `name` | ja | 3 (`open-iam-provisioning`) |
| G-2 | nur nach `kind` und `name`, ohne `grant` | ja | 2 (`open-iam-provisioning`) |
| G-3 | `grant` im Ergebnis des Ziels weggelassen (`RejectedRevocation` ohne `grant`) | ja | 6 (`open-iam-connector-keycloak`) |
| G-8 | abgewiesener `REVOKE` ohne `grant` liefert nicht `null` | ja | 1 (`open-iam-connector-keycloak`) |
| G-9 | `ATTRIBUTE` zählt nie als Entzug | ja | 2 (`open-iam-provisioning`) |
| G-12 | Wegfall und Zugang zählt als Nicht-Entzug | ja | 2 (`open-iam-provisioning`) |
| E-2 | ein nicht abgewiesener Entzug beendet sofort mit der Abweisung | ja | 7 (`open-iam-provisioning`) |
| Fenster | Sichtbarkeitsfenster ignoriert (Zweig in `afterRead` ausgeschaltet) | ja | 1 (`open-iam-provisioning`) |

Acht von acht rot; die Zahlen decken sich mit §3 (G-1 3, G-2 2, G-3 6, G-8 1, G-9 2, G-12 2, E-2 7, M-6 1).

## Läufe

| Lauf | Exit | Dauer |
|---|---|---|
| `docker ps -a` vorher | leer | — |
| `make durchstich` | 0 | 57 s |
| `make durchstich-keycloak` (1) | 0 | 49 s |
| `make durchstich-keycloak` (2) | 0 | 44 s |
| `make durchstich-ganzer-weg` | 0 | 37 s |
| `make gates` | 0 | 45 s |
| `docker ps -a` nachher | leer | — |

Die Läufe liefen seriell auf `f440884`; der Arbeitsbaum blieb danach sauber. Beleg nach
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) ist damit erbracht.

## Befunde

**HIGH:** keine. **MEDIUM:** keine. **LOW:** keine.

**INFO**

- **N-1 Closure offen.** Closure-Notiz, Lerneintrag und die Ausgänge der vier Risiken in §6 fehlen; R-41 in
  [CO-008](../plan/carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) nennt `slice-116` noch als Rest. Stand vor
  der Closure, kein Fehler.
- **N-2 `ATTRIBUTE` und P-3 laufen gegen Doubles.** `TGT-CT-14` nennt für ein Ziel ohne freischaltbares Feld
  `notApplicable`; Keycloak liefert keine `ATTRIBUTE`-Differenz, die Fälle laufen über `FakeTarget.extraDifferences`
  (§3 nennt die Grenze). Ob Keycloak den Fall als `notApplicable` meldet, hält kein Fall; die Durchstiche fahren den
  Pfad „abgewiesener Entzug“ nicht.
- **N-3 Nicht eigen gemutet.** Y-8 bis Y-20, G-4 bis G-7, G-10, G-11, G-13 und E-1 sind die Behauptung des Plans; ihre
  Fälle sind im Diff gelesen, ihr Rot nicht wiederholt.
- **N-4 Plan eines anderen Slice berührt.** Der Diff ändert `slice-108` (DoD (3): die Art in der Differenz entfällt
  dort, Entscheidung des Architect 2026-12-03) und eine Zeile der Roadmap; beides Planungsdokumente, nicht Gegenstand
  dieser Verifikation, hier nur gelesen.

## Grenzen dieser Verifikation

- Der Spec-Review durch den zweiten Leser (w2) ist nicht geprüft, nur vermerkt; die Spezifikation habe ich gegen den
  Code gelesen, nicht gegen das Lastenheft neu bewertet.
- Mutationen betreffen acht Stellen; die übrigen Zeilen von §3 sind nicht wiederholt (N-3).
- Die Mutationskopie führt kein d-check und fährt die Stempel-Stichprobe nach dem Hash ihres eigenen Baums; für die
  Rot-Aussage zählt allein der Gradle-Exit des betroffenen Moduls.
- Kein Fall stellt die Lease innerhalb eines Laufs ab (N-1 von slice-113); das Lesen nach `apply` hat kein eigenes
  Lease-Budget.

# Verifikation zu slice-331 — 2026-12-11

**Review-Art:** Verifikation gegen Definition of Done, Entscheidungen und Spezifikation (Modul 11). Die Frage ist
„Bauen wir es richtig?“, gegen die Zusage des Plans, nicht gegen den Diff.

**Gegenstand:** `slice-331`, Zweig `slice-331`, Basis `5ca89f22a`, Commits `b35b8b8b1` bis `df03721fa` (Plan, Fälle,
Untergrenze, Code-Review, Nachschau, Befunde, slice-391 und Pläne in `open/`), Stempel `ba2a5c9c1`, `716118d53`,
`501231039`, Zusammenführung mit `main` bei `43e260450` in `09c08d7da`, Stempel `f0d73f4e6`; verifizierter Stand
`f0d73f4e6`.

**Rolle:** `.claude/agents/verifier.md` · **Modell:** Claude Opus 5.5 (`claude-opus-5-5`) · **Datum:** 2026-12-11.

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

**Eingangs-Kontext**

- slice-331 §1 (Ziel, Ausdrücklich NICHT), §2 (DoD), §3 (Zustandsmatrix mit 44 Zellen, Proben P1 bis P4,
  Mutationstabelle M1 bis M42 und R1 bis R12, Runden 3 und 4), §6 (Abweichungen W10, L3, L5, L7; Spec-Lücken M28 und
  Ausnahme des Adapters).
- slice-391 §1 bis §3 (Träger der Abweichungen, Matrix B1 bis B8, E1 bis E5, Mutationen K1 bis K11); slice-364,
  slice-365, slice-366, slice-375, slice-378 je Absatz „Gleichlauf mit dem Änderungsvergleich“ und §4;
  `wave-004-kern` §4 und §5.
- Vorgänger: slice-326 §6 Risiko 2 und Verifikation A-3 (vier Punkte „Vorschau im Wächter“); slice-330 §3 (an
  slice-331 übergebene Zusammenfassungen des aktiven Modells) und §6.
- `SPEC-385` Nr. 1 bis 6, `SPEC-386` Nr. 1 bis 7, `SPEC-388` Nr. 1 a) und d), `SPEC-389`, `SPEC-392`, `SPEC-172`,
  `SPEC-186` Nr. 3, 5 und 7, `SPEC-460` Nr. 6 bis 8 und 10, `SPEC-539`.
- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und h),
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation);
  [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7,
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md).
- Code-Review und Nachschau vom 2026-12-11 (Dateien `2026-12-11-slice-331-code.md` und
  `2026-12-11-slice-331-nachschau.md` in diesem Verzeichnis).
- AGENTS.md §3.7, §3.8, §3.9, §6; Repo-Regeln des Verifier-Typs (Durchstich-Beleg, DoD gegen „Ausdrücklich NICHT“,
  wiederkehrende Klasse).
- Sensor-Belege des Implementers: §3 (Abdeckung, Mutationsrunden 1 bis 4); Durchstiche auf `f0d73f4e6` laut Übergabe.

---

## Eigene Läufe und Proben

Strikt nacheinander. `make gates` im Arbeitsbaum `/Development/ida-open/open-iam-slice-331` unter
`systemd-run --user --scope -p MemoryMax=12G`; Proben in einer Wegwerfkopie
`git worktree add --detach ../open-iam-ver331-mut f0d73f4e6` mit kopiertem `.harness/state/bin` und verknüpftem
`.harness/state/tools`, je Probe `:blf-policy:test` offline mit allen Klassen des Moduls unter `MemoryMax=6G`, danach
entfernt. Die Proben-Klasse `VerifierProbeTest` lag allein in der Kopie.

| Nr. | Lauf / Probe | Stand | Ergebnis |
|---|---|---|---|
| G1 | `make gates` | `f0d73f4e6` | Exit 0. 47 Stempel übernommen, Stichprobe `test-blf-persistence-postgresql-jdk21` und `test-blf-testing-jdk21` `PASS`; `contract-test` 556 Fälle `PASS`; `solid-check` 0 Befunde; `coverage-check` 22 Module, 0 unter der Untergrenze, `blf-policy` 94.2 % (1138 von 1208), Zweige 82.2 %, Untergrenze 90, kein Hinweis für `blf-policy`; `stempel-check` gültig. `git status` danach leer, `.harness/state/gates-passed.head` = `f0d73f4e6`. |
| G2 | Grundlauf mit `VerifierProbeTest` | `f0d73f4e6` | 184 Fälle; alle Fälle des Slice grün. Rot allein die Proben G1a und G1b: je `Allow(evaluatedActorIndexes=[0])` statt `Reject(POLICY_UNAVAILABLE)` (V-1). Probe „Vorteil allein in der Sicht ohne ruhende“ und G2 grün. |
| G3 | M1: Codes von `MissingInput` und `LimitExceeded` vertauscht | `f0d73f4e6` | rot: V2, V3 |
| G4 | M2: `effort` der Vorschau nicht gebucht | `f0d73f4e6` | rot: V5 |
| G5 | M3: Vorschau übersprungen (`if (true)` vor der Auswahl) | `f0d73f4e6` | rot: V1 mit V6, V2, V3, V4, V5, V7, V8, V9, V10, V11, W11 |
| G6 | M4: `all` und `withoutDormant` vertauscht | `f0d73f4e6` | rot: V7 |
| G7 | M26: Grenze um eins (`remaining <= count`) | `f0d73f4e6` | rot: V4 |
| G8 | eigene Probe: `MutationModelComparison.check` vergleicht allein die Sicht mit allen (`listOf(true)` statt `listOf(true, false)`) | `f0d73f4e6` | **grün** in allen Fällen des Slice; rot allein die Proben-Klasse (V-2) |
| G9 | eigene Probe: `Allow` allein für Einträge mit einer Regel nach der Vorprüfung | `f0d73f4e6` | rot: W2, W3, W5, A7, A8, A9 (und Probe G2) |

G3 bis G7 bestätigen die vier Proben, die die DoD im Liefer-Punkt „Vorschau im Wächter“ nennt, und M26 der Tabelle in
§3 mit eigener Ersetzung.

## Beleg der Durchstiche

Der Slice ändert Dateien außerhalb der Ausnahmen (Testquellen von `blf-policy`, `tools/repo/coverage/untergrenzen.txt`);
die Durchstiche sind nach
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) Pflicht. Beleg auf
`f0d73f4e6`, dem verifizierten Stand. Die JUnit-Berichte unter `referenzanwendung/build/test-results/` tragen
Zeitstempel nach dem Commit `f0d73f4e6` (16:10:23): `durchstichTest` 434 Fälle (16:10:47 bis 16:21:45),
`keycloakTest` 13 Fälle (16:22:51), `ganzerWegTest` 1 Fall (16:23:54), je 0 Fehlschläge, 0 Fehler, 0 übersprungen —
wie die Übergabe. Nach dem Commit liegt kein weiterer. Der Beleg trägt; die Durchstiche liefen nicht neu.

## Abgleich mit der Definition of Done

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| Wächter: zu eigenen Gunsten abgewiesen, Dritter zugelassen, Aufwandsgrenze nach `SPEC-386` Nr. 5 | erfüllt | W1, W2, W8 in `RightsChangeGuardTest`; Grenze genau und eins darüber in V4, V5; G7 rot |
| Vergleich: Attribut, Relation hinzu, Relation weg mit Fehlercode nach `SPEC-389` | erfüllt | A1 bis A4 in `ChangeKindGuardTest` je mit `OWN_ADVANTAGE_REJECTED` und Gegenfall |
| Vorschau im Wächter (slice-326 §6, F-5): `Values`, `MissingInput`, `LimitExceeded`, Budget, `remainingEffort`, Grenze genau und eins darüber, `all`/`withoutDormant` mit und ohne ruhende Beziehung; Proben rot | erfüllt | V1 bis V7 in `GuardPreviewTest`; die vier Proben rot in G3 bis G6. Die vier Punkte aus slice-326 Risiko 2 sind damit belegt. |
| Untergrenze: `untergrenzen.txt` und `SPEC-539` gleich nach der Sperrklinke, Historie; kein Hinweis; ≥ 80 % | erfüllt auf `f0d73f4e6` | G1: 94.2 %, größtes Vielfaches von 5 darunter 90; beide Zeilen `blf-policy 90`, Zeichen für Zeichen gleich; Historienzeile ohne ADR, Slice oder Hash. Auf dem Closure-Stand zu wiederholen (A-4). |
| Erwartungen aus Spezifikation und Lastenheft | erfüllt | Alle 42 Fälle tragen im KDoc eine `SPEC-*`- oder `LH-*`-Stelle (maschinell geprüft). Erwartungen gegen den Wortlaut gelesen: V4 und V5 messen relativ über `remainingEffort` und `need`, keine Schrittzahl des Ist; A12, A13 vergleichen 1 gegen 20 Objekte. |
| Mutationsproben: jeder Teil jeder tragenden Bedingung mit rotem Fall oder Spec-Lücke in §7 | **nicht erfüllt** | G8: Die Schleife über beide Sichten in `MutationModelComparison.check` ist tragend (`SPEC-386` Nr. 4 a), letzter Satz); ihre Mutation bleibt grün (V-2). |
| Reiner Test-Slice | erfüllt bis zur Closure | `git diff --stat main..HEAD`: unter `blf/` allein fünf Dateien in `blf-policy/src/test/`; dazu `spec/specification.md` (`SPEC-539`, Historie), `untergrenzen.txt`, `stempel/`, Pläne unter `docs/plan/` und Berichte unter `docs/reviews/`. Keine Testnaht. Der Beleg in §7 steht aus. |
| `make gates` grün; Durchstiche | erfüllt | G1; Durchstiche oben |
| Review mit Report | erfüllt | Code-Review und Nachschau |
| Doku-Update bei Änderung eines öffentlichen Vertrags | entfällt | kein öffentlicher Vertrag berührt; `SPEC-539` ist Gate-Konfiguration. §7 sagt das. |
| Closure-Notiz, Register, Ausgänge der Risiken, Paarungen | offen | Closure-Pflichten; A-1 bis A-6 |

**DoD gegen „Ausdrücklich NICHT“ und die Grenzen der Vorgänger.** Keine DoD-Zeile sagt zu, was §1 ausschließt: kein
Hauptcode, kein Durchstich als Ersatz, kein Fall gegen die Spezifikation. Die vier Punkte aus slice-326 Risiko 2 sind
vollständig im Liefer-Punkt „Vorschau im Wächter“. Offen ist eine Grenze aus slice-330 §3: Dort heißt es, die
Zusammenfassungen `mutationModel` und `activeReadReferences` (mit `resourceReferences`) „speisen allein Sperrwahl,
Neuberechnung und Änderungsvergleich nach `SPEC-386`; ihr Träger ist slice-331“. slice-331 nennt sie weder in §1 noch
in §3 oder §6 (V-3).

## Matrix ↔ Fall

| Zellen | Fälle | Ergebnis |
|---|---|---|
| W1 bis W9, W11 bis W13 | `RightsChangeGuardTest`, je ein Fall | vorhanden; W5 und W6 laufen durch `withoutIds` (jede Kennung der Eingabe und UUID-Form) |
| W10 | keiner | Ausnahme mit Träger slice-391 (E1, K9); kein Fall fixiert `ClassCastException` |
| A1 bis A13 | `ChangeKindGuardTest`, je ein Fall | vorhanden |
| L1, L2, L4, L6 | `MutationConditionReaderTest` | vorhanden |
| L3 | Fall ohne das Glied „neben einem bestimmten“ | Teil am Ist geprüft nach Wortlaut (`exists`, `isNull`, `coalesce`, leere Liste, `eq` mit fehlendem Wert allein unbekannt); Kurzschluss nicht fixiert; Rest Träger slice-391 (B1, B4, B8; K1, K2, K4) |
| L5 | zwei Fälle (Text nach Codepunkten; Dezimal in zwei Kodierungen, ganze Zahlen, Zeitpunkte) | ganze Zahl gegen Dezimal nicht fixiert; Rest Träger slice-391 (B5; K5) |
| L7 | keiner | Träger slice-391 (B7; K7); kein Fall fixiert `POLICY_UNAVAILABLE` für `add` |
| V1 bis V11 | `GuardPreviewTest`, V1 und V6 in einem Fall | vorhanden |

Die vier Abweichungen sind nicht als Ist festgeschrieben: Keine Testdatei enthält `ClassCastException`, einen
arithmetischen Operator, einen Vergleich `INTEGER` gegen `DECIMAL` oder ein absorbierendes Glied neben einem fehlenden
Wert; `POLICY_UNAVAILABLE` erwartet allein V2 (`MissingInput`, `SPEC-388` Nr. 1 d)).

Nicht in der Matrix, obwohl W2 bis W6 `SPEC-388` Nr. 1 a) zitieren: der Satz „Fehlt eine für die Änderung
erforderliche, bereits bestehende Referenz in der Mandantensicht, antwortet der Guard mit `Reject(POLICY_UNAVAILABLE)`“
(V-1).

## Nachschau der Befunde der Nachschau

| Befund | Ausgang | Beleg |
|---|---|---|
| N-1 (MEDIUM) | geschlossen | `c094bff44`: slice-391 führt U allein als unbestimmtes berechnetes Attribut (`SPEC-340` Nr. 7), pseudonymisierte Attribute ausdrücklich nicht, mit Träger slice-364; B6 hängt an der neuen Frage 4 und entfällt, wenn der Stand nicht herstellbar ist; K6 entfällt mit B6. |
| N-2 (MEDIUM) | geschlossen, Klasse abgedeckt | slice-364, slice-365, slice-366, slice-375 und slice-378 tragen je den Absatz „Gleichlauf mit dem Änderungsvergleich“ für beide Ausgänge von Frage 1 und slice-391 in `done/` als Start-Bedingung; slice-391 §1 nennt `checkDigits`. Jeder offene Slice, der `ModelEvaluation` ändert, ist damit erfasst. |
| N-3 (MEDIUM) | geschlossen für die Kennungen | `94b7e7725`: `withoutIds` prüft Mandanten, Issuer, `principalId`, Identität und Person, Kennung, Typ und Mandant der Objekte, Art und Enden der Relationen und die UUID-Form; M38, M40 bis M42 rot (Runde 4). Die Klasse selbst kehrt mit V-1 wieder. |
| N-4 (LOW) | geschlossen | L5 verankert Zeitpunkte an `SPEC-460` Nr. 6 (Signaturen `lt` bis `ge`) mit `SPEC-001`; die Stelle trägt es. |
| N-5 (LOW) | geschlossen | `df03721fa`: §3 nennt die Dateien seit `fb2070f19`. Durch den Lauf der Durchstiche auf `f0d73f4e6` ist die Aufzählung für den Beleg nicht mehr tragend (A-3). |
| N-6 (INFO) | geschlossen | `wave-004-kern` nennt den Vorrang einmal, in §5, ab slice-331 in `done/`. |

## Entscheidungs-Konformität

| Entscheidung | Ergebnis |
|---|---|
| [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) (Wächter gegen eigene Vorteile) | Fälle prüfen die Zusage am Vertrag `RightsChangeGuard`; kein Hauptcode geändert. |
| [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 (Sperrklinke) | eingehalten: 94.2 % ergibt 90. |
| [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) | eingehalten, Beleg auf `f0d73f4e6`. |
| [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md), AGENTS.md §3.8 | eingehalten: G1 übernimmt die Stempel ohne Diff. |
| AGENTS.md §3.9 | eingehalten für Dezimal in zwei Kodierungen; ganze Zahl gegen Dezimal liegt bei slice-391 (B5). |
| §1 „Kein Fall gegen die Spezifikation“ | eingehalten (siehe Matrix ↔ Fall). |
| Commits | jede Nachricht nennt slice-331, keine `SPEC-*`/`ARC-*`; kein Move auf dem Zweig. |

## Plan-vs-Code-Diff

| Plan §3 | Code | Abweichung |
|---|---|---|
| Testquellen `blf-policy`: `GuardFixture`, `RightsChangeGuardTest`, `ChangeKindGuardTest`, `GuardPreviewTest`, `MutationConditionReaderTest` | genau diese fünf Dateien | keine |
| `spec/specification.md` (`SPEC-539`, Historie), `untergrenzen.txt` | `blf-policy 90` in beiden, eine Historienzeile | keine |
| Testnähte: keine | kein Hauptcode im Diff | keine |
| Mutationstabelle: M1 bis M4, M26 rot | G3 bis G7 bestätigen | keine |
| Matrix „jede Zelle hat einen Fall oder steht als Ausnahme mit Grund“ | 44 Zellen, 42 Fälle, W10 und L7 und die Teile von L3 und L5 mit Träger | keine; Lücken der Matrix selbst in V-1 und V-2 |
| §3 Durchstiche: „ihr Beleg auf `ba2a5c9c1` bleibt“ | Lauf auf `f0d73f4e6` liegt vor | A-3 |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | `SPEC-388` Nr. 1 a) sagt: „Fehlt eine für die Änderung erforderliche, bereits bestehende Referenz in der Mandantensicht, antwortet der Guard mit `Reject(POLICY_UNAVAILABLE)`. Die Antwort ist gleich für eine überall unbekannte und eine allein in einem anderen Mandanten bekannte Kennung.“ Keine Zelle der Matrix führt den Satz, obwohl W2 bis W6 diese Stelle zitieren. Das Ist weicht ab: Eine neue Relation `identity_unit` auf eine Einheit, die die Sicht nicht kennt (G1a), und eine Änderung eines Dokuments, das in der Sicht fehlt, über das ein Weg zur eigenen Identität führt (G1b), ergeben je `Allow(evaluatedActorIndexes=[0])`. Die Abweichung hat keinen Träger; §1 verlangt einen, und eine Zelle darf sie nicht als Ist festschreiben. | `SPEC-388` Nr. 1 a); slice-331 §1 (Abweichung bekommt Träger); [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) | `spec/specification.md` · »Fehlt eine für die Änderung erforderliche, bereits bestehende Referenz«; `ModelRightsChangeGuard.kt` · `validateScope` prüft Mandant und Kennung, nicht das Vorliegen in der Sicht | ja — Proben G1a und G1b (G2) | Teilsatz einer Zusage ohne Zelle |
| V-2 | MEDIUM | `SPEC-386` Nr. 4 a) letzter Satz: „Gleich ist allein, was in der Sicht mit allen und in der ohne die ruhenden jeweils vorher und nachher gleich ist.“ `MutationModelComparison.check` vergleicht dafür in beiden Sichten (`for (includeDormant in listOf(true, false))`). Vergleicht es allein die Sicht mit allen, bleiben alle 42 Fälle grün (G8): V7 prüft einen Weg allein über eine ruhende Beziehung, dort hat die Sicht ohne sie keinen Weg; einen Vorteil allein in der Sicht ohne ruhende Beziehungen bei Weg in beiden prüft kein Fall. Die Proben-Klasse (Vorschau `all` = (5, 5), `withoutDormant` = (1, 5), Weg nicht ruhend, eine erreichte ruhende Beziehung daneben) erwartet `OWN_ADVANTAGE_REJECTED`, ist am Ist grün und unter G8 rot. Die DoD verlangt für jeden Teil einer tragenden Bedingung einen roten Fall oder eine Spec-Lücke in §7. | slice-331 §2 (Mutationsproben); `SPEC-386` Nr. 4 a); `SPEC-388` Nr. 1 d) | `MutationModelComparison.kt` · `for (includeDormant in listOf(true, false))`; `GuardPreviewTest.kt` · `die Werte je Sicht entscheiden in ihrer Sicht` | ja — G8 | Tragende Stelle ohne Fall |
| V-3 | LOW | slice-330 §3 übergibt `mutationModel` (Sperrwahl) und `activeReadReferences` mit `resourceReferences` (Neuberechnung) als Gegenstand an slice-331. slice-331 nennt sie nicht; kein Fall in `blf-policy` ruft sie, kein Hauptcode des Moduls ruft sie, und die Fälle der Referenzanwendung in `make test` enden vor der Datenhaltung. Das Ziel von 80 % hängt nicht daran; der Verweis in slice-330 zeigt nach der Closure auf einen Slice, der den Gegenstand nicht übernommen hat. | slice-330 §3; Repo-Regel des Verifier-Typs (Grenzen der Vorgänger-Slices) | slice-330 §3 · »ihr Träger ist slice-331«; `TenantModelPolicy.kt` · `fun activeReadReferences`, `fun mutationModel` | nein — Lesen; JaCoCo je Methode nicht ausgewertet | Übergebener Gegenstand ohne Ausgang |

**Wiederkehrende Klasse.** V-1 gehört zur Klasse „Teilsatz einer Zusage ohne Zelle“ wie F-5 im Code-Review und N-3 in
der Nachschau; V-2 ist ein weiterer Satz einer zitierten Zusage ohne Fall. Verlangt ist die vollständige Abdeckung der
Klasse, nicht die Korrektur der einzelnen Stelle: §3 gleicht jeden Satz von `SPEC-388` Nr. 1 a) und `SPEC-386` Nr. 4
und 4 a) bis g), soweit der Weg über `ObjectCommandPort` ihn erreicht, gegen die Matrix ab — Zelle mit Fall, Zelle mit
Träger oder Ausnahme mit Grund — und nennt das Ergebnis als Tabelle. Dieser Bericht ist die erste Verifikation; die
Klasse trat in drei Runden auf.

## Auflagen an die Closure

- **A-1** — V-2: ein Fall für den Vorteil allein in der Sicht ohne ruhende Beziehungen bei Weg in beiden Sichten, mit
  der Mutation aus G8 rot in der Tabelle von §3. Das ist Testquelle und liegt im Umfang des Slice.
- **A-2** — V-1: eine Probe P5 in §3 (G1a, G1b) und ein Träger in `open/`, bevor die Closure läuft — als Zelle in
  slice-391 (E-Reihe, mit Mutation) oder als eigener Slice; der Träger entscheidet, ob die Abweichung eine Bedrohung
  mit Ausgang ist (`v7.0.0` · `regelwerk/modul-04-adrs.md` §Bedrohung, Grenze, Ausgang). Dazu der satzweise Abgleich
  aus „Wiederkehrende Klasse“. Kein Fall schreibt `Allow` fest.
- **A-3** — §3 und §7 nennen den Lauf der Durchstiche auf `f0d73f4e6` (434, 13, 1 Fall, Exit 0) statt `ba2a5c9c1`.
  Merge nach `main` ohne Rebase, damit `f0d73f4e6` und die Proben-Stände in §3 auflösen; sonst nennt §3 sie nach
  AGENTS.md §6 neu. Ändert A-1 oder A-2 nur Testquellen von `blf-policy` und Markdown, gilt der Beleg nach AGENTS.md §6
  fort, sofern §3 die Dateien nennt.
- **A-4** — `make gates` und `make coverage-check` auf dem Closure-Stand: `blf-policy` ohne Hinweis auf eine höhere
  Untergrenze; §7 trägt den Beleg „reiner Test-Slice“ mit `git diff --stat` vom Start- bis zum Closure-Commit.
- **A-5** — V-3 bekommt in §7 einen Ausgang: Fälle in einem offenen Slice der Welle, ein neuer Slice in `open/` oder
  ohne Fall mit Grund; slice-330 bleibt unverändert, der Ausgang steht hier.
- **A-6** — §6: jedes Risiko mit Ausgang (Ziel 80 %: entfallen, 94.2 %; Abweichungen: eingetreten, Träger slice-391;
  Spec-Lücken: weiter offen, Träger slice-391 Fragen 2 und 3); Beobachtungs-Register fortgeschrieben
  (`BEO-ALL/tragende-stelle-ohne-fall` mit V-2, die übrigen aus §8) oder Ausgang ohne Beobachtung; die
  Finding-Klassen von Review, Nachschau und Verifikation im Lerneintrag.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Teilsatz einer Zusage ohne Zelle · Tragende Stelle ohne Fall · Übergebener
Gegenstand ohne Ausgang

## Verdikt

**DoD nicht vollständig erfüllt; Merge-blockierend: ja, bis A-1 und A-2 erledigt sind.** Belegt auf `f0d73f4e6` sind die
Liefer-Punkte Wächter, Vergleich und Vorschau im Wächter (die vier Proben aus slice-326 rot), die Untergrenze 90
gleich in `untergrenzen.txt` und `SPEC-539`, die Erwartungen aus dem Wortlaut, der reine Test-Slice, `make gates` und
die Durchstiche. Die Nachschau-Befunde N-1 bis N-6 sind geschlossen; L3, L5, L7 und W10 sind nicht als Ist
festgeschrieben und haben ihren Träger in slice-391. Offen sind der DoD-Punkt Mutationsproben (V-2, ein Fall im
Umfang des Slice) und eine Abweichung ohne Träger (V-1). Nach A-1 und A-2 genügt eine gezielte Nachverifikation dieser
beiden und der Tabelle aus „Wiederkehrende Klasse“.

**Übergabe:** an den Planner; V-1 und V-2 an den Implementer. Dieser Bericht ersetzt kein Review; er prüft Zusage und
Beleg, nicht den Diff gegen Plan und Hard Rules.

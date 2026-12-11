# Verifikation zu slice-343 — 2026-12-11

**Review-Art:** Verifikation gegen Definition of Done, Entscheidungen und Spezifikation, mit Plan-vs-Code-Diff.

**Gegenstand:** `slice-343`, Zweig `slice-343`. Startstand `dfde5c3ba`, Kopf des Zweigs vor dem Merge `e3ad8403f`
(F-8 und F-9 der Nachschau behoben), Merge von `main` (`54827e32c`) als `971f3f5f4`, verifizierter Stand `f129e10de`
(Stempel dieses Laufs auf dem Merge). Netto gegen `main` berührt: drei Testdateien in `blf-policy`,
`spec/specification.md` (`SPEC-539`, eine Historie-Zeile), `tools/repo/coverage/untergrenzen.txt`, Plan, zwei Reviews,
`stempel/`.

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

- Plan `slice-343` §1 bis §6 (DoD in §2, Plan des Laufs, Ist und Mutationstabelle in §3, Lücken und Abweichungen in
  §6); §7 ist leer.
- [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 und 8,
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) (Nr. 1 bis 3, 5; Nr. 7 und 8 gelesen),
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md).
- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung); `SPEC-384` Nr. 1 bis 4,
  `SPEC-385` Nr. 2, 3 und 7 a), `SPEC-387` Nr. 9 b), `SPEC-460` Nr. 2 bis 6, `SPEC-463` Nr. 1 und 2, `SPEC-186`
  Nr. 5, `SPEC-308` Nr. 1 a), `SPEC-382` Nr. 1 h) und Nr. 3, `SPEC-537`, `SPEC-538`, `SPEC-539`.
- Reviews `2026-12-11-slice-343-code.md` (F-1 bis F-7) und `-code-r2.md` (F-8, F-9). F-8 und F-9 sind in `e3ad8403f`
  behoben: Beide KDocs der Pflichtfeld-Fälle nennen die Struktur ohne `?` als Stelle, §3 nennt den Ersatzwert der
  Proben `F*`, `G*`, `E*` und die Gegenproben mit `{}` als Behälter.
- Sensor-Belege des Implementers: Mutationstabelle in §3 (Wegwerfkopie auf `92cb77f02`, Vorfahre des verifizierten
  Stands), Ist aus `make gates` auf `92cb77f02`, Stempel bis `e3ad8403f`. Für den Merge-Stand lag kein Beleg vor; alle
  Sensoren unten hat der Verifier selbst gefahren.
- AGENTS.md §3.1 bis §3.9, §4, §6.

---

## Eigene Läufe

Strikt nacheinander im Arbeitsbaum des Zweigs, `make gates` und die Durchstiche je unter
`systemd-run --user --scope -p MemoryMax=12G`. Vor jedem Durchstich prüfte `docker ps` auf fremde Durchstich-,
PostgreSQL- und Keycloak-Container; während der Mutationsproben lief ein fremder
Durchstich, vor jedem der drei eigenen Durchstiche zeigte `docker ps` allein die Registry von k3d. Nach jedem Lauf
hatten die Skripte ihre Container selbst entfernt.

| Lauf | Stand | Exit | Dauer | Fälle | Anmerkung |
|---|---|---|---|---|---|
| `make gates` | `971f3f5f4` | 0 | 90 s | — | 41 von 45 stempelbaren Einheiten übernommen; die beiden Einheiten der Referenzanwendung liefen mit `PASS`, weil der Merge ihren Eingang änderte; drei Dateien unter `stempel/` neu, committet als `f129e10de` (slice-343, [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md)) |
| `make gates` | `f129e10de` | 0 | 69 s | — | 43 von 45 übernommen, zwei Stichproben `PASS`, kein Diff unter `stempel/`; `.harness/state/gates-passed.head` = `f129e10de`; `coverage-check` 22 Module, 0 unter der Untergrenze; `stempel-check` gültig |
| `make durchstich` | `f129e10de` | 0 | 463 s | `durchstichTest` 372, 0 Fehlschläge, 0 Fehler, 0 ausgelassen | |
| `make durchstich-keycloak` | `f129e10de` | 0 | 58 s | `keycloakTest` 13, 0/0/0 | |
| `make durchstich-ganzer-weg` | `f129e10de` | 0 | 48 s | `ganzerWegTest` 1, 0/0/0 | |

Fallzahlen aus den JUnit-Berichten unter `referenzanwendung/build/test-results/`. Der Diff ändert Dateien außerhalb
von `docs/`, `spec/` und `stempel/`, die kein Markdown sind (`blf/core/blf-policy/src/test/`,
`tools/repo/coverage/untergrenzen.txt`); der Beleg nach
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) ist Pflicht. Die drei Läufe
oben sind der Beleg.

**Ist von `blf-policy`** (Bericht von `make coverage-check`, Lauf auf `f129e10de`): Zeilen 825 von 1208 = 68,29 %,
Zweige 792 von 1509 = 52,4 %, Untergrenze 65, Abstand zum Ziel 11,8 Prozentpunkte. Das größte Vielfache von 5 unter
68,29 ist 65; `make coverage-check` meldet für `blf-policy` keinen Hinweis. Beim Start lag das Modul bei 186 von 1208
Zeilen (§3) mit Untergrenze 15. Hinweise meldet das Gate für `open-iam-access` (Regel 60, Untergrenze 55) und
`open-iam-identity` (Regel 10, Untergrenze 5); beide liegen außerhalb dieses Slice (H-4).

**`SPEC-539` gegen `untergrenzen.txt`:** Die Zeile in `tools/repo/coverage/untergrenzen.txt` und der Wert von
`SPEC-539` sind Zeichen für Zeichen gleich; netto gegen `main` ändert sich in beiden allein `blf-policy 15` zu
`blf-policy 65`. Die Konfliktauflösung beim Merge folgt `main` mit `blf-policy 65`; die übrigen 21 Einträge gleichen
`main`, keiner sinkt. Die Historie der Spezifikation trägt die Zeile „`blf-policy` 65 (SPEC-539)“ ohne ADR, Slice oder
Commit.

**Mutationsproben** (eigene, in der Wegwerfkopie `git worktree add --detach ../open-iam-verify-343 f129e10de` mit
kopiertem `.harness/state`, je Probe `:blf-policy:test` mit `ModelPackageReadTest` und `ModelCaseReadTest` über den
Gradle-Wrapper mit den gepinnten JDKs, offline, `MemoryMax=6G`, nacheinander; danach mit `git worktree remove --force`
entfernt). Basislauf: 40 Fälle grün. V1 bis V6 sind Stellen, die weder die Tabelle in §3 noch die Reviews genau so
proben; T01, C33, P10 und R14 wiederholen tragende Proben des Implementers, die kein Review nachgefahren hat.

| Nr. | Stelle | Mutation | Ergebnis |
|---|---|---|---|
| V1 | `TenantModelPolicy.checkCandidate` | Prüffälle in umgekehrter Reihenfolge ausgewertet | rot: `ein Fall besteht genau bei gleichem Ergebnis in der Reihenfolge der Faelle`, `geschuetztes Attribut ergibt beim Lesen sein onDenied` |
| V2 | `ModelPackageReader.actions` | Wert der Aktion an den Feldpfad gehängt | rot: `Aktion ausserhalb von SPEC-383 oder unpassend zur Ressource wird abgewiesen` |
| V3 | `ModelCaseReader.subject` | Principal ohne `identityId` erhält jede Rolle | grün; äquivalent: `SPEC-385` Nr. 3 („ohne Identität treffen `path` und `permission` nicht zu“) hält `ModelEvaluation` selbst, die Rollen eines Principals ohne Identität sind über `checkCandidate` nicht beobachtbar |
| V4 | `ModelCaseReader.relationQuestion` | Ziel der Anfrage am Typ der Ressource statt am Zieltyp der Relation gesucht | rot: `Verweise der Anfrage auf nicht gefuehrte Objekte werden abgewiesen`, `Prozessfrage wird mit ihrem Prozess gelesen` |
| V5 | `TenantModelPolicy.invalid` | `ruleId` nie im Verstoß | rot: 14 Fälle, darunter `Ausdruck ausserhalb der Signaturen wird mit Regel abgewiesen` |
| V6 | `RulePackageReader.expr` (`blf-model`) | Prüfung `tiefer als MAX_EXPRESSION_DEPTH` für Ausdrücke des Modells abgeschaltet | **grün** (40 Fälle; `:blf-model:compileKotlin` lief) — V-1 |
| T01 | `TenantModelPolicy.checkCandidate` | `passed` immer wahr | rot: `ein Fall besteht genau bei gleichem Ergebnis in der Reihenfolge der Faelle` |
| C33 | `ModelCaseReader.subject` | jede Rolle wirkt an jeder Identität | rot: dieselbe |
| P10 | `ModelPackageReader.read` | doppelte `ruleId` angenommen | rot: `doppelte ruleId wird abgewiesen` |
| R14 | `ModelRelations.path` | Pfad endet beliebig | rot: `Pfad ausserhalb der Typen und Relationen wird abgewiesen` |

Wo die Tabelle in §3 und diese Proben dieselbe Stelle treffen (T01, C33, P10, R14), stimmen die Ergebnisse überein.

## Was der Diff ändert

`git diff --name-only dfde5c3ba e3ad8403f` und `git diff --name-only main f129e10de` ergeben dieselbe Liste außerhalb
von `stempel/`:

| Bereich | Netto gegen `main` |
|---|---|
| `blf/core/blf-policy/src/test/` | `ModelFixture`, `ModelPackageReadTest` (20 Fälle), `ModelCaseReadTest` (20 Fälle), alle neu |
| `spec/specification.md` | `SPEC-539` (`blf-policy 65`), eine Historie-Zeile |
| `tools/repo/coverage/untergrenzen.txt` | derselbe Wert |
| `docs/plan/planning/in-progress/`, `docs/reviews/` | Plan, zwei Reviews |
| `stempel/` | Stempel und Messdateien von `blf-policy` und der Referenzanwendung, deren Hülle das Verzeichnis von `blf-policy` samt Testquellen nennt |

**Hauptcode:** `git diff dfde5c3ba e3ad8403f -- '*/src/main/*'` und `git diff main f129e10de -- '*/src/main/*'` sind
leer. Keine Testnaht (§3: „keine“).

## Abgleich mit der Definition of Done

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| Modellpaket: `ModelPackageReader` mit Fällen zu `SPEC-384`, gültiges Paket und jede Abweisung der Struktur mit Fehlercode; Testaufbau im Testquellsatz | teilweise | `ModelPackageReadTest` (20) und `ModelFixture`; gültiges Paket mit jedem Regelteil, `RULE_PACKAGE_REJECTED` und `POLICY_RELATION_TARGET_MISSING` mit Feldpfad ohne Wert. Zwei Abweisungen, die `SPEC-384` Nr. 3 nennt und §3 dem Fall „Nr. 3 (jede genannte Abweisung …)“ zusagt, haben keinen Fall: ein Ausdruck tiefer als `MAX_EXPRESSION_DEPTH` und einer mit unzulässiger Funktion (V-1) |
| Prüffälle: `ModelCaseReader`, `ModelCase`, `ModelField` mit Fällen zu `SPEC-384`, Prüffall mit erwartetem und abweichendem Ergebnis, jede Abweisung | erfüllt | `ModelCaseReadTest` (20); `c_allow`, `c_missed` (`passed` falsch), `c_deny` in der Reihenfolge der Fälle; Abweisungen nach Nr. 4 a) bis d) und `SPEC-463` Nr. 2; Pflichtfelder ohne `?` einzeln. Ein Fall prüft eine Abweisung, die §6 als Lücke führt (V-2) |
| Untergrenze nach [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7, beide gleich, Historie, kein Hinweis | erfüllt | Ist 68,29 %, Untergrenze 65 in beiden Dateien, Historie-Zeile, kein Hinweis für `blf-policy` (oben) |
| Erwartungen aus Spezifikation und Lastenheft; jeder Fall nennt `LH-*` oder `SPEC-*` im KDoc; keine Erwartung aus dem Ist | erfüllt bis auf V-2 | Skript über alle 40 `@Test`: jeder nennt eine `SPEC-*`-Stelle. Stichprobe gegen den Wortlaut: `SPEC-460` Nr. 4 (Textformen, `UUID` in Kleinschreibung, `BOOLEAN` als JSON-Wert), Nr. 6 (`lt` über `TEXT` zulässig, `eq` über Sammlungen nicht, `containsItem` `LIST<T>` mit `T`), `SPEC-186` Nr. 5, `SPEC-308` Nr. 1 a) (Muster, 128 Zeichen), `SPEC-382` Nr. 3 (geschlossene Menge der Systemrollen) und Nr. 1 h) (Relation und Ziel zusammen), `SPEC-385` Nr. 2 und 3, `SPEC-387` Nr. 9 b): stimmen. Kein Fall schreibt eine der Abweichungen aus §6 fest |
| Mutationsproben je Teil einer tragenden Bedingung, eigener Arbeitsbaum, Tabelle in §3; grüne Teile mit Fall oder als Spec-Lücke | teilweise | Tabelle in §3 (299 Proben auf `92cb77f02`); jede grüne Probe nennt Äquivalenz oder Punkt aus §6, jeder genannte Punkt steht in §6. Die Tiefenprüfung für Ausdrücke des Modells bleibt grün (V6, V-1); sie liegt in `blf-model`, wird aber über `ModelPackageReader.condition` erreicht und ist eine Abweisung nach `SPEC-384` Nr. 3 |
| Reiner Test-Slice, belegt in §7 mit `git diff --stat` | Diff erfüllt, Beleg in §7 offen | „Was der Diff ändert“ oben; §7 ist leer (Auflage A-1) |
| `make gates` grün; drei Durchstiche nach [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) | erfüllt | eigene Läufe auf `f129e10de` |
| Review | erfüllt | Code-Review und Nachschau; r2 „Merge-blockierend: nein“, F-8 und F-9 in `e3ad8403f` behoben |
| Doku-Update bei öffentlichem Vertrag | entfällt | kein öffentlicher Vertrag berührt; `harness/README.md` §Sensors bleibt richtig, weil sich nicht ändert, was ein Target fährt |
| Closure-Notiz, Register, Risiken, Paarungen | nicht Gegenstand | Closure-Pflichten; Auflagen A-1 bis A-5 |

**DoD gegen „Ausdrücklich NICHT“ und die Grenzen der Vorgänger.** Keine DoD-Zeile sagt zu, was §1 ausschließt: keine
verlangt Durchstich-Tests als Ersatz, Produktionscode über Testnähte hinaus, Fälle zu Auswertung, Mandant, Wächter oder
Änderungsvergleich oder Fälle allein für die Prozentzahl, und keine verlangt 80 %. Die Untergrenze folgt der
Sperrklinke, das Ziel bleibt bei slice-331, wie §1 und die Grenze aus slice-328
([ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md): Ziel allein an `make test`) es sagen.
Liefer-Punkte, die mit dem Umfang wachsen: drei (Modellpaket, Prüffälle, Untergrenze). Ohne Befund an der DoD selbst.

## Entscheidungs-Konformität

| Entscheidung | Code und Dokumente |
|---|---|
| [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 1 bis 3 | Ist und Untergrenze aus `make test`; alle Fälle im Quellsatz `test`; kein Wert aus `make durchstich-abdeckung` in der Untergrenze |
| [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 5, [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) | drei Durchstiche auf dem verifizierten Stand, obwohl der Diff allein Tests und Untergrenzen ändert |
| [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 und 8 | nicht berührt: `blf-policy` ist kein Modul des JDBC-Rands, kein Eintrag einer Ausnahme |
| [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 und 8 | Untergrenze 65 nach der Regel aus dem Ist; keine weitere Ausnahme |
| [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md) | Fälle beobachten allein den Bericht von `PolicyModelCompiler.checkCandidate`, keine innere Klasse |
| AGENTS.md §3.2 | kein `@Suppress`, kein `@Disabled`, kein Schlaf in den neuen Testdateien |
| AGENTS.md §3.6 | keine Untergrenze gesenkt |
| AGENTS.md §3.7 | KDocs gegen die Stellen gelesen; nach `e3ad8403f` ohne Befund |
| AGENTS.md §3.8 | Stempel allein aus Läufen; `f129e10de` schreibt, was `make gates` schrieb; der zweite Lauf ändert nichts |
| AGENTS.md §3.9 | zwei Kodierungen desselben Werts (`DECIMAL` 1.5 und 1.50, `DATETIME` mit und ohne Nachkommastellen) gleich; nicht kanonische `UUID` vor jedem Vergleich abgewiesen |
| AGENTS.md §6, Beleg mit Commit | `92cb77f02`, `e3ad8403f` und `f129e10de` sind Vorfahren des Zweigs, der per Merge nach `main` geht |
| Commit-Messages | jeder Commit des Slice nennt `slice-343` und [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) oder `ADR-*`; keine nennt `SPEC-*` oder `ARC-*` |

## Plan-vs-Code-Diff

| Plan §3 | Diff | Abweichung |
|---|---|---|
| `ModelFixture.kt` | ja | — |
| `ModelPackageReadTest.kt`: `SPEC-384` Nr. 1, Nr. 2 a) bis g), Nr. 3 „jede genannte Abweisung“, `SPEC-463` Nr. 1 d) und Nr. 2, `SPEC-460` Nr. 3 b), 5, 6, `SPEC-186` Nr. 5 | ja | Nr. 3: Tiefe über `MAX_EXPRESSION_DEPTH` und unzulässige Funktion ohne Fall (V-1) |
| `ModelCaseReadTest.kt`: `SPEC-384` Nr. 4 a) bis d), Ergebnis, `FAILED`, Reihenfolge | ja | — |
| `SPEC-539`, Historie, `untergrenzen.txt` | ja | — |
| `stempel/` | ja | — |
| Testnähte: keine | keine | — |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | `SPEC-384` Nr. 3 nennt unter den Verstößen „ein Ausdruck mit unzulässiger Funktion“ und „tiefer als `MAX_EXPRESSION_DEPTH`“; §3 sagt für `ModelPackageReadTest` „Nr. 3 (jede genannte Abweisung …)“ zu. Kein Fall schickt einen Ausdruck mit unbekanntem `op` oder einen über 32 Ebenen durch `checkCandidate`. Die Prüfung der Tiefe für Ausdrücke des Modells abzuschalten, lässt alle 40 Fälle grün (V6); einen anderen Fall dafür gibt es in `make test` nicht (`readPolicyExpression` hat außer `blf-policy` keinen Aufrufer in Tests, der Fall in `RulePackageReaderTest` prüft die Tiefe von Regelpaketen). Damit fehlt der Beleg einer Grenze nach [LH-QA-14](../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler) auf dem Weg des Modells. | slice-343 §2 Modellpaket und Mutationsproben, §3 Plan des Laufs; `SPEC-384` Nr. 3 | `RulePackage.kt` · »if (policyOperations != null && level > MAX_EXPRESSION_DEPTH)«; `ModelPackageReader.kt` · »RulePackageReader.readPolicyExpression(it.value, it.path)« | ja — Probe V6 in der Wegwerfkopie, `:blf-policy:test` | Genannte Abweisung ohne Fall |
| V-2 | LOW | Der Fall `Verweise der Anfrage auf nicht gefuehrte Objekte werden abgewiesen` verlangt, dass eine Ressource `OBJECT` ohne `typeId` abgewiesen wird. §6 führt „`typeId` genau bei `OBJECT` und `NEW`“ als Lücke, und §3 sagt für eine Stelle ohne Zusage „bekommt keinen Fall“. Das KDoc stützt die Erwartung auf `SPEC-382` Nr. 1 h) und `SPEC-384` Nr. 4 c) und d); keine der drei Stellen verlangt `typeId` bei `OBJECT`. Entweder trägt Nr. 4 d) die Abweisung (Verweis auf ein nicht geführtes Objekt), dann ist die Lücke in §6 enger zu fassen, oder die Erwartung kommt aus dem Ist. | slice-343 §1, §3, §6 | `ModelCaseReadTest.kt` · »withRequest(request(resource = objectResource() - "typeId")).rejected("resource")« | nein — Lesen gegen `SPEC-384` Nr. 4 und `SPEC-382` Nr. 1 h) | Fall legt Spec-Lücke fest |
| H-1 | INFO | Probe V3 ist äquivalent: Die Rollen eines Principals ohne `identityId` filtert der Leser, und `ModelEvaluation` wendet `SPEC-385` Nr. 3 noch einmal an. Über `checkCandidate` ist der Filter nicht beobachtbar; ein Fall dafür gehört, wenn überhaupt, zu slice-330. | `SPEC-385` Nr. 3 | `ModelCaseReader.kt` · »roles.filter { identityId in it.assignedTo }« | ja — Probe V3 | — |
| H-2 | INFO | Der Helfer `rejected` verlangt genau einen Verstoß. Gleicht der Träger der Abweichung „je Verstoß“ (`SPEC-387` Nr. 9 b)) den Code an, können Fälle mit Folgeverstößen rot werden, etwa ein Pfad mit unbekannter Relation, der dann auch nicht bei `identity` endet. Der Träger nennt das in seinem Plan. | slice-343 §6 Abweichungen | `ModelFixture.kt` · »contentErrors.singleOrNull()« | nein | — |
| H-3 | INFO | §6 führt „doppelte Berechtigung einer Rolle“ als Lücke. `SPEC-308` Nr. 1 a) sagt für `permissions` „ohne Doppelte“, und die Fälle wenden dieselbe Stelle für das Muster der Berechtigungen im Prüffall an. Ob sie auch die Eindeutigkeit trägt, entscheidet der Träger; dann wäre der Punkt eine Zusage, keine Lücke. | `SPEC-308` Nr. 1 a), `SPEC-384` Nr. 2 a) | slice-343 §6 · »doppelte Berechtigung einer Rolle« | nein | — |
| H-4 | INFO | `make coverage-check` meldet auf dem Merge-Stand Hinweise für `open-iam-access` (Regel 60, Untergrenze 55) und `open-iam-identity` (Regel 10, Untergrenze 5). Beide Module sind nicht Gegenstand von slice-343. | `SPEC-539` | Ausgabe von `make gates` · »nach der Regel waere die Untergrenze 60 %« | ja — `make coverage-check` | — |

## Auflagen an die Closure

- **A-1** — §7 belegt den reinen Test-Slice mit `git diff --stat` vom Start- bis zum Closure-Commit (DoD-Zeile 6).
- **A-2** — Jeder Punkt aus §6 (Lücken und Abweichungen) bekommt einen Slice in `open/`, und §7 nennt die Kennungen. Der
  Slice zu `principal.principalId`, `principal.principalType` und `principal.systemRoles` nennt `blf-model` und
  `SPEC-384` Nr. 8 mit; der Slice zu „je Verstoß“ nennt H-2. Wird V-2 als Lücke gelöst statt durch einen geänderten
  Fall, gilt dasselbe für sie.
- **A-3** — Risiken aus §6 mit Ausgang: das Ziel von 80 % „weiter offen“, Träger
  slice-330 und slice-331 (§1 dort, slice-331 mit Untergrenze 80); „ein Fall zeigt ein Verhalten gegen die
  Spezifikation“ „eingetreten“, Träger die Slices aus A-2.
- **A-4** — Finding-Klassen beider Reviews und dieses Berichts in §7; Beobachtungs-Register fortgeschrieben. F-7 (Fall
  zu `onDenied` am Rand der Abgrenzung) geht als Hinweis an slice-330.
- **A-5** — Nach dem Schließen von V-1 laufen `make gates` und die drei Durchstiche nach
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) auf dem neuen Stand; die
  Läufe dieses Berichts belegen `f129e10de`.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 1 |
| INFO | 4 |

**Finding-Klassen dieses Laufs:** Genannte Abweisung ohne Fall · Fall legt Spec-Lücke fest

## Verdikt

**DoD nicht vollständig erfüllt; Merge-blockierend: ja, bis V-1 geschlossen ist.** Belegt auf `f129e10de` sind der
Liefer-Punkt Prüffälle, die Untergrenze 65 nach der Sperrklinke, der reine Test-Diff ohne Hauptcode, `make gates` und
die drei Durchstiche. Offen ist am Liefer-Punkt Modellpaket und an der Zeile Mutationsproben die Zusage aus §3, jede in
`SPEC-384` Nr. 3 genannte Abweisung mit einem Fall zu belegen: Tiefe über `MAX_EXPRESSION_DEPTH` und unzulässige
Funktion haben keinen, und die abgeschaltete Tiefenprüfung bleibt grün (V-1). Zwei Fälle über `checkCandidate` ändern
allein `src/test/`; danach laufen `make gates` und die drei Durchstiche erneut (A-5). Alternativ entscheidet der Planner
in §3, dass diese Abweisungen zu `blf-model` gehören, und nennt einen Träger mit Kennung; dann ist V-1 eine
Plan-Änderung, kein Mangel des Codes. V-2 blockiert nicht und gehört in denselben Nachzug oder als engere Lücke in §6.
Die Auflagen A-1 bis A-5 trägt die Closure.

**Übergabe:** an den Planner und den Implementer. Dieser Bericht ersetzt kein Review; er prüft Zusage und Beleg, nicht
den Diff gegen Plan und Hard Rules.

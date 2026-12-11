# Verifikation zu slice-343 — 2026-12-11 (Nachverifikation r2)

**Review-Art:** Nachverifikation gegen Definition of Done, Entscheidungen und Spezifikation. Geprüft werden der Ausgang
von V-1, V-2 und H-3 aus der Verifikation vom 2026-12-11 (Datei `2026-12-11-slice-343-verifikation.md` in diesem
Verzeichnis) und Auflage A-5.

**Gegenstand:** `slice-343`, Zweig `slice-343`. Vorstand `f129e10de` (letzte Verifikation), Commits `00674a911`
(Fälle), `580d6447f` (Plan), `10c98f6ef` (Stempel); verifizierter Stand `10c98f6ef`.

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

- Vorbericht mit V-1, V-2, H-1 bis H-4 und den Auflagen A-1 bis A-5.
- `git diff f129e10de 10c98f6ef`: zwei neue Fälle in `ModelPackageReadTest`, eine geänderte und eine entfernte
  Erwartung in `ModelCaseReadTest`, Plan §3 (Proben V6, V6b, V6c, V7a bis V7c, C22, C47b) und §6, Stempel von
  `blf-policy` und der Referenzanwendung. `git diff f129e10de 10c98f6ef -- '*/src/main/*'` ist leer.
- `SPEC-384` Nr. 2 d) und Nr. 3, `SPEC-186` Nr. 2 und 3, `SPEC-460` Nr. 11, `SPEC-006`, `SPEC-308` Nr. 1 a),
  `SPEC-382` Nr. 1 h); [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
  [LH-QA-14](../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler);
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md).
- Sensor-Belege des Implementers: Proben in §3 mit dem Vermerk `00674a911`, Stempel in `10c98f6ef`. Die Sensoren unten
  hat der Verifier selbst gefahren.

---

## Ausgang der Befunde des Vorberichts

| ID | Kategorie | Ausgang | Beleg an der Stelle |
|---|---|---|---|
| V-1 | MEDIUM | geschlossen | `ModelPackageReadTest.kt` · `` `Ausdruck mit unzulaessiger Funktion wird mit Regel abgewiesen` `` schickt `matches` oben und als Argument von `and` durch `checkCandidate`; `matches` steht in keiner der geschlossenen Mengen von `SPEC-186` Nr. 2 und 3. `` `Ausdruck tiefer als MAX_EXPRESSION_DEPTH wird mit Regel abgewiesen` `` nimmt Tiefe 32 an und weist 33 ab; die Tiefe zählt nach `SPEC-460` Nr. 11 (Literal 1, je `not` eins mehr). Beide KDocs nennen die Stellen. Eigene Proben W1 bis W4 unten. |
| V-2 | LOW | geschlossen | Die Erwartung `objectResource() - "typeId"` ist aus dem Fall entfernt, das KDoc nennt allein die Kennung; §3 führt C47b grün mit der Lücke „`typeId` genau bei `OBJECT` und `NEW`“, die in §6 bleibt. |
| H-3 | INFO | übernommen | `ModelCaseReadTest.kt` · `role(permissions = listOf("a", "b", "a"))` wird abgewiesen, das KDoc nennt `SPEC-308` Nr. 1 a); §6 führt den Punkt nicht mehr unter den Lücken; Probe W5 unten. |
| H-1, H-2, H-4 | INFO | unverändert | keine Handlung erwartet; H-2 bleibt Auflage an den Träger von „je Verstoß“ (A-2 des Vorberichts) |

## Eigene Läufe

Strikt nacheinander im Arbeitsbaum des Zweigs, `make gates` und die Durchstiche je unter
`systemd-run --user --scope -p MemoryMax=12G`. Vor jedem Durchstich zeigte `docker ps` allein die Registry von k3d;
nach jedem Lauf hatten die Skripte ihre Container selbst entfernt.

| Lauf | Stand | Exit | Dauer | Fälle | Anmerkung |
|---|---|---|---|---|---|
| `make gates` | `10c98f6ef` | 0 | 67 s | — | 43 von 45 stempelbaren Einheiten übernommen, zwei Stichproben `PASS`; kein Diff unter `stempel/`, also kein Stempel-Commit; `.harness/state/gates-passed.head` = `10c98f6ef`; `coverage-check` 22 Module, 0 unter der Untergrenze |
| `make durchstich` | `10c98f6ef` | 0 | 442 s | `durchstichTest` 372, 0 Fehlschläge, 0 Fehler, 0 ausgelassen | |
| `make durchstich-keycloak` | `10c98f6ef` | 0 | 60 s | `keycloakTest` 13, 0/0/0 | |
| `make durchstich-ganzer-weg` | `10c98f6ef` | 0 | 55 s | `ganzerWegTest` 1, 0/0/0 | |

Fallzahlen aus den JUnit-Berichten unter `referenzanwendung/build/test-results/`. Damit ist A-5 erfüllt.

**Ist von `blf-policy`** auf `10c98f6ef`: 825 von 1208 Zeilen = 68,29 %, Untergrenze 65, kein Hinweis. Die neuen Fälle
führen Zeilen in `blf-model` aus (Parser und Tiefe), die Zahl von `blf-policy` ändert sich nicht. `SPEC-539` und
`untergrenzen.txt` sind seit dem Vorbericht unverändert.

**Mutationsproben** (eigene, Wegwerfkopie `git worktree add --detach ../open-iam-verify-343 10c98f6ef`, je Probe
`:blf-policy:test` mit `ModelPackageReadTest` und `ModelCaseReadTest`, offline, `MemoryMax=6G`, nacheinander, danach
entfernt). Basislauf: 42 Fälle grün. W1 und W2 prüfen die vom Implementer behauptete Äquivalenz der doppelten
Funktionsprüfung mit eigenen Ersetzungen, nicht mit seinen.

| Nr. | Stelle | Mutation | Ergebnis |
|---|---|---|---|
| W1 | `RulePackage.kt` · `expr` | unbekannte Operation statt Abweisung als `Expr.Call` mit gelesenen Argumenten | grün; äquivalent: `ModelPackageReader.predicateArguments` endet für jede Operation außerhalb von `POLICY_OPERATIONS` in `else -> false` und weist am Pfad der Bedingung ab |
| W2 | `ModelPackageReader.kt` · `predicateArguments` | `else -> true` | grün; äquivalent: Der Parser lässt allein `POLICY_OPERATIONS` durch, und jede davon hat in `callType` oder `predicateArguments` einen eigenen Zweig; `else` ist nach dem Parser unerreichbar |
| W3 | beide Stellen | W1 und W2 zusammen | rot: `Ausdruck mit unzulaessiger Funktion wird mit Regel abgewiesen` |
| W4 | `RulePackage.kt` · `expr` | Tiefe ab 0 statt ab 1 gezählt | rot: `Ausdruck tiefer als MAX_EXPRESSION_DEPTH wird mit Regel abgewiesen` |
| W5 | `ModelCaseReader.kt` · `roles` | doppelte Berechtigung angenommen | rot: `Rolle wird mit Berechtigungen Verantwortlichen und Zuordnung gelesen` |

W1 bis W3 bestätigen die Zeilen V7a bis V7c in §3 mit anderen Ersetzungen: Jede der beiden Prüfungen trägt die
Abweisung allein, der Fall fängt den Wegfall beider. Die beobachtbare Form ist dieselbe, weil beide am Pfad unter
`condition` abweisen; die Form des Feldpfads bleibt die Lücke aus §6.

## Abgleich mit der Definition of Done

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| Modellpaket: jede Abweisung mit Fehlercode | erfüllt | V-1 geschlossen; `ModelPackageReadTest` jetzt 22 Fälle |
| Prüffälle | erfüllt | `ModelCaseReadTest` 20 Fälle; V-2 geschlossen, H-3 übernommen |
| Untergrenze | erfüllt | unverändert 65 bei 68,29 % |
| Erwartungen aus Spezifikation und Lastenheft | erfüllt | beide neuen Fälle nennen `SPEC-384` Nr. 3 und `SPEC-186` bzw. `SPEC-460` Nr. 11 und `SPEC-006`; `matches` und die Grenze 32 stehen im Wortlaut; kein Fall hält eine Abweichung aus §6 fest |
| Mutationsproben | erfüllt | §3 mit V6 bis V7c, C22, C47b; W1 bis W5 bestätigen |
| Reiner Test-Slice | Diff erfüllt, Beleg in §7 offen | kein Hauptcode seit dem Start; Auflage A-1 des Vorberichts |
| `make gates`, drei Durchstiche | erfüllt | Läufe oben auf `10c98f6ef` |
| Review, Doku, Closure-Pflichten | wie im Vorbericht | Auflagen A-1 bis A-4 |

**DoD gegen „Ausdrücklich NICHT“.** Die neuen Fälle prüfen Abweisungen beim Lesen, keine Auswertung; sie liegen im
Quellsatz `test` von `blf-policy`. Kein Produktionscode, keine Testnaht. Ohne Befund an der DoD.

## Findings

Keine neuen Findings.

## Auflagen an die Closure

A-1 bis A-4 des Vorberichts gelten unverändert. Darüber hinaus:

- **A-6** — Die Liste der Lücken in §7 übernimmt den Stand von §6 nach `580d6447f`: „doppelte Berechtigung einer
  Rolle“ ist keine Lücke mehr, „`typeId` genau bei `OBJECT` und `NEW`“ bleibt eine.

A-5 ist mit den Läufen oben erfüllt.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

Ausgang des Vorberichts: V-1 und V-2 geschlossen, H-3 übernommen, H-1, H-2 und H-4 unverändert.

## Verdikt

**DoD erfüllt, soweit sie vor der Closure prüfbar ist; Merge-blockierend: nein.** Belegt auf `10c98f6ef` sind die
Liefer-Punkte Modellpaket und Prüffälle, die Untergrenze 65 nach der Sperrklinke, der reine Test-Diff, die
Mutationsproben, `make gates` und die drei Durchstiche. Offen bleiben allein die Closure-Pflichten in A-1 bis A-4 und
A-6.

**Übergabe:** an den Planner zur Closure. Dieser Bericht ersetzt kein Review; er prüft Zusage und Beleg, nicht den Diff
gegen Plan und Hard Rules.

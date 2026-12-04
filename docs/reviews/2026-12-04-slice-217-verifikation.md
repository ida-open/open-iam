# Review-Report: slice-217 — Verifikation (Modul 11) — 2026-12-04

**Review-Art:** Verifikation (Modul 11): Bau gegen Plan, DoD und Spezifikation. Das ist weder Review noch Validierung.

**Rolle und Kontext:** Verifier, gleiche Maschine, anderer Kontext (frischer Lauf). Ich übernehme weder die Einschätzung
des Implementers noch die des Reviewers. Gefahren und gelesen habe ich selbst; der Worktree `open-iam-slice-217` blieb
unverändert, alle Mutationen liefen in einer Wegwerfkopie.

**Gegenstand:** `slice-217`, Zweigspitze `84577777` (`origin/slice-217`), Merge-Basis mit `origin/main` `36473e8f`; der
Zweig liegt 23 Commits hinter `origin/main` (`6fd140db`). Grundlage ist der Review-Report
`docs/reviews/2026-12-04-slice-217-review.md` (0 HIGH, 1 MEDIUM, 2 LOW, 3 INFO). Einen zweiten Review-Lauf
gibt es nicht;
die Nacharbeit (Commits `d6a1f741`, `bb8390b7`, `7c82f81f`) habe ich deshalb Zeile für Zeile gelesen.

**Skill:** `.harness/skills/reviewer.md` (Urteilsgrundlage) · **Modell:** Sonnet 5.5 (`claude-sonnet-5-5`) ·
**Datum:** 2026-12-04

**Zitier-Form:** Kennung statt Adresse, Baseline-Stellen als Tag und Pfad (`v7.0.0` ·
`regelwerk/modul-11-verification.md`).

**Eingangs-Kontext:**

- Plan `slice-217` §1 bis §8, DoD §2; die Pläne `slice-216` und `slice-168` (`open/`)
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)
- [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)
- Spezifikation auf `origin/main`: `SPEC-348` Nr. 2, 4, 5, 8; `SPEC-346` Nr. 3; `SPEC-350`; `SPEC-239` Nr. 3 c);
  `SPEC-484` Nr. 1; `SPEC-428` Nr. 2 a); `SPEC-443` Nr. 5
- `AGENTS.md` §3.2, §3.7, §3.8, §4, §6

## Läufe dieser Verifikation

| Lauf | Ergebnis |
|---|---|
| `make gates` im Worktree auf `84577777` | Exit 0; `contract-test` 460 Fälle PASS, 0 FAIL (`blf-testing` 355, `open-iam-testing` 105); `solid-check` 0 Befunde; `stempel-probe` 45 Fälle, 0 anders als erwartet; `stempel-check` gültig. Arbeitsbaum danach sauber, kein Stempel geändert: Die Stempel der Spitze sind aktuell. Alle 42 Test-Stempel wurden übernommen, kein Test-Task fuhr neu |
| `make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg` | je Exit 0 (`durchstichTest`, `keycloakTest`, `ganzerWegTest` gelaufen, Ergebnisdateien von 20:09 bzw. 20:10) |
| `:blf-testing:test` in der Wegwerfkopie (Tree-Kopie von `84577777`) | grün; `PseudonymViolationTest` 479 Tests, 0 Fehler. Das ersetzt den übernommenen Stempel durch einen echten Lauf desselben Quelltexts |
| Mutationen (sechs, Wegwerfkopie, volles `:blf-testing:test`) | fünf rot, eine überlebt, siehe unten |
| Zeilenlänge, Konfliktmarker, Suppression | keine Kotlin-Zeile über 120 Zeichen; kein `<<<<<<<` außerhalb von `.harness/baseline` im Code (Treffer allein in älteren Reports, die das Muster zitieren); kein `@Suppress`/`noqa` im Diff |

**Mutationen.** Je eine Änderung am vertragskonformen Double, dann das volle Testmodul:

| Nr. | Änderung | Ergebnis |
|---|---|---|
| m1 | `MISMATCH` nimmt auch eine Identität derselben Person als zugeordnet an | rot (`ContractGateTest`) |
| m2 | die beim Anfordern festgehaltene Person fehlt im Vergleich | rot |
| m3 | die Berechtigung wird immer vor der Auflösung der Identität geprüft | rot (98 Fehlschläge) |
| m4 | der Stand des Handelnden trägt Identität und Person auch ohne eingebundene Identitätsverwaltung | **grün, überlebt** (F-1) |
| m5 | die Person im Stand des Handelnden ist die Kennung der Identität | rot |
| m6 | die Berechtigung vor der Auflösung auch ohne genannte Identität | rot (`MISMATCH_AFTER_PERMISSION` färbt nun andere Fälle) |

## DoD Punkt für Punkt gegen den Code

Die Kästchen setze ich nicht; das ist Sache des Implementers bei der Closure.

| DoD-Zeile | Befund | Beleg |
|---|---|---|
| `assign` trägt eine Person; zwei Principals derselben und einer anderen Person herstellbar | erfüllt | `ReidentificationFixture.assign(principal, assignment, identity = AssignedIdentity.of(principal))`; `006.19` baut zwei Principals einer `PERSON`, Dienstidentität mit Verantwortlichem, Wechsel des Verantwortlichen, andere Personen |
| Szenario zu `SPEC-348` Nr. 5 und eines zu `IDENTITY_CONTEXT_MISMATCH`, je rot gegen ein Double mit Verletzung; Teil-Vermerk von `006.15` nachgezogen | erfüllt | `006.19` mit 10 Verletzungen, `006.20` mit 20 (eine davon, `PERSON_ANY_ASSIGNED_DENIED`, färbt beide) (`PseudonymViolationTest` 479 Tests grün); `006.15` trägt keinen Vermerk zu Person und `MISMATCH` mehr, beide stehen im Vermerk von `006.19` bzw. `006.20` |
| `slice-168` nennt die Person in seiner Fixture-Pflicht | erfüllt | Absatz in `slice-168` §1: `assign` mit `AssignedIdentity`, Wechsel der Person einer Dienstidentität, genannte Identität im Sicherheitskontext |
| `make gates` grün | erfüllt | Exit 0 auf der Spitze, siehe oben |
| Review durchgeführt, Report liegt vor | Report liegt vor | `docs/reviews/2026-12-04-slice-217-review.md`; MEDIUM F-1 des Reviews ist behoben (unten); ein zweiter Lauf fehlt, ersetzt durch diese Prüfung der Nacharbeit |
| Doku-Update bei öffentlichem Vertrag | nicht berührt | `harness/README.md` unverändert; die Bindung von `make contract-test` ändert sich nicht |
| Closure-Notiz, Beobachtungs-Register, Ausgänge der Risiken aus §6, drei Paarungen | **offen** | §7 steht auf „offen bis zur Closure“; §6 hat keine Ausgänge; Register nicht fortgeschrieben. Das sind Closure-Pflichten, kein Mangel des Baus |

Die DoD sagt nichts zu, was „Benannt statt gebaut“ oder „Ausdrücklich NICHT“ ausschließt: Selbst-`REJECT`, Umsetzung im
Kern, Ereignisse und Audit, `G-217-1`, `G-217-2` und `MISMATCH` bei Wiederholung stehen dort und nicht in der DoD.

## Plan gegen Code

Die Tabelle von §3 stimmt mit dem Diff überein: `ErrorCode` und `ErrorCodeTest`, `ReidentificationFixture` mit
`AssignedIdentity`, `ReidentificationPersonScenarios` (neu, `006.19` und `.20`), `MemoryReidentification`,
`ReidentificationPeople` (neu), `ReidentificationPersonDefect` (neu), `PseudonymContracts`, `PseudonymViolationTest`,
`slice-168`, Stempel. `PseudonymDefect.kt` ist unverändert (597 Zeilen). `MemoryReidentification.kt` hat 585 von 600
Zeilen, wie der Plan sagt; der Review nannte 574, der Stand war vor der Nacharbeit. Zusätzlich im Diff und nicht in der
Tabelle von §3: der Absatz in `slice-216` (die Träger-Pflicht aus F-1 des Reviews, im Plan unter „Benannt statt gebaut“
genannt, keine Abweichung).

## Konformität mit der Spezifikation

| Stelle | Ergebnis |
|---|---|
| `SPEC-348` Nr. 2 (Bedingung) | `conditionPrecedesTheComparison`: nicht aktive Identität derselben Person, Ergebnis `ACCESS_DENIED`, Freigabe bleibt `REQUESTED`; die Bedingung geht dem Vergleich vor (`SPEC-239` Nr. 3 c)). Das Orakel verlangt nicht den Weg über Nr. 2 oder die Auflösung, beide Umsetzungen bestehen |
| `SPEC-348` Nr. 4 und 5 | `requestedBy`/`approvedBy` tragen Identität und Person; die drei Wege der Personen des Anfordernden (festgehalten, heutige der Identität, heutige der Zuordnung) haben je eine Verletzung; Dienstidentität trägt die Person ihres Verantwortlichen, auch bei Wechsel; Vergleich mit überschneidenden Personen. Nicht enger als der Wortlaut: `REJECT` prüft kein Fall |
| `SPEC-346` Nr. 3 b), e), f) | genannte fremde Identität ist `IDENTITY_CONTEXT_MISMATCH`, auch ohne Zeile und ohne Einbindung, auch bei einer Identität derselben Person; ohne Wirkung (Freigabe bleibt, `execute` bleibt möglich); nach `NOT_INITIALIZED`, vor der Berechtigung, nun an allen vier Operationen. Offen und als Lesart gekennzeichnet: Rangfolge gegen c) und d) (`G-217-1`); kein Fall nutzt eine nicht geführte oder nicht aktive Zeile mit fremder Identität |
| `SPEC-350` | Name und Stelle von `IDENTITY_CONTEXT_MISMATCH` stimmen (Tabelle 403 und Fehlercode-Tabelle); `ErrorCode` am Ende der Menge, `ErrorCodeTest` prüft Name und Meldung ohne Text |
| `SPEC-239` Nr. 3 c) | Reihenfolge Berechtigung, Zustand, Bedingung, Vier-Augen; Code `REIDENTIFICATION_DENIED`; `PERSON_BEFORE_CONDITION` färbt allein `006.19` |
| `SPEC-484` Nr. 1 | Das Double wendet den Personenvergleich auch auf `REJECT` an, strenger als die Spezifikation; kein Fall prüft es, der Vermerk von `006.19` nennt es, `slice-216` Punkt 6 trägt es |
| `SPEC-443` Nr. 5 | eine abgewiesene `request` zeichnet keine `commandId` auf; der Fall wiederholt `mm-1` mit anderem Inhalt |
| Spezifikation geändert | nein (`git diff origin/main -- spec` leer); Commit-Nachrichten nennen kein `SPEC-*`/`ARC-*` |

**Erwartungsmengen aus der Wirkung, sechs Verletzungen von Hand nachgerechnet:**

| Verletzung | Wirkung | Menge laut Test | Nachgerechnet |
|---|---|---|---|
| `PERSON_NO_PRINCIPAL_TODAY` | nur der dritte Weg in `everyPersonOfTheRequesterCounts` (Anfordernder zog auf `P3`) hängt an der heutigen Zuordnung | `.19` | stimmt; `006.20` vergleicht keine Personen derselben Zuordnung |
| `MISMATCH_REJECTS_ASSIGNED` | nur `acceptsTheAssignedIdentity` nennt die zugeordnete Identität; sonst nennt kein Szenario eine | `.20` | stimmt (`identityId` nutzen nur diese Szenarien) |
| `MISMATCH_BY_PERSON` | `svc-mm` (Dienstidentität mit Verantwortlichem `mine`) nennt `mine` | `.20` | stimmt |
| `ACTOR_PERSON_IS_IDENTITY` | `requester-a2` (Dienstidentität) trägt die Person ihres Verantwortlichen; für `PERSON` ist Kennung gleich Person | `.19` | stimmt |
| `PERSON_WRONG_CODE` | Abweisung derselben Person mit `ACCESS_DENIED`; Principal-Gleichheit antwortet vorher mit `DENIED`, nur `.19` hat zwei Principals einer Person | `.19` | stimmt |
| `MISMATCH_REQUEST_RECORDED` | die zweite `request` mit `mm-1` (anderer Inhalt) kollidiert nur in `.20` | `.20` | stimmt |

## Behebung der Befunde des Reviews

| Review | Behoben? | Beleg |
|---|---|---|
| F-1 (MEDIUM, Träger fehlen) | ja | Als Datei-Text: `slice-216` Punkte 5 (`G-217-1` mit Vorschlagstext) und 6 (Vergleich der Personen bei `REJECT`), DoD-Zeile ergänzt; `slice-168` §1 trägt `G-217-2` samt Prüfauftrag. `git diff origin/main...HEAD -- docs/plan/planning/open/` zeigt beide. Hinweis zu den Rändern: F-2 und F-3 unten |
| F-2 (LOW, Kopplung) | ja | `PseudonymViolationTest` führt Kopplungen im KDoc; Plan §3 hat den Absatz „Kopplungen der Verletzungen“ |
| F-3 (LOW, Reihenfolge an zwei von vier Operationen) | ja | `refusesAnotherIdentity` fährt `read`, `decide`, `execute` und `request` vor `READY` und ohne Zuordnung ohne Berechtigung; je Operation eigene Verletzung (`MISMATCH_READ_AFTER_PERMISSION` usw.), die Mengen stimmen (Lauf grün) |
| F-4 (INFO, Vermerk) | ja | `REJECT_OPEN` steht im Vermerk von `006.19` |
| F-5 (INFO, `Enum<*>`-Weiche) | nein, ohne Pflicht | `PseudonymContracts.run` unverändert (`defect as PseudonymDefect`) |
| F-6 (INFO, Dateigröße) | Vermerk im Plan | 585 von 600 Zeilen, Plan §3 nennt es |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | LOW | Dass `requestedBy` und `approvedBy` ohne eingebundene Identitätsverwaltung nur Aussteller und `principalId` tragen, hat weder Fall noch Verletzung; die Mutation, die den Stand auch ohne Einbindung mit Identität und Person füllt, bleibt grün. Der Plan führt es nicht unter „Benannt statt gebaut“, der Vermerk von `006.19` nennt allein die Person, nicht den Stand. | `SPEC-239` Nr. 3 c) letzter Satz, `SPEC-348` Nr. 4; `BEO-ALL/randwert-ohne-fall` | `ReidentificationPeople.kt` · „if (!bound \|\| row == null“ | ja — Mutation in Wegwerfkopie (m4), `:blf-testing:test` | Zusage des Doubles ohne Fall und ohne Verletzung |
| F-2 | INFO | `slice-216` trägt die zwei neuen Punkte, nennt im Kopf aber weiter „vier Lücken“ und „keine dieser vier Lücken“, und seine „Berührte Spec-Stellen“ führen `SPEC-346` und `SPEC-348` nicht, obwohl Punkt 5 `SPEC-346` Nr. 3 schärft. Die DoD-Zeile „Entscheid zu Punkt 6 steht im Double von `slice-217`“ zeigt auf einen Slice, der bei Start von `slice-216` in `done/` liegt; das Double ändert `slice-216`. | `BEO-ALL/spec-luecke-ohne-traeger`; Modul 5 §Ziel-Form: Slice | `slice-216-…md` · „Dazu zwei Punkte aus `slice-217`“; DoD erste Zeile | nein | Träger-Text nicht im Kopf des Trägers nachgezogen |
| F-3 | INFO | Der Prüfauftrag aus `G-217-2` („ob der Kern es herstellen kann, prüft dieser Slice“) steht in `slice-168` §1, nicht in dessen DoD; die DoD-Zeile zu `assign` verlangt allein, dass jedes Szenario grün bleibt. Ein Abschluss ohne diesen Fall wäre DoD-konform. | `BEO-ALL/spec-luecke-ohne-traeger` | `slice-168-…md` · „Ob der Kern es herstellen kann“ | nein | Träger ohne abnehmbare DoD-Zeile |
| F-4 | INFO | Das Double nimmt im Verwaltungskontext (ohne `tenantId`) eine genannte Identität an; `SPEC-346` Nr. 3 e) nennt dort `IDENTITY_CONTEXT_MISMATCH`. Das Double ist lockerer als die Spezifikation, kein Orakel verlangt etwas Engeres; kein Fall und kein Vermerk. | `SPEC-346` Nr. 3 e) | `ReidentificationPeople.kt` · „if (context.tenantId == null \|\| accepts“ | nein | Randlage der Spezifikation ohne Vermerk |
| F-5 | INFO | Der Zweig liegt 23 Commits hinter `origin/main`; keine Datei der Rückführung ist auf `main` geändert, aber `main` berührt `blf-testing` (Policy-Abfrage) und trägt eine ADR im Status Proposed zu den Mitteln des Aufrufers in den Vertragsfällen (auf `main`, nicht im Zweig). Die Läufe oben gelten für `84577777`, nicht für den Stand nach einem Merge. | `AGENTS.md` §6 (Beleg mit Commit) | `git rev-list --count HEAD..origin/main` | ja — `make gates` nach dem Merge | Beleg nicht auf dem Stand von `main` |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Plan-vs-Code, Tabelle §3 | geprüft, ohne Befund |
| Orakel gegen Spezifikation | geprüft, ohne Befund; kein Fall enger als `SPEC-348`/`SPEC-346`/`SPEC-239`, `REJECT` bleibt ohne Fall |
| `ErrorCode` `IDENTITY_CONTEXT_MISMATCH`, `ErrorCodeTest` | geprüft, ohne Befund |
| Erwartungsmengen aus der Wirkung | geprüft, ohne Befund (sechs von Hand, 479 Tests im Lauf) |
| Klassengrößen | geprüft, ohne Befund (585, 136, 95, 297, 397 Zeilen; `PseudonymDefect.kt` 597 unverändert) |
| Kommentare (`AGENTS.md` §3.7) | geprüft, ohne Befund; KDoc im Indikativ, keine verworfene Alternative |
| Stempel (`AGENTS.md` §3.8) | geprüft, ohne Befund; nur Läufe schreiben sie, Arbeitsbaum nach `make gates` sauber |
| Zahlen im Bestand (`AGENTS.md` §4) | geprüft, ohne Befund; keine Target-Zeile geändert; die Zahlen im Plan (`18 von 20`, `585 von 600`) stimmen mit dem Bestand |
| Zeilenlänge, Konfliktmarker, Suppression | geprüft, ohne Befund |
| Durchstiche ([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)) | geprüft, ohne Befund; alle drei Exit 0 auf dem Stand |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 4 |

**Finding-Klassen dieses Laufs:** Zusage des Doubles ohne Fall und ohne Verletzung · Träger-Text nicht im Kopf des
Trägers nachgezogen · Träger ohne abnehmbare DoD-Zeile · Randlage der Spezifikation ohne Vermerk · Beleg nicht auf dem
Stand von `main`

## Verdikt

**Merge-blockierend:** nein. Der Bau erfüllt die Liefer-Punkte der DoD (`assign` mit Person, `006.19` und `.20` mit
Verletzungen, `slice-168` nennt die Person), `make gates` und die drei Durchstiche sind grün, die Nacharbeit behebt F-1
bis F-4 und F-6 des Reviews. Offen sind die Pflichten der Closure (Closure-Notiz, Register, Ausgänge aus §6, drei
Paarungen) und der Beleg nach dem Merge mit `main` (F-5).

**Übergabe:** Findings gehen an den Planner; F-1 an den Implementer (ein Fall zum Stand ohne Einbindung oder ein Vermerk
in `006.19`), F-2 und F-3 an den Planner (Köpfe und DoD von `slice-216` und `slice-168`). Die **Finding-Klassen** gehen
in die Closure §7 und von dort in den Zähler. Dieser Bericht ersetzt keine Validierung.

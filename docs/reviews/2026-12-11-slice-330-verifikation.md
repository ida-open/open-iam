# Verifikation zu slice-330 — 2026-12-11

**Review-Art:** Verifikation gegen Definition of Done, Entscheidungen und Spezifikation (Plan gegen Code, Zusage gegen
Beleg).

**Gegenstand:** `slice-330`, Zweig `slice-330`, Basis `main` `be01da063`; verifizierter Stand `7d8ceb136`.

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

- slice-330 §1, §2, §3 (Plan des Laufs, Erreichbarkeit, Mutationstabelle E01 bis C16, Nachschau Q1 bis Q14), §6
  (Abweichungen A1 bis A4, Lücken L1 bis L5 in der Reihenfolge der Listen).
- `SPEC-382` Nr. 1 a) bis c), h), k), `SPEC-384` Nr. 7, `SPEC-385` Nr. 1 bis 11, `SPEC-388` Nr. 1 c) und Nr. 7,
  `SPEC-460` Nr. 7 und Nr. 10, `SPEC-041` d), e), i), `SPEC-539`.
- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
  [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation);
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7,
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7,
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a).
- `wave-011-testabdeckung` §5 (Mandanten-Schlüssel fest, Aufzählung je Glied, „Lücke“ erst ohne Wortlaut).
- Code-Review `2026-12-11-slice-330-code.md` (F-1 bis F-8) und Nachschau `2026-12-11-slice-330-code-r2.md` (R2-1 bis
  R2-4); R2-1 und R2-2 behoben in `4111811e0` und `2cce4f0c1`.
- Hauptcode gelesen: `TenantModelPolicy.kt`, `ModelEvaluation.kt`, `ModelPath.kt`, `ModelCaseState.kt` in
  `blf-policy`; `PolicyPort` und `PolicyModelCompiler` in `blf-api`.
- Sensor-Belege des Implementers: Ist-Absätze und Mutationstabellen in §3, Stempel in `7d8ceb136`. Die Sensoren unten
  hat der Verifier selbst gefahren.

---

## Eigene Läufe

Strikt nacheinander, `make gates` und die Durchstiche im Arbeitsbaum des Zweigs unter
`systemd-run --user --scope -p MemoryMax=12G`, die Mutationen in einer Wegwerfkopie unter `MemoryMax=6G`. Vor jedem
Durchstich zeigte `docker ps` keine fremden Durchstich-, PostgreSQL- oder Keycloak-Container; die Verifikation von
slice-322 lief vor dem ersten, ihre Container waren beendet. Nach jedem Lauf hatten die Skripte ihre Container
selbst entfernt.

| Lauf | Stand | Exit | Dauer | Fälle | Anmerkung |
|---|---|---|---|---|---|
| `make gates` | `7d8ceb136` | 0 | 109 s | — | Stempel von `blf-policy` übernommen, Stichprobe zweier anderer Einheiten `PASS`; kein Diff im Baum, also kein Stempel-Commit und kein zweiter Lauf; `.harness/state/gates-passed.head` = `7d8ceb136`. Das schwankende Bit in `blf-testing` (R2-3) trat nicht auf |
| `make durchstich` | `7d8ceb136` | 0 | 464 s | `durchstichTest` 378, 0 Fehlschläge, 0 Fehler, 0 ausgelassen | |
| `make durchstich-keycloak` | `7d8ceb136` | 0 | 64 s | `keycloakTest` 13, 0/0/0 | |
| `make durchstich-ganzer-weg` | `7d8ceb136` | 0 | 54 s | `ganzerWegTest` 1, 0/0/0 | |

Fallzahlen der Durchstiche aus den JUnit-Berichten unter `referenzanwendung/build/test-results/`.

**Ist von `blf-policy`** (Bericht von `make coverage-check` auf `7d8ceb136`): 923 von 1208 Zeilen = 76,41 %, Zweige
974 von 1509, Untergrenze 75, Abstand zum Ziel 3,6 Prozentpunkte, kein Hinweis auf eine höhere Untergrenze. Die Regel
nach [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 ergibt 75.
`tools/repo/coverage/untergrenzen.txt` und `SPEC-539` tragen beide `blf-policy 75`, die übrigen Einträge unverändert;
die Historie hat die Zeile vom 2026-12-11 ohne ADR- oder Slice-Kennung.

**Mutationsproben** (Wegwerfkopie `git worktree add --detach ../open-iam-ver330-mut 7d8ceb136` mit Kopien von
`.harness/state/bin` und `.harness/state/tools`, je Probe `:blf-policy:test` mit allen Klassen des Moduls, offline,
nacheinander, danach entfernt). Grundlauf grün. V-Proben sind eigene an Stellen, die keine Review-Runde geprobt hat;
die übrigen wiederholen Zeilen der Tabelle in §3 mit eigener Ersetzung.

| Probe | Stelle | Mutation | Ergebnis |
|---|---|---|---|
| V01 | `ModelPath.kt` · `count` | jede gezählte Seite bucht Aufwand (Nr. 5: „ohne sie zu prüfen“) | rot: `gepruefte Beziehungen zaehlen zum Aufwand`, `ein Paar wird je Seite hoechstens einmal erweitert` u. a. (5) |
| V02 | `ModelEvaluation.kt` · `ModelRules.decide` | zweiter Durchlauf übernimmt den Aufwand des ersten | rot: `ruhende Beziehung ohne Wirkung laesst ALLOW und Grenzen gelten je Durchlauf` |
| V03 | `ModelEvaluation.kt` · `ModelRules.decide` | Aufwand je Regel auf 0 | rot: `Aufwand zaehlt ueber alle Regeln der Entscheidung` u. a. (3) |
| V04 | `ModelEvaluation.kt` · `operation` | `and` wertet nach dem ersten `false` nicht weiter aus | **grün**; Proben-Fall rot, siehe V-1 |
| V05 | `ModelPath.kt` · `neighbors` | ruhende Beziehung im Durchlauf ohne sie bucht keinen Aufwand | **grün**, siehe V-4 |
| V06 | `ModelPath.kt` · `matchesProposed` | jede vorgeschlagene Beziehung bucht Aufwand, auch anderer Art | **grün**, siehe V-4 |
| V07 | `ModelEvaluation.kt` | `MAX_EFFORT` 9999 | rot: `Aufwand bis 10000 erlaubt und darueber Grenze` u. a. (6) |
| V08 | `ModelEvaluation.kt` | `MAX_VALUE_BYTES` 1048575 | rot: `Wertgroesse bis 1 MiB erlaubt und darueber Grenze`, `Liste von Texten misst die Summe ihrer Bytes` |
| V09 | `ModelPath.kt` | `MAX_DEPTH` 15 | rot: `Tiefe zaehlt beide Seiten wenn die Seite des Objekts zuletzt waechst`, `vorgeschlagene Beziehung zaehlt zur Tiefe` u. a. (5) |
| V10 | `ModelPath.kt` · `matchesProposed` | vorgeschlagene Beziehung mit Tiefe 2 | rot: `vorgeschlagene Beziehung zaehlt zur Tiefe` |
| V11 | `TenantModelPolicy.kt` | `MAX_DURATION_MILLIS` 1001 | rot: `Sicht mit Frist fuehrt die Entscheidung samt Katalog in der Frist aus` |
| V12 | `TenantModelPolicy.kt` · `checkCandidate` | Anfrage und Sicht der Prüffälle fest im Mandanten `t2` | grün; äquivalent: die Auswertung liest weder `PolicyRequest.tenantId` noch `ObjectInstance.tenantId`, die Sicht eines Prüffalls trägt allein dessen Ausgangslage |
| V13 | `TenantModelPolicy.kt` · `checkCandidate` | Geltungsraum der Installation als Mandant `t1` statt `ScopeViolation` | grün, siehe V-5 |
| T06 | `TenantModelPolicy.kt` | Geltungsraum der Anfrage fest `t1` | rot: `Modell eines Mandanten wirkt nur in ihm`, `fremde und unbekannte Kennung liefern dieselbe Entscheidung` |
| T12 | `TenantModelPolicy.kt` · `checkedActive` | Katalog fest mit Mandant `t1` gefragt | rot: `Modell eines Mandanten wirkt nur in ihm` |
| P20 | `ModelPath.kt` | Grenze ohne Tiefe der anderen Seite | rot: beide `Tiefe zaehlt beide Seiten …` |
| E66 | `ModelEvaluation.kt` · `matches` | `ALL_OF_TYPE` mit `resource.*` umgekehrt | rot: `ALL_OF_TYPE zaehlt Erlaubnisse ohne Weg und Ressource und Verbote mit ihnen` |
| E94 | `ModelEvaluation.kt` · `step` | Aufwand `>=` statt `>` | rot: `Aufwand bis 10000 erlaubt und darueber Grenze` u. a. (6) |
| C02 | `ModelCaseState.kt` · `relations` | Beziehung fest im Mandanten `t1` | rot: `relations liefert je Art und Ende nach relationId hinter after` |
| E80 | `ModelEvaluation.kt` · `operation` | Vergleich mit fehlendem Argument fehlend statt unbestimmt | grün wie in §3 (A1) |

Proben-Fall zu V04 (nicht eingecheckt, in der Wegwerfkopie): Modell aus `read_all` und einem Verbot mit
`and(eq(resource.name, "zu"), eq(resource.rank, 1))`, `rank` fehlt am Dokument. Erwartet nach `SPEC-385` Nr. 4
(„ohne Kurzschluss: Jeder genannte Wert zählt … Bei unbekannt trifft … ein Verbot zu“) ist `DENY`. Auf dem
unveränderten Stand grün, unter V04 rot (`ALLOW`).

## Abgleich mit der Definition of Done

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| Auswerten | teilweise | 29 Fälle in `ModelDecisionTest`, 21 in `ModelPathDecisionTest` zu `SPEC-385` Nr. 1 bis 9; [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) b) bis d) und g). Offen: V-1 (Kurzschluss von `and`); [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) siehe V-2 |
| Mandant | erfüllt | 15 Fälle in `TenantModelPolicyTest`, 4 in `ModelCaseStateTest`; zwei Mandanten mit gleichen Kennungen; Mandanten-Schlüssel von Anfrage, Katalog und Sicht fest gesetzt rot (T06, T12, C02; in §3 T04, T05, T27, C01); fehlendes Modell `DENY` ohne Stand nach `SPEC-384` Nr. 7 |
| Untergrenze | erfüllt | 76,41 % ergibt 75; beide Zeilen gleich (Pin in `make docs-check` grün im Gate-Lauf), Historie-Zeile vorhanden, kein Hinweis |
| Erwartungen aus Spezifikation und Lastenheft | erfüllt mit Auflage | Jeder der 69 Fälle nennt im KDoc eine `SPEC-*`- oder `LH-*`-Stelle (maschinell geprüft); R2-2 behoben. Das Klassen-KDoc von `ModelDecisionTest` widerspricht einem Fall (V-3) |
| Mutationsproben | nicht erfüllt | Tabellen in §3 mit E01 bis C16 und Q1 bis Q14; Stichprobe T06, T12, P20, E66, E94, C02, E80 bestätigt. Eine tragende Stelle ohne roten Fall (V-1); zwei grüne Teile ohne Nennung (V-4) |
| Reiner Test-Slice | Diff erfüllt, Beleg in §7 offen | `git diff be01da063 7d8ceb136 -- blf/core/blf-policy/src/main` ist leer; geänderte Pfade allein Testquellen, Plan, Reviews, `spec/specification.md` (`SPEC-539`, Historie), `untergrenzen.txt`, `stempel/`; keine Testnaht |
| `make gates`, drei Durchstiche | erfüllt | Läufe oben auf `7d8ceb136` |
| Review | erfüllt | zwei Reports; F-1 bis F-7 und R2-1, R2-2 behoben, Q1, Q7, Q8, Q13, Q14 laut §3 rot |
| Doku, Closure-Notiz, Register, Risiken, Paarungen | offen | Closure-Pflichten, Auflagen unten |

**DoD gegen „Ausdrücklich NICHT“ und benannte Grenzen.** Die Fälle liegen im Quellsatz `test`, kein Durchstich ersetzt
einen Fall, kein Hauptcode ändert sich, Wächter und Änderungsvergleich bleiben bei slice-331, die Zusammenfassungen
für `SPEC-386` sind mit Träger ausgenommen. Eine Zeile sagt mehr zu, als der Gegenstand trägt: DoD Punkt 1 nennt die
Kriterien von [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) (V-2).

**Abweichungen und Lücken in §6.** A1 bis A4 und L1 bis L5 am Wortlaut gelesen. A2 bis A4 sind Abweichungen, L1 bis L5
Lücken; keine Einordnung ist umzukehren. Zu A1 siehe V-6. Keiner der Fälle hält ein Ist gegen den Wortlaut fest: E80
bleibt grün, der Fall zum Ziel einer Relationsfrage lässt `DENY` und `FAILED` zu, die Fälle zum Stand setzen
`rejectedStand` vor dem Vergleich auf `null`. Jeder Punkt nennt als Träger einen Slice, den die Closure in `open/`
anlegt; angelegt ist noch keiner (Auflage A-2).

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | `SPEC-385` Nr. 4 sagt zu, dass eine Bedingung ohne Kurzschluss ausgewertet wird: „Jeder genannte Wert zählt“, und bei unbekannt trifft ein Verbot zu. Ein Fall belegt das allein für `or` unter einer Erlaubnis. Für `and` gibt es keinen: Wertet `and` nach dem ersten `false` nicht weiter aus (V04), bleiben alle Fälle grün. Ein Verbot `and(eq(name, "zu"), eq(rank, 1))` mit fehlendem `rank` trifft dann nicht mehr zu, und die Entscheidung wird `ALLOW` statt `DENY` (Proben-Fall). Das ist ein Glied der Aufzählung, an dem ein Verbot ohne Fall ausfällt. | DoD-Zeile „Mutationsproben“; `wave-011-testabdeckung` §5 (Aufzählung je Glied); `SPEC-460` Nr. 10 b) | `ModelEvaluation.kt` · »val args = expr.args.map(::evaluate)«; `ModelDecisionTest.kt` · »allowedIf(op("or", eq(name, text("offen")), eq(rank, integer("1"))))« | ja: Mutation V04, `:blf-policy:test` | Glied einer Bedingung ohne roten Fall |
| V-2 | MEDIUM | DoD Punkt 1 sagt Fälle zu den Kriterien Happy, Boundary und Negative von [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) zu. Der Gegenstand bietet weder Erklärung noch Liste: `PolicyPort` führt `decide`, `decideBatch`, `decideInstallation`, `deleteTenant`. Kein Fall nennt [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen). Allein b) ist erreichbar, und der Fall `decideBatch gleicht decide je Anfrage in der Reihenfolge` belegt dessen erste Hälfte unter `SPEC-382` Nr. 1 a). Die zweite Hälfte („eine, die sich nicht treffen lässt, ist als verweigert mit ihrer Fehlerkennung ausgewiesen“) bleibt ohne Fall. §3 nennt für `TenantModelPolicyTest` [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) b), die Fälle nennen es nicht. | Rolle Verifier: DoD gegen Gegenstand; Register `BEO-ALL/dod-sagt-ungebautes-zu` | Plan §2 · »Kriterien Happy, Boundary und Negative von … [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen)«; `TenantModelPolicyTest.kt` · »SPEC-382 Nr. 1 a): `decideBatch` liefert je Anfrage« | ja: die Suche nach der Kennung in den Testquellen von `blf-policy` findet nichts | DoD sagt zu, was der Gegenstand nicht trägt |
| V-3 | LOW | Das Klassen-KDoc von `ModelDecisionTest` sagt „Die Quellen `principal.*` sind hier nicht geprüft“. Seit `4111811e0` prüft die Klasse aber `ohne principal ist eine Bedingung mit principal unbekannt`. Die Korrektur zu R2-1 hat den Fall ergänzt und das KDoc stehen lassen. | AGENTS.md §3.7 („Ein Kommentar sagt nur, was die Stelle darunter hat“) | `ModelDecisionTest.kt` · »Die Quellen `principal.*` sind hier nicht geprüft« | nein | Kommentar sagt anderes als der Code |
| V-4 | INFO | Zwei grüne Proben am Aufwand, die §3 und §6 nicht nennen: Eine ruhende Beziehung bucht auch im Durchlauf ohne die ruhenden Aufwand (V05), und eine vorgeschlagene Beziehung anderer Art bucht keinen (V06). `SPEC-385` Nr. 6 zählt „jede geprüfte Beziehung“, Nr. 9 wertet „ohne die ruhenden“ aus. Ob eine ruhende Beziehung im Durchlauf ohne sie und eine vorgeschlagene anderer Art als geprüft gelten, legt der Wortlaut nicht fest. | DoD-Zeile „Mutationsproben“ (grüner Teil: Fall oder Spec-Lücke in §7) | `ModelPath.kt` · »effort()« in `neighbors` und `matchesProposed` | ja: Mutationen V05, V06 | grüne Mutation ohne Nennung im Plan |
| V-5 | INFO | `checkCandidate` im Geltungsraum der Installation wirft `ScopeViolation`; `SPEC-388` Nr. 1 c) mit dem Vertragsfall `ISO-01` sagt dort einen Bericht zu. Kein Fall hält das Ist fest (V13 grün). Den Träger nennt slice-294: Das Installationsmodell bleibt bei Wave 005. §3 nennt ihn allein für `decideInstallation`. | `SPEC-388` Nr. 1 c) | `TenantModelPolicy.kt` · »(scope as? TransactionScope.Tenant)?.tenantId ?: throw ScopeViolation()« | ja: Mutation V13 | Abweichung mit Träger außerhalb des Plans |
| V-6 | INFO | A1 hängt an der Lesart von `SPEC-385` Nr. 4: „einen fehlenden Wert … braucht außerhalb von `exists`, `isNull` und `coalesce`“. Liest man „außerhalb“ als „nicht darin geschachtelt“, gilt `SPEC-460` Nr. 10 a), und der Code weicht ab, wie §6 sagt. Liest man es als „von einer anderen Funktion gebraucht“, ist der Code konform. Die erste Lesart passt zu Nr. 10 a) und c). Der Träger nennt die Lesart, bevor er den Code angleicht. | `SPEC-385` Nr. 4; `SPEC-460` Nr. 10 | Plan §6 · »Funktion mit fehlendem Argument« | nein: Einordnung | Lesart der Abweichung offen |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-policy/src/main/` | unverändert gegen `be01da063`; keine Testnaht |
| Untergrenzen | keine sinkt; allein `blf-policy` 65 auf 75 |
| Mandanten-Schlüssel | Anfrage (T06), Katalog (T12), Beziehung der Sicht (C02) fest gesetzt: rot. In `checkCandidate` äquivalent (V12) |
| Aufwandsbuchung | Zählen ohne Prüfen (V01), je Durchlauf (V02), über alle Regeln (V03), Grenze um eins (V07, E94): rot. Offen: V-1, V-4 |
| Grenzwerte | `POLICY_MAX_EFFORT` (V07), `ENGINE_MAX_VALUE_BYTES` (V08), `POLICY_MAX_DEPTH` (V09, P20), Tiefe der vorgeschlagenen Beziehung (V10), `POLICY_MAX_DURATION` (V11): rot |
| KDocs | 69 Fälle, jeder mit `SPEC-*`- oder `LH-*`-Stelle; R2-2 trägt jetzt `SPEC-382` Nr. 1 k) |
| Kein Ist als Soll | A1 bis A4 ohne festschreibenden Fall; E80, V12, V13 grün |
| Commits | 15 Commits, jeder nennt `slice-330`, keiner eine `SPEC-*`- oder `ARC-*`-Kennung; kein `git mv` |
| `stempel/` | Stempel aus Gate-Läufen; der Gate-Lauf der Verifikation schreibt keinen neuen |

## Auflagen an die Closure

- **A-1** — V-1 vor der Closure schließen: ein Fall mit `and` aus falschem Glied und fehlendem Wert unter einem
  Verbot (`SPEC-385` Nr. 4), rot unter V04, die Probe in der Tabelle von §3.
- **A-2** — Die Closure legt die Träger aus §6 in `open/` an (A1 bis A4, L1 bis L5) oder ordnet sie bestehenden
  Slices zu (slice-360, slice-364). Zu A1 nennt der Träger die Lesart (V-6).
- **A-3** — V-2: Der Planner engt DoD Punkt 1 auf
  [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) b) ein und begründet, dass Erklärung
  und Liste nicht im Gegenstand liegen, oder nennt einen Träger dafür. Der Fall zu `decideBatch` nennt
  [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) b) und deckt dessen zweite Hälfte (eine
  Entscheidung `FAILED` in der Liste). Die Einengung gehört vor den Haken, nicht in die Closure-Notiz danach.
- **A-4** — V-3: Das Klassen-KDoc von `ModelDecisionTest` nennt den Fall zu `principal.*` oder lässt den Satz weg.
- **A-5** — V-4: §6 nennt beide Ränder als Lücke mit Träger; V-5: §3 nennt Wave 005 auch für `check` und
  `checkCandidate` im Installationskontext.
- **A-6** — §7 belegt den reinen Test-Slice mit `git diff --stat` vom Start- bis zum Closure-Commit. Die in §3
  genannten Zweig-Commits (F-8, R2-4) erreichen `main` nur durch einen Fast-Forward. Nach einem Rebase gilt
  AGENTS.md §6 („Ein Beleg mit Commit …“).
- **A-7** — Die Finding-Klassen dieses Berichts gehen in die Closure-Notiz §7; V-2 zählt im Register unter
  `BEO-ALL/dod-sagt-ungebautes-zu`.
- **A-8** — Nach A-1, A-3 und A-4 läuft `make gates` auf dem neuen Stand. Die Durchstiche laufen nicht erneut, wenn
  sich allein Testquellen von `blf-policy`, Plan und Stempel ändern.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 1 |
| INFO | 3 |

**Finding-Klassen dieses Laufs:** Glied einer Bedingung ohne roten Fall · DoD sagt zu, was der Gegenstand nicht
trägt · Kommentar sagt anderes als der Code · grüne Mutation ohne Nennung im Plan · Abweichung mit Träger außerhalb
des Plans · Lesart der Abweichung offen

## Verdikt

**DoD nicht erfüllt; Merge-blockierend: ja.** Blockierend sind V-1 und V-2 (MEDIUM). V-1: Die Zusage
„ohne Kurzschluss“ aus `SPEC-385` Nr. 4 hat für `and` keinen roten Fall, und ihr Bruch lässt ein Verbot ausfallen.
V-2: DoD Punkt 1 sagt Kriterien von [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) zu,
die der Gegenstand nicht trägt. Belegt auf `7d8ceb136` sind der Liefer-Punkt Mandant, die Untergrenze 75 nach der
Sperrklinke, der reine Test-Diff, `make gates` und die drei Durchstiche nach
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a). Die Grenzwerte und die
Aufwandsbuchung tragen ihre Fälle.

**Übergabe:** V-1, V-3 und A-5 an den Implementer, V-2 an den Planner. Nach A-1, A-3 und A-4 genügt eine
Nachverifikation dieser Punkte mit `make gates`. Dieser Bericht ersetzt kein Review: Er prüft Zusage und Beleg, nicht
den Diff gegen Plan und Hard Rules.

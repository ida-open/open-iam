# Verifikation zu slice-329 — 2026-12-11

**Review-Art:** Verifikation gegen Definition of Done, Entscheidungen und Spezifikation, mit Plan-vs-Code-Diff.

**Gegenstand:** `slice-329`, Zweig `slice-329`. Startstand `8e263ac7f`, Kopf des Zweigs vor dem Merge `6ea93c264`,
Merge von `main` (`9a47d8c42`) als `95b383828`, verifizierter Stand `69906a60a` (Stempel dieses Laufs auf dem Merge).
Netto gegen `main` berührt: sechs Testdateien in vier Modulen, `CatalogFixture`, `spec/specification.md` (`SPEC-539`,
eine Historie-Zeile), `tools/repo/coverage/untergrenzen.txt`, Plan, zwei Reviews, `stempel/`.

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

- Plan `slice-329` §1 bis §6 (DoD in §2, Mutationstabelle und Grenzen in §3, Spec-Lücken in §6); §7 ist leer.
- [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) (`Accepted`),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7,
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md).
- [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog),
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen); `SPEC-336` Nr. 1
  bis 5, `SPEC-460` Nr. 4 bis 10, `SPEC-308` Nr. 1 b), `SPEC-463` Nr. 3, `SPEC-359` Nr. 6 und 10, `SPEC-445`,
  `SPEC-538`, `SPEC-539`.
- Reviews `2026-12-11-slice-329-code.md` und `-code-r2.md`. R2-1 und R2-2 behoben in `348a04cb4`. R2-3 (Träger der
  Sperre `ordered`) und F-3 (Spec-Lücken als Slices in `open/`) übernimmt die Closure; hier als Auflagen geführt, nicht
  als Mangel des Codes.
- Sensor-Belege des Implementers: Mutationstabelle in §3 (Wegwerfkopien auf `9e82f5738` und `cf71b3df4`, beide
  Vorfahren des verifizierten Stands); ein Gate-Nachweis auf `6ea93c264`. Für den Merge-Stand lag kein Beleg vor; alle
  Sensoren unten hat der Verifier selbst gefahren.
- AGENTS.md §3.1 bis §3.9, §4, §6.

---

## Eigene Läufe

Strikt nacheinander im Arbeitsbaum des Zweigs, je unter `systemd-run --user --scope -p MemoryMax=12G`. Vor jedem
Durchstich zeigte `docker ps` keinen fremden Container mit Durchstich- oder Keycloak-Bezug (allein die Registry von
k3d); nach jedem Lauf hatten die Skripte ihre Container selbst entfernt.

| Lauf | Stand | Exit | Dauer | Fälle | Anmerkung |
|---|---|---|---|---|---|
| `make gates` | `95b383828` | 0 | — | — | schreibt 30 Dateien unter `stempel/` neu (Einheiten, deren Eingang der Merge änderte), alle übrigen übernommen; committet als `69906a60a` (slice-329, [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md)) |
| `make gates` | `69906a60a` | 0 | — | — | 48 Einheiten übernommen, kein Diff unter `stempel/`; `.harness/state/gates-passed.head` = `69906a60a`; `coverage-check` 22 Module, 0 unter der Untergrenze, 21 Messdateien; `stempel-check` gültig |
| `make durchstich` | `69906a60a` | 0 | 483 s | `durchstichTest` 372, 0 Fehlschläge, 0 Fehler, 0 ausgelassen | |
| `make durchstich-keycloak` | `69906a60a` | 0 | 65 s | `keycloakTest` 13, 0/0/0 | |
| `make durchstich-ganzer-weg` | `69906a60a` | 0 | 61 s | `ganzerWegTest` 1, 0/0/0 | |

Fallzahlen aus den JUnit-Berichten unter `referenzanwendung/build/test-results/`. Kein Lauf rot, kein Neulauf. Der Diff
ändert Dateien außerhalb von `docs/`, `spec/` und `stempel/`, die kein Markdown sind (`src/test/` in vier Modulen,
`tools/repo/coverage/untergrenzen.txt`); der Beleg nach
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) ist Pflicht, und
[ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 5 bestätigt das für reine Test-Diffs. Die drei
Läufe oben sind der Beleg.

**Ist je Modul** (Bericht unter `build/reports/coverage-check`, Lauf auf `69906a60a`):

| Modul | Zeilen | Ist | Untergrenze | Regel nach `SPEC-539` | Ziel 80 % |
|---|---|---|---|---|---|
| `blf-catalog` | 1228/1350 | 90,9 % | 90 | 90 | erreicht |
| `blf-model` | 1223/1394 | 87,7 % | 85 | 85 | erreicht |
| `open-iam-api` | 700/846 | 82,7 % | 80 | 80 | erreicht |
| `open-iam-domain` | 38/38 | 100,0 % | 95 | 95 | erreicht |

Für keines der vier Module meldet `make coverage-check` einen Hinweis auf eine höhere Untergrenze. Hinweise gibt es
für `open-iam-access` (Regel 60, Untergrenze 55) und `open-iam-identity` (Regel 10, Untergrenze 5); beide liegen
außerhalb dieses Slice (H-1).

**`SPEC-539` gegen `untergrenzen.txt`:** Die Zeile `untergrenzen: …` in `tools/repo/coverage/untergrenzen.txt` und
der Wert von `SPEC-539` sind Zeichen für Zeichen gleich (`diff` ohne Ausgabe; die zweite Fundstelle in der
Spezifikation ist die Form `untergrenzen: <Eintrag>, …`). Alle 22 Einträge stimmen, auch die vier angehobenen
(`blf-catalog` 90, `blf-model` 85, `open-iam-api` 80, `open-iam-domain` 95). Die Auflösung des Merge-Konflikts ist
damit korrekt; `SPEC-538` gleicht `main`, die Historie trägt beide Seiten, die Zeile dieses Slice ohne ADR, Slice oder
Commit.

**Mutationsproben** (eigene, in der Wegwerfkopie `git worktree add --detach ../open-iam-verify-329 69906a60a` mit
kopiertem `.harness/state/bin` und `.harness/state/tools`, je Probe allein der Test-Task des Moduls über den
Gradle-Wrapper mit den gepinnten JDKs, offline, `MemoryMax=6G`, nacheinander; danach mit
`git worktree remove --force` entfernt). Gewählt nach den Mutationen, die §3 als geplant nennt („Unterschriftsprüfung
immer wahr; Allowlist ignoriert den Mandanten; Rundung vertauscht“), soweit die Tabelle sie nicht schon ausweist:

| Nr. | Stelle | Mutation | Ergebnis |
|---|---|---|---|
| M1 | `PackageApprovals.verified` | immer `true` | rot: 11 Fälle, darunter `UebernommeneAllowlistTest` · gespeicherte Unterschrift mit anderer `keyId` oder anderem Principal |
| M2 | `TenantAllowlist.canActivate` | `activationBlocked.isEmpty()` statt `tenantId !in activationBlocked` | **grün** (151 Fälle von `:blf-catalog:test`) — V-1 |
| M2b | `TenantAllowlist.apply` | `activationBlocked.clear()` statt `remove(tenant.tenantId)` | **grün** — V-1 |
| M3 | `PackageApprovals.checkBinding` | Glied `received.scope != TransactionScope.Tenant(tenantId)` entfernt | rot: `FreigabenachweisTest` (Bindung gegen die Schlüsselhistorie) |
| M5 | `NumericExpressions`, `round` | `HALF_EVEN` statt `HALF_UP` | rot: »round, floor, ceil und abs« |
| M6 | `NumericExpressions`, `div` | `HALF_DOWN` statt `HALF_UP` | rot: »div rundet auf 18 Stellen von null weg …« |

## Was der Diff ändert

`git diff --name-only 8e263ac7f 6ea93c264` und `git diff --name-only 9a47d8c42 69906a60a` ergeben dieselbe Liste
außerhalb von `stempel/`:

| Bereich | Netto gegen `main` |
|---|---|
| `blf/core/blf-catalog/src/test/` | `TenantAllowlistTest` und `UebernommeneAllowlistTest` neu; `CatalogFixture` (`descending`, `staleReads`) |
| `blf/testing/blf-model-tests/src/test/` | `NumericExpressionsTest` und `AuditStoredGroupsTest` neu |
| `iam/ports/open-iam-api/src/test/` | `SourcePortTypesTest` neu |
| `iam/domain/open-iam-domain/src/test/` | `RoleOwnerPrincipalTest` neu |
| `spec/specification.md` | `SPEC-539` (vier Werte), eine Historie-Zeile |
| `tools/repo/coverage/untergrenzen.txt` | dieselben vier Werte |
| `docs/plan/planning/in-progress/`, `docs/reviews/` | Plan, zwei Reviews |
| `stempel/` | Stempel und Messdateien, allein in Stempel-Commits |

**Hauptcode:** `git diff 8e263ac7f 6ea93c264 -- '*/src/main/*'` und `git diff 9a47d8c42 69906a60a -- '*/src/main/*'`
sind leer. Was der Merge unter `src/main/` mitbringt, gleicht `main`; der Slice selbst ändert keinen Hauptcode, und
keine Testnaht war nötig (§3).

## Abgleich mit der Definition of Done

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| Katalog: Fälle zu Happy, Boundary, Negative aus [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) und [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), darunter abgewiesene Unterschrift und fremder Mandant | erfüllt | `TenantAllowlistTest` (20 Fälle) und `UebernommeneAllowlistTest` (6); abgewiesene Unterschrift: »ein nach der Entgegennahme entfernter Schluessel traegt die Aktivierung nicht«, »die Liste eines fremden Mandanten traegt keine Unterschrift«; fremder Mandant: »der Stand eines Mandanten gilt nicht fuer einen fremden Mandanten«. `RulePackageCatalog` über den Katalog, `AllowlistRecords`, `ApprovalKeys`, `Ed25519PublicPoint` über die Übernahme. |
| Modell: `NumericExpressions`, `Audit*Supplement`, `AuditJson` mit Fällen zu `SPEC-460` und `SPEC-123`, in `blf-model-tests` | erfüllt | `NumericExpressionsTest` (16), `AuditStoredGroupsTest` (7), beide in `blf-model-tests`; Ist von `blf-model` 87,7 % misst diese Einheit |
| IAM-Ports: `SourcePort` mit Sichten und kleineren Typen, `RoleOwnerPrincipal`, zu [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) und [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) | erfüllt | `SourcePortTypesTest` (9), `RoleOwnerPrincipalTest` (5). Stichprobe: die Mengen aus `SPEC-359` Nr. 6 (7 + 10 + 5 = 22 Namen) gleichen dem Fall Wert für Wert |
| Untergrenze nach [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7, beide gleich, Historie, kein Hinweis, mindestens 80 % und Untergrenze 80 | erfüllt | Tabelle „Ist je Modul“ und Abgleich `SPEC-539` oben; alle vier ≥ 80 % mit Untergrenze ≥ 80 |
| Erwartungen aus Spezifikation und Lastenheft; jeder Fall nennt im KDoc `LH-*` oder `SPEC-*`; keine Erwartung aus dem Ist | teilweise | Skript über alle 63 neuen `@Test`: 62 nennen eine `SPEC-*`- oder `LH-*`-Stelle, einer nicht (V-2). `RoleOwnerPrincipalTest` sagt selbst, dass `null` statt Wurf „die Erwartung aus dem Ist“ ist (V-3). Stichprobe `SPEC-460` Nr. 6, 7 a), 7 b), 10 gegen `div`, `round`, `floor`, `ceil`, `min`/`max`, `toNumber`: Erwartungen folgen dem Wortlaut (etwa `round(2.5, 0)` ist `DECIMAL` nach der Tabelle der Signaturen); `SPEC-445` (5 Versuche) gegen den CONFLICT-Fall: stimmt |
| Mutationsproben je Teil einer tragenden Bedingung, eigener Arbeitsbaum, Tabelle in §3; grüne Teile mit Fall oder als Spec-Lücke in §7 | teilweise | Tabelle in §3 mit Stand der Kopien; M1, M3, M5, M6 bestätigen sie. Der Mandantenbezug der Aktivierungssperre bleibt unter M2 und M2b grün, obwohl `SPEC-336` Nr. 5 ihn zusagt (V-1) |
| Reiner Test-Slice, belegt in §7 mit `git diff --stat` | Diff erfüllt, Beleg in §7 offen | „Was der Diff ändert“ oben; §7 ist leer (Auflage A-1) |
| `make gates` grün; drei Durchstiche nach [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) | erfüllt | eigene Läufe auf `69906a60a`, je Exit 0 |
| Review | erfüllt | zwei Code-Reviews; r2 „Merge-blockierend: nein“ |
| Doku-Update bei öffentlichem Vertrag | entfällt | kein öffentlicher Vertrag berührt; `harness/README.md` §Sensors bleibt richtig, weil sich nicht ändert, was ein Target fährt |
| Closure-Notiz, Register, Risiken, Paarungen | nicht Gegenstand | Closure-Pflichten; Auflagen A-1 bis A-4 |

**DoD gegen „Ausdrücklich NICHT“ und die Grenzen der Vorgänger.** Keine DoD-Zeile sagt zu, was §1 ausschließt: keine
verlangt Durchstich-Tests als Ersatz, Produktionscode über Testnähte hinaus oder Fälle allein für die Prozentzahl. Die
Zeile „Untergrenze“ lässt mit „oder §7 nennt die Spec-Lücke“ den Weg offen, den §1 („kein Fall gegen die
Spezifikation“) verlangt. Die Grenzen aus slice-328 und der Welle (Ziel allein an `make test`, Durchstiche zählen
nicht, Pflichtlauf bleibt) hält die DoD wörtlich. Die Zahl der Liefer-Punkte, die mit dem Umfang wachsen, ist drei
(Katalog, Modell, IAM-Ports); die übrigen Zeilen sind Bedingungen an diese drei. Ohne Befund an der DoD selbst.

## Entscheidungs-Konformität

| Entscheidung | Code und Dokumente |
|---|---|
| [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 1 bis 3 | Ziel und Untergrenzen an `make test` gemessen; alle Fälle im Quellsatz `test`; kein Wert aus `make durchstich-abdeckung` in den Untergrenzen |
| [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 5, [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) | drei Durchstiche auf dem verifizierten Stand gefahren, obwohl der Diff allein Tests und Untergrenzen ändert |
| [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 | vier Werte nach der Regel aus dem Ist (Tabelle oben) |
| AGENTS.md §3.2 | kein `@Suppress` in den neuen Testdateien |
| AGENTS.md §3.6 | keine Untergrenze gesenkt |
| AGENTS.md §3.8 | Stempel allein in Stempel-Commits (`987d426da`, `6ea93c264`, `69906a60a`); der zweite Lauf auf HEAD schreibt nichts fort |
| AGENTS.md §3.9 | gleiche Werte über zwei Kodierungen: `1.0` gleich `1` bei Zahlen, `é` gegen `e` + U+0301 bei Text, zweite Kodierung eines P-256-Punkts abgewiesen |
| AGENTS.md §6, Beleg mit Commit | `9e82f5738`, `cf71b3df4` und `69906a60a` sind Vorfahren des Zweigs, der per Merge nach `main` geht |
| Commit-Messages | jede nennt `slice-329` und `LH-*` oder `ADR-*`; keine nennt `SPEC-*` oder `ARC-*` |

## Plan-vs-Code-Diff

| Plan §3 | Diff | Abweichung |
|---|---|---|
| TenantAllowlistTest, UebernommeneAllowlistTest, CatalogFixture | ja | — |
| NumericExpressionsTest | ja | — |
| AuditStoredGroupsTest statt Änderungen an AuditSupplementTest und AuditJsonTest | ja | in §3 vermerkt |
| SourcePortTypesTest, RoleOwnerPrincipalTest | ja | — |
| `SPEC-539`, Historie, `untergrenzen.txt` | ja | — |
| `stempel/` | ja | — |
| Gegenstand `RulePackageReader` (45 Zeilen, §3 Ausgangsliste) | kein Fall | keine Abweichung: §3 nennt die Liste „Ausgang, nicht die Grenze“, und keine DoD-Zeile nennt die Klasse |
| Testnähte: keine | keine | — |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Die Aktivierungssperre nach gescheiterter Übernahme gilt nach `SPEC-336` Nr. 5 „im Mandanten“; kein Fall prüft das. Sperre für alle Mandanten (M2) und Freigabe für alle Mandanten nach Erfolg in einem (M2b) bleiben unter allen 151 Fällen von `:blf-catalog:test` grün. Die DoD-Zeile Mutationsproben ist damit nicht erfüllt; eine Spec-Lücke liegt nicht vor. | slice-329 §2 Mutationsproben; `SPEC-336` Nr. 5; [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) | `TenantAllowlist.kt` · »tenantId !in activationBlocked«, »activationBlocked.remove(tenant.tenantId)« | ja — Mutation M2 in der Wegwerfkopie, Test-Task `:blf-catalog:test` | Mandantenbezug einer Sperre ohne Fall |
| V-2 | LOW | Ein Fall nennt im KDoc allein RFC 8785, keine `SPEC-*`- oder `LH-*`-Stelle. | slice-329 §2 Erwartungen | `RoleOwnerPrincipalTest.kt` · »RFC 8785 verlangt wohlgeformten Text« | ja — Abgleich KDoc je `@Test` | Fall ohne Stelle im KDoc |
| V-3 | LOW | Das Klassen-KDoc nennt `null` statt Wurf „die Erwartung aus dem Ist, keine Zusage der Spezifikation“; die Fälle prüfen es mit `assertNull`. Die DoD schließt Erwartungen aus dem Ist aus; §3 verlangt für eine Stelle ohne Zusage keinen Fall, sondern eine Spec-Lücke mit Träger in §7. | slice-329 §2 Erwartungen, §3 | `RoleOwnerPrincipalTest.kt` · »ist die Erwartung aus dem Ist« | nein | Erwartung aus dem Ist offen eingeräumt |
| H-1 | INFO | `make coverage-check` meldet auf dem Merge-Stand Hinweise für `open-iam-access` (Regel 60, Untergrenze 55) und `open-iam-identity` (Regel 10, Untergrenze 5). Beide Module sind nicht Gegenstand von slice-329; der Hinweis hängt am Stand von `main`. | `SPEC-539` | Ausgabe von `make gates` · »nach der Regel waere die Untergrenze 60 %« | ja — `make coverage-check` | — |

## Auflagen an die Closure

- **A-1** — §7 belegt den reinen Test-Slice mit `git diff --stat` vom Start- bis zum Closure-Commit (DoD-Zeile 7).
- **A-2 (F-3 des Code-Reviews)** — Spec-Lücke 1 (Ed25519-Untergruppe) und Spec-Lücke 2 (Felder des abgewiesenen
  `ALLOWLIST_CHANGE`) aus §6 bekommen je einen Slice in `open/`, und §7 nennt ihre Kennungen. Kommt V-3 als Lücke
  dorthin statt in einen geänderten Fall, gilt dasselbe für sie.
- **A-3 (R2-3 des Code-Reviews)** — Der Träger der Sperre `ordered` in §3 nennt die Stelle in wave-004-kern, die die
  Reihenfolge von Übernahme und Aktivierung desselben Mandanten trägt, nicht den Versionsschutz der konkurrierenden
  Übernahme; fehlt eine solche Stelle, legt die Closure einen Träger an.
- **A-4** — Risiken aus §6 mit Ausgang, Register fortgeschrieben, Finding-Klassen beider Reviews und dieses Berichts in
  §7.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 2 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Mandantenbezug einer Sperre ohne Fall · Fall ohne Stelle im KDoc · Erwartung aus dem
Ist offen eingeräumt

## Verdikt

**DoD nicht vollständig erfüllt; Merge-blockierend: ja, bis V-1 geschlossen ist.** Die Liefer-Punkte Katalog, Modell
und IAM-Ports, die Untergrenzen, der reine Test-Diff, `make gates` und die drei Durchstiche sind auf `69906a60a`
belegt. Offen ist die DoD-Zeile Mutationsproben: `SPEC-336` Nr. 5 sagt den Mandantenbezug der Aktivierungssperre zu,
und zwei Mutationen daran bleiben grün (V-1). Ein Fall dafür ändert allein `src/test/`. Danach laufen `make gates` und
nach [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) die drei Durchstiche
erneut auf dem neuen Stand. V-2 und V-3 blockieren nicht. Sie gehören in denselben Nachzug oder als benannte Lücke in
§7. Die Auflagen A-1 bis A-4 trägt die Closure.

**Übergabe:** an den Planner und den Implementer. Dieser Bericht ersetzt kein Review; er prüft Zusage und Beleg, nicht
den Diff gegen Plan und Hard Rules.

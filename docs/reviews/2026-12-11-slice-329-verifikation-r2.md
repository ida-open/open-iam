# Verifikation zu slice-329, zweiter Lauf — 2026-12-11

**Review-Art:** Nachverifikation gegen Definition of Done, Entscheidungen und Spezifikation: Ausgang der Befunde V-1
bis V-3 des ersten Laufs und Pflichtläufe auf dem neuen Stand.

**Gegenstand:** `slice-329`, Zweig `slice-329`. Erster verifizierter Stand `69906a60a` (Report abgelegt in
`4398f3cae`), verifizierter Stand dieses Laufs `34180e69a`. Nachzug `git diff 4398f3cae 34180e69a`:
`TenantAllowlistTest`, `UebernommeneAllowlistTest`, `RoleOwnerPrincipalTest`, Plan §3 und `stempel/`.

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

- Erster Report `2026-12-11-slice-329-verifikation.md` (V-1 MEDIUM, V-2 und V-3 LOW, H-1 INFO, Auflagen A-1 bis A-4).
- Plan `slice-329` §3: Absatz „Nach der Verifikation“, Mutationstabelle mit den Zeilen **Mandant**, Liste „Grün
  geblieben“ mit den beiden Einträgen **Mandant** (Sperre `ordered`; Fangen der Ausnahme in `RoleOwnerPrincipal`).
  Die Kennungen MS06, MS07, MP08, MP09, R07 und R09 des Auftrags stehen nicht im Plan; dieser Bericht ordnet sie den
  Einträgen der Liste zu: MS und MP der Sperre `ordered` in `TenantAllowlist` bzw. `PackageApprovals`, R07 und R09
  dem Fangen der Ausnahme in `RoleOwnerPrincipal`.
- [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung); `SPEC-336` Nr. 1, 4 und 5,
  `SPEC-041` d), `SPEC-308` Nr. 1 b), `SPEC-463` Nr. 3.
- [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md).
- Sensor-Belege des Implementers: Mutationsproben auf `23ea1f39e` (Plan §3), Stempel-Commit `34180e69a`. Ein
  Gate-Nachweis des Implementers auf `34180e69a` lag nicht vor; alle Läufe unten hat der Verifier selbst gefahren.
- AGENTS.md §3.7, §3.8, §6.

---

## Eigene Läufe

Strikt nacheinander. Vor jedem Durchstich zeigte `docker ps` allein die Registry von k3d, keinen fremden
Durchstich-, PostgreSQL- oder Keycloak-Container; nach jedem Lauf hatten die Skripte ihre Container selbst entfernt.
Parallel lief im Rechner ein fremder Testlauf aus einer anderen Arbeitskopie; er ist nicht Gegenstand dieses Berichts.

| Lauf | Stand | Exit | Dauer | Fälle | Anmerkung |
|---|---|---|---|---|---|
| `make gates` | `34180e69a` | 0 | 67 s | — | 43 von 45 stempelbaren Einheiten übernommen, Stichprobe `test-open-iam-api-jdk25` und `fixtures-coverage-check` PASS; kein Diff unter `stempel/`, daher kein Stempel-Commit und kein zweiter Lauf; `.harness/state/gates-passed.head` = `34180e69a`; `coverage-check` 22 Module, 0 unter der Untergrenze; `contract-test` 556 PASS; `solid-check` 0 Befunde; `stempel-check` gültig |
| `make durchstich` | `34180e69a` | 0 | 446 s | `durchstichTest` 372, 0 Fehlschläge, 0 Fehler, 0 ausgelassen | |
| `make durchstich-keycloak` | `34180e69a` | 0 | 63 s | `keycloakTest` 13, 0/0/0 | |
| `make durchstich-ganzer-weg` | `34180e69a` | 0 | 63 s | `ganzerWegTest` 1, 0/0/0 | |

Alle drei mit `systemd-run --user --scope -p MemoryMax=12G`. Fallzahlen aus den JUnit-Berichten unter
`referenzanwendung/build/test-results/`, deren Verzeichnisse nach dem jeweiligen Lauf neu geschrieben waren. Der
Nachzug ändert Dateien unter `src/test/`; der Beleg nach
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) ist Pflicht, die drei Läufe
oben sind er.

Die Stempel von `test-blf-catalog-*` übernimmt `make gates` aus `34180e69a`. Unabhängig davon lief `:blf-catalog:test`
unmutiert in der Wegwerfkopie auf `34180e69a`: 154 Fälle, 0 rot (vorher 151; drei neue Fälle).

**Mutationsproben** (Wegwerfkopie `git worktree add --detach ../open-iam-verify-329b 34180e69a`, Verknüpfungen
`.harness/state/bin` und `.harness/state/tools` kopiert, je Probe allein der Test-Task des Moduls über den
Gradle-Wrapper mit den gepinnten JDKs, offline, `MemoryMax=6G`, nacheinander; danach mit `git worktree remove --force`
entfernt):

| Nr. | Stelle | Mutation | Ergebnis |
|---|---|---|---|
| M2 | `TenantAllowlist.canActivate` | `activationBlocked.isEmpty()` statt `tenantId !in activationBlocked` | rot: 2 von 154 — »die Sperre nach gescheiterter Uebernahme gilt allein im Mandanten der Uebernahme«, »die Sperre und der Stand der Schluessel gelten je Mandant« |
| M2b | `TenantAllowlist.apply` | `activationBlocked.clear()` statt `remove(tenant.tenantId)` | rot: dieselben 2 |
| MP-a | `PackageApprovals`, Bereitschaft zur Aktivierung | `canActivate(TenantId("a"))` statt `canActivate(tenantId)` | rot: »die Sperre und der Stand der Schluessel gelten je Mandant« |
| MP-b | `PackageApprovals.current` | Stand fest aus Mandant `a` | rot: derselbe Fall |
| MS | `TenantAllowlist.ordered` | eine einzige Sperre `locks[0]` für alle Mandanten | grün, 154 von 154 — als äquivalent geführt (unten) |
| R07 | `RoleOwnerPrincipal.read` | `try`/`catch` um `JsonReader.read` entfernt | grün, `RoleOwnerPrincipalTest` 5 von 5 — als äquivalent geführt (unten) |
| R-null | `RoleOwnerPrincipal.read` | `return null` statt `Actor(issuer, id)` | rot: 2 von 5 (Gegenprobe: `assertNoPrincipal` verdeckt das kanonische Array nicht) |

## Ausgang der Befunde des ersten Laufs

### V-1 (MEDIUM) — geschlossen

- **Stellen der Spezifikation.** `SPEC-336` Nr. 1 (gesperrter Mandant: nichts übernommen) trägt der neue Fall »der
  Zustand eines fremden Mandanten haelt die Uebernahme nicht auf«: der fremde gesperrte Mandant endet mit
  `TENANT_SUSPENDED`, der eigene übernimmt. Nr. 4 (Prüfung gegen den Stand des Mandanten) trägt der Katalog-Fall »die
  Sperre und der Stand der Schluessel gelten je Mandant«: ein zweiter Mandant nimmt mit eigenen Schlüsseln entgegen,
  aktiviert und lädt gegen seinen eigenen Stand; die Erweiterung des Falls »der Stand eines Mandanten gilt nicht fuer
  einen fremden Mandanten« prüft dazu Historie und `objectRef` des Audit-Ereignisses je Mandant. Nr. 5 („jede
  Aktivierung im Mandanten“, „bis eine Übergabe gelingt“) tragen beide Sperr-Fälle in beiden Richtungen: Scheitern
  in einem Mandanten sperrt den anderen nicht, Gelingen in einem hebt die Sperre des anderen nicht auf. Jeder der drei
  neuen bzw. erweiterten Fälle nennt
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) und die Nummer im KDoc.
- **Mutationen.** M2 und M2b werden rot (eigene Läufe oben), ebenso zwei der in §3 als rot geführten Mutationen
  `PackageApprovals` fest auf den ersten Mandanten (MP-a, MP-b).
- **Äquivalenz der Sperre `ordered`.** Hält. `ordered` ist schon im Hauptcode eine gestreifte Sperre
  (`locks[floorMod(tenantId.hashCode(), locks.size)]`), also gröber als je Mandant: zwei Mandanten können sich eine
  Sperre teilen. Jede Abbildung des Mandanten auf ein festes Sperrobjekt, auch eine einzige Sperre für alle, schließt
  zwei Aufrufe desselben Mandanten gegenseitig aus und ordnet sie damit ebenso; `synchronized` ist wiedereintrittsfähig,
  sodass eine geschachtelte Anforderung aus `RulePackageCatalog` über `PackageApprovals.ordered` auch unter einer
  einzigen Sperre nicht verklemmt. Beobachtbar nach `SPEC-336` Nr. 5 ist allein die Reihenfolge je Mandant; die
  Mutation MS bleibt im eigenen Lauf grün, wie §3 sagt. Was unter einer zu feinen oder fehlenden Sperre geschieht,
  ist Nebenläufigkeit und bleibt Grenze mit Träger (A-3).

### V-2 (LOW) — geschlossen

Das KDoc des Surrogat-Falls nennt jetzt `SPEC-308` Nr. 1 b) mit `SPEC-463` Nr. 3; `SPEC-463` Nr. 3 legt die kanonische
Form als die nach RFC 8785 fest. Ein Skript über alle `@Test` der sechs Testdateien des Slice gegen `9a47d8c42`:
66 Fälle, jeder nennt im KDoc eine `SPEC-*`- oder `LH-*`-Stelle.

### V-3 (LOW) — geschlossen

Das Klassen-KDoc sagt nicht mehr, `null` sei die Erwartung aus dem Ist; `assertNoPrincipal` prüft
`runCatching { RoleOwnerPrincipal.read(text) }.getOrNull()` auf `null` und lässt damit `null` wie Wurf zu. Kein Fall
schreibt „null statt Wurf“ fest. Die Gegenprobe R-null wird rot; die Lockerung verdeckt den Principal des kanonischen
Arrays nicht. Plan §3 (Tabelle und Absatz „Nach der Verifikation“) sagt dasselbe.

**R07 und R09** sind damit für `RoleOwnerPrincipal` gegen `SPEC-308` Nr. 1 b) zu Recht äquivalent: Die Stelle sagt
zu, dass allein das kanonische Array einen Principal nennt; ob eine andere Form `null` liefert oder wirft, sagt sie
nicht, und R07 bleibt im eigenen Lauf grün. Die Grenze dieser Äquivalenz steht als H-2 unten.

## Weitere Prüfungen

- **Kein Hauptcode geändert:** `git diff 9a47d8c42 HEAD -- '*/src/main/*'` ist leer. Netto gegen `main` außerhalb von
  `stempel/` dieselbe Liste wie im ersten Lauf (sechs Testdateien, `CatalogFixture`, `spec/specification.md`,
  `tools/repo/coverage/untergrenzen.txt`, Plan, Reviews).
- **Ist je Modul** auf `34180e69a` unverändert gegen den ersten Lauf: `blf-catalog`, `blf-model` 87,7 %,
  `open-iam-api` 82,7 %, `open-iam-domain` 100 %, alle über Ziel und Untergrenze; kein Hinweis für diese vier Module.
- **AGENTS.md §3.8:** Stempel allein im Stempel-Commit `34180e69a`; der eigene Lauf schreibt nichts fort.
- **Commit-Messages** `23ea1f39e`, `84d4814dc`, `34180e69a`: je `slice-329` und `LH-*` bzw. `ADR-*`, kein `SPEC-*`
  oder `ARC-*`, Co-Author vorhanden.
- **DoD gegen „Ausdrücklich NICHT“:** Der Nachzug fügt nur Fälle zu Zusagen der Spezifikation hinzu; keine neue
  DoD-Zeile, kein Produktionscode, keine Testnaht.

## Abgleich mit der Definition of Done (Änderungen gegen den ersten Lauf)

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| Erwartungen aus Spezifikation und Lastenheft, jeder Fall mit Stelle im KDoc, keine Erwartung aus dem Ist | erfüllt | V-2 und V-3 oben |
| Mutationsproben je Teil einer tragenden Bedingung | erfüllt | V-1 oben; Tabelle in §3 mit Stand `23ea1f39e`, Vorfahr des verifizierten Stands |
| `make gates` grün; drei Durchstiche nach [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) | erfüllt | eigene Läufe auf `34180e69a`, je Exit 0 |
| Reiner Test-Slice, belegt in §7 | Diff erfüllt, Beleg in §7 offen | A-1 |
| Closure-Notiz, Register, Risiken | nicht Gegenstand | A-1 bis A-5 |

Die übrigen Zeilen stehen wie im ersten Lauf.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| H-1 | INFO | Wie im ersten Lauf: `make coverage-check` meldet Hinweise für `open-iam-access` (Regel 60, Untergrenze 55) und `open-iam-identity` (Regel 10, Untergrenze 5); beide Module liegen außerhalb des Slice. | `SPEC-539` | Ausgabe von `make gates` · »nach der Regel waere die Untergrenze 60 %« | ja — `make coverage-check` | — |
| H-2 | INFO | Die Äquivalenz von R07 und R09 gilt für `RoleOwnerPrincipal`, nicht für seinen einzigen Aufrufer im Hauptcode: `RoleResponsibilities` bildet `null` auf `POLICY_UNAVAILABLE` ab, ein Wurf von `read` erreichte ihn als `IllegalArgumentException`. Erreichbar nur mit einem gespeicherten Eintrag in `owners`, den die Prüfung beim Schreiben (`SPEC-308` Nr. 1 b)) nicht zuließe. `open-iam-access` ist nicht Gegenstand des Slice. | `SPEC-308` Nr. 1 b) | `RoleResponsibilities.kt` · »RoleOwnerPrincipal.read(value) ?: throw BlfException(ErrorCode.POLICY_UNAVAILABLE)« | ja — Mutation R07 mit einem Fall in `open-iam-access` | Äquivalenz am Gegenstand, nicht am Aufrufer |

## Auflagen an die Closure

- **A-1** — unverändert: §7 belegt den reinen Test-Slice mit `git diff --stat` vom Start- bis zum Closure-Commit; der
  Hauptcode-Diff ist auf `34180e69a` leer.
- **A-2 (F-3 des Code-Reviews)** — Spec-Lücke 1 (Ed25519-Untergruppe) und Spec-Lücke 2 (Felder des abgewiesenen
  `ALLOWLIST_CHANGE`) aus §6 bekommen je einen Slice in `open/`, und §7 nennt ihre Kennungen. Die Erweiterung auf V-3
  entfällt: V-3 ist durch einen geänderten Fall geschlossen, nicht als Lücke.
- **A-3 (R2-3 des Code-Reviews)** — weiter offen. Die Zeile „die Sperre `ordered` in `TenantAllowlist`“ in §3 nennt
  als Träger weiter die Zeile in wave-004-kern zur konkurrierenden Übernahme „mit Versionsschutz“; sie trägt nicht die
  Reihenfolge von Übernahme und Aktivierung desselben Mandanten. Die Closure nennt eine Stelle, die sie trägt, oder legt
  einen Träger an. Die neue Zeile **Mandant** zur Sperre `ordered` verweist auf dieselbe Zeile und hängt am selben
  Träger.
- **A-4** — Risiken aus §6 mit Ausgang, Register fortgeschrieben, Finding-Klassen beider Code-Reviews und beider
  Verifikationen in §7.
- **A-5 (aus H-2)** — §7 nennt die Grenze der Äquivalenz von R07 und R09: Der `null`-Vertrag von
  `RoleOwnerPrincipal.read` zum Aufrufer `RoleResponsibilities` hängt an keinem Fall. Ob daraus ein Slice in `open/`
  wird, entscheidet die Closure; blockierend ist es nicht.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 2 |

**Ausgang des ersten Laufs:** V-1, V-2 und V-3 geschlossen.

**Finding-Klassen dieses Laufs:** Äquivalenz am Gegenstand, nicht am Aufrufer

## Verdikt

**DoD erfüllt bis auf die Closure-Pflichten; Merge-blockierend: nein.** V-1 ist geschlossen: Die neuen Fälle mit
zwei Mandanten tragen `SPEC-336` Nr. 1, 4 und 5, und M2 und M2b werden im eigenen Lauf rot. V-2 und V-3 sind
geschlossen. Die Äquivalenz der Sperre `ordered` und von R07 und R09 hält für ihren Gegenstand. `make gates` und die
drei Durchstiche nach [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) sind
auf `34180e69a` mit Exit 0 belegt; kein Hauptcode geändert. Offen bleiben die Auflagen A-1 bis A-5 an die Closure.

**Übergabe:** an den Planner zur Closure. Dieser Bericht ersetzt kein Review; er prüft Zusage und Beleg, nicht den
Diff gegen Plan und Hard Rules.

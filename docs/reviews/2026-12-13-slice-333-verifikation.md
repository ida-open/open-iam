# Verifikation: slice-333 — 2026-12-13

**Gegenstand:** slice-333 „Identitäten und Zugriffssicht belegen“ (wave-011, Test-Slice), Zweig `slice-333`, Kopf
`042b659a4` auf der Basis `d2ffa4f1c`. `main` (`107ad146e`) ist nicht hineingemergt.

**Prüfgrundlage:** DoD, §1 (samt „Ausdrücklich NICHT“), §3 (Matrix der Stände, Mutationen M1 bis M96, „Zeilen und
Zweige ohne Fall“), §5 und §6 des Plans;
[ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7,
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4,
[ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md),
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md); `SPEC-224`, `SPEC-253`,
`SPEC-337`, `SPEC-340`, `SPEC-341`, `SPEC-386`, `SPEC-388`, `SPEC-441`, `SPEC-539`, `SPEC-542` Anm. 10 Nr. 7,
`SPEC-545` Anm. 12; [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität),
[LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
[LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen); das Review samt Nachschau
(`2026-12-13-slice-333-review.md`, F-1 bis F-7).

**Rolle:** Verifier · **Modell:** claude-sonnet-5-5

## Läufe (selbst gefahren)

Alle Läufe mit `timeout` und `systemd-run --user --scope -p MemoryMax=…`, höchstens einer zugleich. Fremde Läufe
(`make gates` in den Arbeitsbäumen von slice-379 und slice-362, ein Python-Prozess mit rund 17 GB) liefen daneben und
sind nicht angefasst. Kein `make gates`, kein E2E, kein Push.

- **`make coverage-check`** (6G, zieht `make test` nach): Exit 0, 22 Module, keines unter der Untergrenze.
  `open-iam-identity` 98,4 % Zeilen (384/390), Zweige 86,7 % (335/386), Untergrenze 95;
  `open-iam-access` 94,2 % (295/313), Zweige 80,0 % (128/160), Untergrenze 90. Für beide Module kein Hinweis auf eine
  höhere Untergrenze; die Hinweise der Ausgabe betreffen allein `blf-api`, `blf-catalog`, `blf-engine`, `blf-model`,
  `blf-process` und `blf-rules`. Die Stichprobe von `make test` fuhr `test-open-iam-identity-jdk21` (PASS, gleicher Hash
  wie der Stempel) und `test-blf-policy-jdk25` (PASS); die übrigen Einheiten wurden übernommen. Der Arbeitsbaum blieb
  danach sauber (`git status` leer).
- **`make stempel-check`** (4G, ohne Docker): Exit 0, „Selbstprobe und Stempel gueltig“. Keine Integrations- oder
  Generator-Einheit ohne gültigen Stempel ([ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- **`make umzugsbilanz`** (4G): PASS gegen die Basis `d2ffa4f1c` (`git merge-base HEAD main`); Fälle der Basis 2146, des
  Arbeitsbaums 2171, bilanzpflichtig 0, Befunde 0.
- **Grundlauf `:open-iam-access:test`** im Wegwerfbaum (6G): grün, 29 Fälle in vier Klassen.
- **Mutationen** (unten): vier eigene Läufe im Wegwerfbaum von `042b659a4` (6G, danach entfernt, `git worktree prune`),
  je ein Lauf des Test-Tasks des Moduls ohne Stempel, nach jedem Lauf `git checkout` des Baums.
- **`make docs-check-host`**: Exit 0 nach den Korrekturen der Zeilenlänge und Verweise im Report.

## Messwerte

| Modul | Ist (Zeilen) | Regel nach [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 | `untergrenzen.txt` | `SPEC-539` |
|---|---|---|---|---|
| `open-iam-identity` | 98,4 % (384/390; der Plan rundet 98,5) | 95 | 95 | 95 |
| `open-iam-access` | 94,2 % (295/313) | 90 | 90 | 90 |

`git diff` auf beiden Dateien: nur diese beiden Werte ändern sich (`identity` 65 nach 95, `access` 55 nach 90). Die
Zeile in `tools/repo/coverage/untergrenzen.txt` und der Code-Span in `SPEC-539` sind zeichengleich (Pin
`coverage-line-floor`, in `make docs-check-host` geprüft). Die Historie führt „Untergrenze der Zeilenabdeckung angehoben
nach der Regel: `open-iam-identity` 95, `open-iam-access` 90 (SPEC-539)“ vom 2026-12-13.
Beide Module liegen über dem Ziel
80 (`SPEC-538`).

## DoD je Punkt

| # | DoD-Punkt | Befund |
|---|---|---|
| 1 | Geschützte Änderung (`IdentityMutationParticipant`, `IdentityMutationGuard`, `IdentityRevisions`, `RecordAssignmentRevision`) | **erfüllt.** Fälle Z1 bis Z4, T1 bis T7, T10 bis T12, W1 bis W3, W5 (`AssignmentRevisionTest`, `MutationParticipantTest`, `MutationGuardTest`) zu `SPEC-341`, `[LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)`; die Fehlercodes des Wächters stehen in W1 und W3, die Zelle W6 (`SPEC-345`) trägt die Begründung A (keine der vier Klassen wirft einen Code aus `SPEC-345`). Nicht gedeckte Zellen tragen K G2 bis G13 in `slice-416`. |
| 2 | Zugriffssicht (`RecordEffectiveRoles`, `RoleResponsibilities`, `RecordPlannedAccess`, `AccessReadStore`) | **erfüllt.** V1 bis V4 und V8 neu, V7 vorhanden; Mutation R07 hat keinen Fall im Diff, sondern ist als K G5 mit Träger in `slice-416` benannt, wie die DoD es für „sagt die Spezifikation dazu nichts“ zulässt (siehe V-3). |
| 3 | Untergrenze | **erfüllt**, Tabelle oben; beide Module über 80 %. |
| 4 | Erwartungen aus Spec und Lastenheft, KDoc je Fall | **erfüllt in der Stichprobe** (siehe Tags). Keine Erwartung ist aus dem Ist übernommen: G1 ist kein Fall (unten). |
| 5 | Mutationsproben je tragender Bedingung | **erfüllt, soweit nachprüfbar.** Tabelle M1 bis M96 im Plan trägt je Mutation Stelle, erwartet und Lauf; grüne Mutationen tragen A oder K. Ich habe sie nicht vollständig nachgefahren, sondern vier gezogen. |
| 6 | Reiner Test-Slice | **erfüllt.** `git diff --name-only d2ffa4f1c..HEAD` nennt außerhalb Plan, Review, `slice-416`, `spec/specification.md`, `untergrenzen.txt` und `stempel/` allein sieben Dateien unter `src/test/` der beiden Module. Kein `src/main`, keine Testnaht. |
| 7 | `make gates` grün; E2E-Pflicht der Closure | **offen, Beleg des Implementers.** Ich fahre `make gates` nicht. Hinweis zu den E2E: V-1. |
| 8 | Review durchgeführt | **erfüllt:** Report samt Nachschau liegt vor, alle Findings geschlossen, nicht blockierend. |
| 9 bis 13 | Doku-Update, Closure-Notiz, Beobachtungs-Register, Risiken aus §6, Paarungen | **offen, Sache der Closure.** §7 ist noch die Vorlage. §6 trägt zwei Risiken ohne Ausgang: Das Ziel 80 % ist erreicht (entfallen), ein Fall mit Verhalten gegen die Spezifikation ist eingetreten (G1, Träger `slice-416`). |

## Plan gegen Code

- **Hauptcode unverändert:** bestätigt (kein Pfad unter `src/main` im Diff).
- **Spec-Abweichung G1 als Ist:** Kein Fall hält sie fest. Der Fall zum Löschen einer Identität
  (`MutationParticipantTest`) prüft Tabellenfolge `ORG, PRINCIPALS, SOURCES` und die Sperrart der ersten beiden; die
  Sperrart des Quellenzählers und seine Erhöhung prüft kein Fall. `grep` nach `SOURCES`/`iam_source_revision` in den
  Testquellen des Moduls: nur diese Reihenfolge-Prüfung. Er bliebe nach einer Korrektur von G1 gültig.
- **K G5:** `RoleResponsibilitiesTest` liegt nicht im Diff (`git diff --stat` leer).
  Der Fall liegt außerhalb dieses Slice.
- **Testaufbau:** `RecordSicht` ist ein Decorator über das gebundene `MemoryRecordStore`, `AccessMemory.replaceObject`
  ruft das gebundene `MemoryObjectStore`; kein eigener Port-Fake nach
  [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md).
  Keine Suppression im Diff.
- **Plan §1:** keine Durchstich-Tests, kein Fall zu Identität/Verzeichnis/Ruhe außerhalb der Stellen, keine neuen
  Anwendungsfälle; die DoD sagt nichts zu, was „Ausdrücklich NICHT“ ausschließt.

## Tags (Stichprobe von sechs)

Jeder Fall prüft die genannte Stelle; kein `LH-*`-Tag trägt ein Kriterium (Happy, Boundary, Negative), alle sind
Bausteine (`SPEC-545` Anm. 12).

| Tag | Fall | Befund |
|---|---|---|
| `SPEC-386 Nr. 6` | Löschen einer Identität; Sperren vor den Objektzeilen | Nr. 6 legt die Sperrreihenfolge fest (Organisations-, Zuordnungs-, Quellenzähler, `assignmentRevision`); der Fall prüft sie. |
| `SPEC-340 Nr. 1` / `Nr. 2` | Relation zu ausgetretener oder gelöschter Identität | Nr. 1 nennt Entstehen und Ausnahmen (`role_assignment`, `account_of`), Nr. 2 den Datensatz mit Personen und `since`; der Fall prüft Eintrag, Personen, Zeitpunkt und die Ausnahmen. |
| `SPEC-340 Nr. 1 a)` / `d)` | ruhende Organisation, nicht verwaltete Relation, Verantwortliche | `d)`: Eintrag für die Verantwortliche; der Fall prüft die Menge und die Personen der Verantwortlichen. |
| `SPEC-341 Nr. 3 b)` | Abweisung eines verwalteten Schreibversuchs | Nr. 3 b) nennt `MANAGED_WRITE` und das Fehlen der Felder des angestrebten Stands; der Fall prüft sie. |
| `SPEC-441 Nr. 2 g)` | Z4, Transaktion eines anderen Mandanten | g) nennt den Fehler bei fremdem Mandanten; der Fall prüft `ScopeViolation` (er wird auch durch den Speicher grün, F-5 des Reviews, Zelle A). |
| `SPEC-388 Nr. 1 e) (3)` | Owner-Principal ohne Identität | e) (3) nennt die Paare je Identität; der Fall prüft das fehlende Paar. |

## Mutationen (eigene, nicht die des Reviews)

Der Review fuhr A bis G sowie M59, M79, M89, M94 und M96 (Nachschau). Von mir gezogen aus M59 bis M96 bzw. der Tabelle:

| Nr. | Stelle | Mutation | Plan | Lauf |
|---|---|---|---|---|
| M70 | `RecordEffectiveRoles.unended` | `return stored` statt `stored + open` | rot V7 | rot: `AccessSourcesContractTest` (ISO-01 der Rollenquelle) |
| M83 | `RoleResponsibilities.rolesOf` | `identityId !=` statt `==` | rot V1 | rot: drei Fälle (ISO-01 der Verantwortlichkeiten, Owner ohne Identität, Rollen über mehrere Seiten) |
| M33 | `IdentityMutationParticipant.recordDormancy` | alle beteiligten Identitäten statt allein der Verantwortlichen | rot T11 | rot: „ruhen können Organisation, nicht verwaltete Relationen und die Verantwortliche“ |
| M21 | `IdentityMutationParticipant.lock` | Sperre des Quellenzählers entfernt | rot T3 | rot: „das Löschen einer Identität sperrt und erhöht …“ |

Alle vier stimmen mit der Erwartung der Tabelle überein. Der Grundlauf von `:open-iam-access:test` war grün.

## Befunde

| ID | Klasse | Befund | Wirkung |
|---|---|---|---|
| V-1 | LOW, an der DoD | Die DoD-Zeile „Die Closure fährt die bestehenden E2E-Targets nach [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b), parallel zum Review“ sagt mehr zu, als `SPEC-542` Anm. 10 Nr. 7 verlangt. Der Diff berührt weder `referenzanwendung/` noch ein E2E-Skript noch den Rahmen nach `SPEC-513` Anm. 6; `src/test/` eines Moduls löst nicht aus. Kein Auslöser, also kein E2E-Lauf. | Befund an der DoD, nicht am Code. Die Closure-Notiz nennt „kein Auslöser nach Nr. 7“ statt eines Laufs. |
| V-2 | INFO, Rückführung | `main` trägt 39 Commits seit der Basis. Kein Commit ändert `src/main` oder `src/test` von `open-iam-identity` oder `open-iam-access` (die Dateien `slice-394` und `slice-406` wurden nur nach `wave-012-teststufen/` verschoben). Geändert sind `ContractGateTest.kt` und `ModellKatalogTest.kt` in `blf-testing`, `spec/specification.md` (32 Zeilen, SPEC-384/542, nicht `SPEC-539`) und `stempel/`; die Stempel `test-open-iam-identity-jdk21` und `test-open-iam-access-jdk21` tragen dort einen anderen Hash. | Nach dem Merge von `main` ergeben sich Konflikte in `stempel/` und in der Historie der Spezifikation. Die Stempel schreibt `make test` neu; Untergrenzen und Ist bleiben, weil der Hauptcode gleich ist. Die Closure fährt den Merge und `make gates` auf dem Stand, der nach `main` geht. |
| V-3 | INFO | Die Zusage zu R07 (Owner-Eintrag, den `RoleOwnerPrincipal.read` nicht liest) bleibt ohne Fall im Diff; M56 und M82 sind durch den vorhandenen Fall in `RoleResponsibilitiesTest` rot, dessen Erwartung keine Stelle trägt. | Zulässig nach DoD („nennt §7 die Spec-Lücke mit Träger“): Träger `slice-416` G5. §7 ist noch zu schreiben und muss G5 nennen. |
| V-4 | INFO | Die Zahl in „Ist nach den Fällen“ (98,5 %) rundet 384/390 = 98,46 auf; `make coverage-check` druckt 98,4. Die Regel nach [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 ergibt für beide Werte 95. | ohne Wirkung |

**Finding-Klassen dieses Laufs:** Zusage der DoD über der geltenden Spezifikation (V-1). Keine Klasse aus einer
vorigen Verifikationsrunde wiederholt sich; dies ist die erste Verifikation dieses Slice.

## Verdikt

**Bestanden, nicht blockierend.** Die Messwerte stimmen (98,4 % und 94,2 %, Untergrenzen 95 und 90 nach der Regel,
`SPEC-539` und `untergrenzen.txt` gleich, Historie vorhanden); der Diff ist ein reiner Test-Slice; kein Fall hält G1 als
erwartetes Ist fest; vier eigene Mutationen sind wie geplant rot;
`make stempel-check` und `make umzugsbilanz` sind grün.

Offen für die Closure, nicht Verifikations-Befund: `make gates` auf dem Stand nach dem Merge von `main` (V-2, Stempel
neu schreiben), die Closure-Notiz mit Lerneintrag und Ausgang beider Risiken aus §6 (V-3: G5 nennen), der Hinweis zu den
E2E nach V-1. `make gates` habe ich nicht gefahren; als Beleg gilt der Stempelstand des Implementers
(`gates-passed.head` = `d7988f514`), den `make stempel-check` bestätigt.

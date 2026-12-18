# Verifikation für Slice 550 vom 2026-12-18

**Gegenstand:** `7bcaa1028` auf Zweig `slice-550`, Diff `df13171f5..7bcaa1028` (Basis ist `git merge-base HEAD main`).
Das Code-Review `2026-12-18-slice-550-code.md` entstand parallel und ist weder gelesen noch geprüft.
**Rolle:** Verifier · **Modell:** Claude (claude-opus-5-5) · **Datum:** 2026-12-18.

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

## Prüfgrundlage

- slice-550 §1 bis §8 am Stand `7bcaa1028`: Ziel a) bis c), „Ausdrücklich NICHT“, DoD, Datei-Tabelle, Entscheidung des
  Architects mit Nachtrag, Plan des Implementers (Matrix, Satztabelle, „Benannt statt gebaut“, Planänderungen,
  Proben, Mutationen, Auslöser), §6.
- [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) (Negative),
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse); `SPEC-041` i), `SPEC-386` Nr. 5,
  `SPEC-401` Nr. 3 e) (1) und (3), `SPEC-441` Nr. 2 a), b) und Nr. 9 (`PERS-CT-27`), `SPEC-082` (`ARCH-NEG-40`),
  `SPEC-542` Anm. 10 Nr. 7, `SPEC-513` Anm. 6 Nr. 3.
- [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md),
  [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a) und b),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md); `AGENTS.md` §3.7, §3.8, §4, §6;
  `v7.0.0` · `regelwerk/modul-11-verification.md`.
- Spec-Review `2026-12-18-slice-550-spec.md`; Belege des Implementers in §3 und unter `.harness/state/`.

## Laufbelege

Selbst gefahren, nicht aus dem Plan übernommen:

- **Gate-Nachweis.** `.harness/state/gates-passed.head` nennt `f93f8bff0`, nicht `7bcaa1028`.
  `tools/harness/working-tree-hash.sh` in einer Wegwerfkopie von `7bcaa1028` ergibt `3d38e0fc…c043f`, gleich
  `gates-passed.diffsha`; in einer Wegwerfkopie von `f93f8bff0` ergibt es `b3f3e092…f1f9`. `make gates` lief also auf
  dem Inhalt von `7bcaa1028` (Plan und Stempel noch nicht committet); der Nachweis deckt diesen Stand.
- **`make stempel-check`** (3 GB) Exit 0, „Selbstprobe und Stempel gueltig“; keine Zeile nennt eine Integrations- oder
  Generator-Einheit ohne gültigen Stempel ([ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md)
  Nr. 4 a)). Die Stichprobe `fixtures-architecture-check` lief: „40 Beispiele, 58 Befunde wie erwartet“.
- **`make umzugsbilanz`** (3 GB) Exit 0: Basis `df13171f5`, Fälle 2954 → 2963, bilanzpflichtig 0, Befunde 0. Die
  Teilung in `f93f8bff0` verliert keinen Fall; die neun neuen sind sieben in `ProcessKernelLoadRejectionTest`, einer in
  `ProcessKernelGrundlageTest` und einer in `ObjectProcessRelationCommandsTest`.
- **`make spec-abdeckung`** (3 GB) Exit 0, „0 Befunde“, Stichprobe `test-blf-persistence-postgresql-jdk21` und
  `test-open-iam-access-jdk21` grün. Die erzeugte Matrix weicht von der eingecheckten ab (F-1); die Datei ist danach
  auf den Stand des Commits zurückgesetzt, der Arbeitsbaum ist sauber.
- **Proben von a-check** in einer Wegwerfkopie von `7bcaa1028` mit `A_CHECK_REF` aus `a-check.mk`:
  `tools/repo/architecture-check.sh` unverändert Exit 0, 0 Befunde; `internal suspend fun` in `ProcessStepSource.kt`
  Exit 1, ein `construct-leak`, Treffer `suspend`; `Executors.newSingleThreadExecutor()` in einer neuen Nachbardatei
  von `SystemRolesAtDecision.kt` Exit 1, Treffer `Executors` (die Zone ist allein die eine Datei); die Zeile der Regel
  aus `.a-check.yml` genommen: `tools/repo/architecture-fixtures.sh` Exit 1, es fehlt
  `B40Coroutine.kt:3: construct-leak`. Das bestätigt die Proben in §3.
- **Mutationen** in derselben Wegwerfkopie, enger Gradle-Lauf unter `MemoryMax=6G`, vorher kein Lauf von gates,
  integration oder e2e, 9 GB verfügbar:
  - M12 (`guard.open` ohne `LoadRejections.model`): `:blf-engine:test` rot, allein
    „eine Ladeabweisung des Modells aus Befehl und Sperrwahl ist im Vorgang vermerkt“ (18 Fälle, 1 rot).
  - M6 (vermerkte `RejectedModelLoad` wertet mit ihrem Code statt `POLICY_UNAVAILABLE`): `:blf-process:test` rot, genau
    die Fälle zu S4 und S5 (7 Fälle, 2 rot).
  - Kontrolle unmutiert: beide Klassen grün. Die Kopie ist entfernt.
- **Mutationstabelle gegen die Teilung.** Zwischen `6791aedfd` (Stand der Mutationen) und `f93f8bff0` ändert sich im
  Hauptquelltext allein der Ort von `stepSource` und `StepSourceFailure` (reiner Umzug nach `ProcessStepSource.kt`,
  `private` → `internal`). Die Tabelle nennt Fälle nach Zelle; die Klassen, die sie nennt
  (`ProcessKernelGrundlageTest`, `ObjectProcessRelationCommandsTest`, `ContractViolationTest`), berührt die Teilung
  nicht. M12 und M6 sind auf dem geteilten Stand nachgefahren und rot wie angegeben.

## Matrix gegen Fälle

Orakel aus dem durchgerechneten Zustand von `ProcessKernel.finishStepFailure`, `stepSource` und
`ProcessClaimPlanner`:

| Zelle | Rechnung | Fall | Ergebnis |
|---|---|---|---|
| S1 | `definitions` in `LoadRejections.rules` im Vorgang von `step` → vermerkt → `LOADED` mit Stand der Instanz, `load` gesetzt → Versuch, Limit `MAX_ATTEMPTS`, `RETRY` | `ProcessKernelLoadRejectionTest`, Abweisung der Definition im Schritt | stimmt |
| S2, S6 | vermerkte `RejectedRulePackageLoad` → `LOADED`, Code `RULE_PACKAGE_INTEGRITY_FAILED` nicht in `POLICY_RETRY_CODES` → `step_attempts` 1 | Fall für Auswertung und Befehl | stimmt |
| S3, S7 | nicht vermerkt → `withoutStand` bzw. `IllegalArgumentException` ungefangen → kein Ereignis, Versuch gezählt, `RETRY`; auch aus `mode` (jetzt in `stepSource`) | Fall über vier Typen × Auswertung, Befehl, Sperrwahl | stimmt |
| S4 | vermerkte `RejectedModelLoad` → `LOADED` mit `stand` und `reasonCode` = ihr Code; Wertung `POLICY_UNAVAILABLE` → kein Versuch, `step_attempts` 0, zweiter Durchlauf erfasst sein Ereignis | Fall im Befehl | stimmt; `SPEC-401` Nr. 3 e) (3) „jeder Durchlauf erfasst sein Ereignis“ belegt |
| S5 | wie S4 aus `commandModes.mode`; Handler läuft nicht | Fall Sperrwahl, `handlerCalls` 0 | stimmt |
| C1 | `plan` im Vorgang, Definition vermerkt → `ClaimLoadRejected` → `LOADED` in eigener Transaktion, `PERSISTENCE_UNAVAILABLE`, Instanz unverändert | Abweisung bei der Übernahme | stimmt |
| C2 | `definition` ruft allein `definitions`, ganz in `LoadRejections.rules`; derselbe Schnitt wie `RuleStands.load` | Ausnahme mit Grund, M9 grün | Grund trägt |
| C3 | Leseprobe, vermerkt (`evaluationNoted` vorgegeben) → `ClaimLoadRejected(exhausted)` → `LOADED`, `FAILED` | bestehende Fälle in `ProcessKernelGrundlageTest` | stimmt |
| C4 | nicht vermerkt → `evaluationFailed` → `PERSISTENCE_UNAVAILABLE` ohne Ereignis; `IllegalArgumentException` unverändert | neuer Fall in `ProcessKernelGrundlageTest`, `assertSame` | stimmt |
| M1 | Start im Vorgang einer Fangstelle → `definitions` vermerkt | Fall mit `LoadRejections.within` | stimmt |

`ObjectTransactions.executePrepared` wertet eine vermerkte `RejectedModelLoad` ebenso (`POLICY_UNAVAILABLE`, Ereignis
mit ihrem Code, Kette des Mandanten); `ModelRightsChangeGuard.open` lädt das Modell des Mandanten
(`TransactionScope.Tenant`), der Satz „beim Modell der Installation in deren Kette“ greift im Prozesspfad nicht. Die
Komposition (`Basiskomposition`) gibt `objects.processRelations.handlers(...)` und `processRelations::mode` direkt an
den Kern; zwischen Komponente und Kern liegt keine Hülle, die die Instanz der Ausnahme tauscht.

## DoD Punkt für Punkt

| DoD-Punkt | Urteil | Beleg |
|---|---|---|
| a) Vorgang im Prozesspfad | erfüllt, Fall-Form abweichend (F-2) | `step` und `plan` in `LoadRejections.within`; Kette Komponente → Kern; M12 bis M14 rot laut §3, M12 hier nachgefahren |
| b) Fremde Ausnahme aus einem Befehl | erfüllt | Matrix oben; `SPEC-441` Nr. 2 a), `SPEC-005` Nr. 3, `SPEC-462` Nr. 7; C2 als Ausnahme mit Grund |
| c) Faden | erfüllt | Regel `ARCH-NEG-40` in `.a-check.yml`, B40, `beispiele_soll=40`; Proben mit Commit `6791aedfd` in §3, hier nachgefahren; `PERS-CT-27` mit `WORK_IN_OTHER_THREAD` |
| Zustands- und Satztabelle | erfüllt | Matrix und Satztabelle in §3 vor den Fällen; INFO F-5 |
| Mutationen je Zelle und Markierung | erfüllt | M1 bis M15 auf `6791aedfd`; M6 und M12 auf `7bcaa1028` bestätigt |
| Tags, `make spec-abdeckung`, Matrix mit Commit | teilweise | Tags an jedem neuen Fall; Exit 0; eingecheckte Matrix entspricht nicht dem Stand der Stempel (F-1) |
| `make stempel-check` | erfüllt | Exit 0, keine Integrations- oder Generator-Einheit ohne gültigen Stempel |
| E2E bei Auslöser nach `SPEC-542` Anm. 10 Nr. 7 | entfällt | kein Pfad des Diffs liegt unter `referenzanwendung/`, im Rahmen nach `SPEC-513` Anm. 6 Nr. 3 oder in den Skripten der E2E-Targets (`durchstich.sh`, `durchstich-keycloak.sh`, `durchstich-schema.sh`, `e2e-lauf.sh`, `gradle.sh`) |
| `make gates` grün | belegt | Hash des Inhalts von `7bcaa1028` gleich dem Nachweis |
| Review | Spec-Review liegt vor; Code-Review entsteht parallel | — |
| Doku-Update | erfüllt | `SPEC-082`, `SPEC-441` Nr. 2 und Nr. 9 mit Historie; `harness/sensors/architecture-check.md` (Regel, Beispiel 40, Grenze 11); KDoc von `LoadRejections` |
| Closure-Notiz, Register, Risiken, Wellen-Paarungen | offen | Closure; §6: erstes Risiko mit S1 und M4 belegt, zweites entfällt (kein Auslöser) |

Abgleich der DoD mit „Ausdrücklich NICHT“, „Benannt statt gebaut“ und den Grenzen von slice-531: Keine Zeile sagt
`FINAL_CODES`, einen Vermerk über eine Coroutine hinaus oder die Fangstellen außerhalb des Prozesspfads zu; C2 steht
als Ausnahme, nicht als Zusage.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | LOW | Die eingecheckte Matrix führt `integration-blf-archive-postgresql-jdk21` und `integration-open-iam-connector-keycloak-jdk21` als „nicht bewertet · Eingangshash weicht ab“, obwohl die Stempel im selben Commit gültig sind; `make spec-abdeckung` erzeugt für beide „Einheit PASS“. | DoD §2 Tags, [ADR-0115](../plan/adr/0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md) | `docs/developer/spec-abdeckung.md` · „nicht bewertet \| Eingangshash weicht ab“ | ja — `make spec-abdeckung`, danach `git diff` | Matrix vor den Stempeln erzeugt |
| F-2 | LOW | DoD a) verlangt einen Fall, in dem die Abweisung aus `guard.open` mit `LOADED` im Audit steht; geliefert ist eine Kette aus zwei Fällen (Komponente vermerkt, Kern auditiert eine vermerkte), die §3 als Planänderung beim Bau nennt, ohne die DoD-Zeile anzupassen. | DoD §2 a), [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) | Slice-Plan §3 · „Den Weg über eine echte Komposition bis ins Audit zeigt kein Fall in einem Lauf.“ | ja — M12 rot im Fall der Komponente | DoD-Zeile nach Planänderung nicht nachgezogen |
| F-3 | LOW | Der Kopf nennt `SPEC-441` Nr. 9 nicht, obwohl der Diff dort `PERS-CT-27` einträgt, und der Bezug nennt [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) nicht, den die neue Historienzeile als betroffen führt. | `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Ziel-Form: Slice | Slice-Plan, Kopf · „`SPEC-441` Nr. 2 a) und b)“ | ja — `git diff` von `spec/specification.md` | Kopf des Plans gegen Diff |
| F-4 | LOW | Die Datei-Tabelle nennt Testfixtures und Tests von `blf-testing` (`Defect`, `MemoryDatabase`, `ContractGateTest`, `ContractViolationTest`) und `ProcessStepSource.kt` nicht als Zeile; die Zeile „Integrationseinheit von `blf-persistence-postgresql` · update“ ändert keine Datei dort, nur deren Stempel. | `v7.0.0` · `regelwerk/modul-09-implementierung.md` §Rücksprungkanten-Regeln | Slice-Plan §3, Datei-Tabelle | ja — `git diff --stat` | Datei-Tabelle gegen Diff |
| F-5 | INFO | Die Satztabelle führt `SPEC-041` i) in zwei Zeilen; Felder `actor` und „ohne `author` und `approver`“ haben keine eigene Zeile, das Orakel `loaded()` prüft sie nicht. Sie entstehen im bestehenden `RejectedStand.loadRejection`, das der Diff nicht ändert. | DoD §2 Satztabelle | `ProcessKernelLoadRejectionTest` · `loadEvent` | ja — Lesen | Satz ohne eigene Zeile in der Satztabelle |
| F-6 | INFO | `main` ist seit der Basis um 25 Commits weiter (Closure von slice-549) und ändert `spec/specification.md`, `docs/developer/spec-abdeckung.md`, den Keycloak-Connector und dessen Stempel; die Matrix muss laut DoD nach dem Merge von `main` neu entstehen, und `make stempel-check` und `make gates` laufen dann neu. | DoD §2 Tags; `AGENTS.md` §6 (Beleg mit Commit) | `git log df13171f5..main` | ja — `git merge-base HEAD main` | Closure-Stand weicht von der Basis ab |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `ProcessKernel`, `ProcessStepSource.kt`, `ProcessClaimPlanner` gegen `SPEC-041` i), `SPEC-386` Nr. 5, `SPEC-401` Nr. 3 e) (3), `SPEC-441` Nr. 2 a) | geprüft, ohne Befund |
| `ObjectProcessRelationCommands` unverändert, Markierungen wirksam | geprüft, ohne Befund |
| `.a-check.yml`: Muster gegen `ARCH-NEG-40`, Zonen gegen a) (nur Pfade außerhalb von `blf/` zusätzlich), Treffer im Bestand unter `blf/` nur in Zonen oder Kommentaren | geprüft, ohne Befund |
| `PERS-CT-27`, `WORK_IN_OTHER_THREAD`, `ContractGateTest`, `ContractViolationTest`; Lauf gegen `blf-persistence-postgresql` über `PersistenzVertragsfaelleTest`, Stempel gültig | geprüft, ohne Befund |
| Tags `@spec` an den neun neuen Fällen | geprüft, ohne Befund |
| Teilung `f93f8bff0`: Hauptquelltext reiner Umzug, kein Fall verloren | geprüft, ohne Befund |
| E2E-Auslöser nach `SPEC-542` Anm. 10 Nr. 7 | geprüft, keiner |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 4 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Matrix vor den Stempeln erzeugt · DoD-Zeile nach Planänderung nicht nachgezogen ·
Kopf des Plans gegen Diff · Datei-Tabelle gegen Diff · Satz ohne eigene Zeile in der Satztabelle · Closure-Stand weicht
von der Basis ab

## Verdikt

**Merge-blockierend:** nein. Die Liefer-Punkte a) bis c) sind belegt, die Matrix stimmt gegen die Fälle, Proben und
Stichproben der Mutationen sind rot wie angegeben, und `make gates` deckt `7bcaa1028`. F-1 und F-6 erledigt die Closure
mit dem Merge von `main` und einer neu erzeugten Matrix; F-2 bis F-4 sind Nachträge am Plan, die die Closure-Notiz
aufnehmen kann.

**E2E an der Closure:** nein — kein Auslöser nach `SPEC-542` Anm. 10 Nr. 7.

**Übergabe:** an den Planner zur Closure; die Finding-Klassen gehen in §7 und von dort ins Beobachtungs-Register.

## Nachverifikation

**Gegenstand:** `f9a66b2a1` auf Zweig `slice-550`, Diff `main...slice-550` (Basis `12943087f`, `git merge-base HEAD
main`). Grundlage: F-1 bis F-6 oben, die geänderte DoD a) und `PERS-CT-27` in beiden Geltungsräumen. Die Code-Nachschau
`2026-12-18-slice-550-code.md` entstand parallel und ist weder gelesen noch geprüft.

### Laufbelege der Nachverifikation

- **Gate-Nachweis.** `.harness/state/gates-passed.head` nennt `57635da56`. `tools/harness/working-tree-hash.sh` in
  einem Wegwerfklon von `f9a66b2a1` ergibt `2e1eca42…2b4d`, gleich `gates-passed.diffsha`. `make gates` lief auf dem
  Inhalt von `f9a66b2a1` (Plan und Stempel danach committet); der Nachweis deckt diesen Stand.
- **`make stempel-check`** (3 GB) Exit 0, „Selbstprobe und Stempel gueltig“, 47 von 49 stempelbaren Einheiten
  übernommen, Stichprobe `test-open-iam-access-types-jdk25` und `test-open-iam-identity-jdk25`. Keine Zeile nennt
  eine Integrations- oder Generator-Einheit ohne gültigen Stempel
  ([ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- **`make umzugsbilanz`** (3 GB) Exit 0: Basis `12943087f`, Fälle 2972 → 2982, bilanzpflichtig 0, Befunde 0.
- **Mutation M17** im Wegwerfklon von `f9a66b2a1`, enger Gradle-Lauf `:blf-testing:test` (Klassen `ContractViolation`
  und `ContractGate`) unter `MemoryMax=6G`, vorher 10 GB verfügbar und ein schwerer Lauf eines anderen Arbeitsbaums:
  `PERS-CT-27` allein unter `INSTALLATION` ist rot, allein „unit-of-work `TENANT_WORK_IN_OTHER_THREAD`“
  (807 Fälle, 1 rot); unmutiert grün (`ContractViolationTest` 679 Fälle, 0 rot). Das bestätigt M17 in §3. Der Klon
  ist entfernt.
- **Matrix.** `docs/developer/spec-abdeckung.md` am Stand `f9a66b2a1` führt alle drei Integrationseinheiten als
  „Einheit PASS“; `PERS-CT-27` steht mit Contract 1 und Integration 1.

### Nachgerechnet

- **DoD a), Kette.** Glied 1: Der neue Fall in `ObjectProcessRelationCommandsTest` setzt je Quelle (`open`, Modell,
  Rechte, `typeOf`) eine `RejectedModelLoad` und ruft in `LoadRejections.within` den Befehl bzw. `mode`;
  `assertSame` hält die Instanz, `noted` ist für `open` (`LoadRejections.model` um `guard.open` in
  `ObjectProcessRelationCommands`) und für Modell und Rechte (`LoadRejections.model` um `models.active` und
  `targets.current` in `ObjectMutationRights`) wahr, für `typeOf` falsch. Glied 2: S4 wirft die Abweisung aus dem
  Handler über `raise` in `LoadRejections.model` im Vorgang von `step`; `stepSource` reicht die vermerkte unverändert,
  `finishStepFailure` erfasst `LOADED` mit Stand und `RULE_PACKAGE_INTEGRITY_FAILED`, Code `POLICY_UNAVAILABLE` liegt in
  `POLICY_RETRY_CODES`, also kein Versuch (`step_attempts` 0), `RETRY`; der zweite Durchlauf erfasst ein zweites
  Ereignis. S5 ebenso aus `mode`, `handlerCalls` 0. Naht: `Basiskomposition.processes` reicht
  `objects.processRelations.handlers(...)` und `objects.processRelations::mode` ohne Hülle an den Kern. Die Kette trägt
  die DoD-Zeile in ihrer neuen Form; die Hülle steht als akzeptiertes Negativ in §3, nicht als Zusage.
- **`PERS-CT-27`.** `workRunsInTheCallingThread` fährt `execute` aus einem eigenen Faden je für `Tenant(A)` und
  `Installation`; `WORK_IN_OTHER_THREAD` verlegt allein `Installation`, `TENANT_WORK_IN_OTHER_THREAD` allein `Tenant`,
  jede färbt also genau eine Runde der Schleife rot. Gegen PostgreSQL fährt `UnitOfWorkContract.run` mit
  `PostgresUnitOfWork` im Modus `COMMITTED` beide Geltungsräume; der neue Fall nimmt `rightsSnapshot` (Zweig
  `withSharedRights`) unter `Tenant(A)`. `READ_ONLY` geht durch denselben Zweig wie `COMMITTED`.
- **Plan-Kopf gegen Diff (F-3).** Der Bezug nennt
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität), die Spec-Stellen nennen
  `SPEC-441` Nr. 9; der Diff von `spec/specification.md` berührt `SPEC-441` Nr. 2 a), b), Nr. 9 und `SPEC-082`.
  Erledigt.
- **Datei-Tabelle gegen Diff (F-4).** Jede Datei aus `git diff --name-only main...slice-550` außer den Reports unter
  `docs/reviews/` liegt unter einer Zeile: `ProcessStepSource.kt`, `ProcessKernelFixture`, der Umzug nach `frist`
  samt `DefaultAuthorizationStep` und `SecurityTest`, Testfixtures und Tests von `blf-testing`,
  `PersistenzVertragsfaelleTest` (jetzt mit geänderter Datei), Beispiele und `erwartet.txt`. Erledigt.

### DoD Punkt für Punkt, Stand `f9a66b2a1`

| DoD-Punkt | Urteil | Beleg |
|---|---|---|
| a) Vorgang im Prozesspfad | erfüllt | Kette oben nachgerechnet; M12 bis M14 laut §3, M12 in der ersten Runde nachgefahren; F-2 erledigt |
| b) Fremde Ausnahme aus einem Befehl | erfüllt | unverändert gegenüber der ersten Runde; Matrix oben |
| c) Faden | erfüllt | Zone `frist` als Paket in `.a-check.yml`, `SPEC-082` a), Beispiel B40 dreiteilig, Proben in §3; `PERS-CT-27` in beiden Geltungsräumen, M17 nachgefahren |
| Zustands- und Satztabelle | erfüllt | Zeile `SPEC-441` Nr. 2 a) nennt beide Geltungsräume und M15, M16; F-5 bleibt INFO |
| Mutationen je Zelle und Markierung | erfüllt | M1 bis M20 in §3; M17 hier bestätigt |
| Tags, `make spec-abdeckung`, Matrix mit Commit | erfüllt | Matrix im Commit `f9a66b2a1` nach dem Merge `35244f6a1`, Integrationseinheiten „Einheit PASS“; F-1 erledigt |
| `make stempel-check` | erfüllt | Exit 0, keine Integrations- oder Generator-Einheit ohne gültigen Stempel |
| E2E bei Auslöser nach `SPEC-542` Anm. 10 Nr. 7 | entfällt | kein Pfad des Diffs unter `referenzanwendung/`, in `gradle/`, Build-Skripten oder den Skripten `durchstich.sh`, `durchstich-keycloak.sh`, `durchstich-schema.sh` |
| `make gates` grün | belegt | Hash des Inhalts von `f9a66b2a1` gleich dem Nachweis |
| Review | Spec-Review und Code-Review liegen vor; Code-Nachschau entsteht parallel | — |
| Doku-Update | erfüllt | `SPEC-082` a) mit Paket `frist`, `SPEC-441` Nr. 9 mit beiden Geltungsräumen, Historie; `harness/sensors/architecture-check.md` Beispiel 40 und Grenze 11 mit `frist` |
| Closure-Pflichten | offen | Closure; §7 trägt die Kette zu DoD a) schon |

Abgleich mit „Ausdrücklich NICHT“, „Benannt statt gebaut“ und den Grenzen von slice-531: Die neue DoD a) sagt keine
Komposition bis ins Audit zu; C2 bleibt Ausnahme mit Grund.

### Findings der Nachverifikation

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | INFO | `main` ist seit der Basis `12943087f` um vier Commits weiter (slice-551 Teil A) und ändert `spec/specification.md`; die Closure merged `main` erneut, erzeugt danach die Matrix neu und fährt `make stempel-check` und `make gates` auf dem Stand für `main`. | DoD §2 Tags; `AGENTS.md` §6 (Beleg mit Commit) | `git log 12943087f..main` | ja — `git merge-base HEAD main` | Closure-Stand weicht von der Basis ab |

F-1 bis F-4 sind erledigt, F-5 bleibt INFO ohne Handlungsbedarf. N-1 ist dieselbe Klasse wie F-6; sie ist kein
Fehler des Zweigs, sondern die Folge paralleler Slices und an der Closure ganz abgedeckt, wenn der letzte Merge von
`main` vor Matrix, `make stempel-check` und `make gates` liegt.

### Verdikt der Nachverifikation

**Merge-blockierend:** nein. Alle drei Liefer-Punkte sind belegt, die geänderte DoD a) ist gegen den Code
nachgerechnet, `PERS-CT-27` hält beide Geltungsräume, und `make gates` deckt `f9a66b2a1`.

**E2E an der Closure:** nein — kein Auslöser nach `SPEC-542` Anm. 10 Nr. 7.

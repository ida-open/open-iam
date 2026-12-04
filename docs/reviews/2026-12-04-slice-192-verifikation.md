# Review-Report: slice-192 (Verifikation) — 2026-12-04

**Review-Art:** Verifikation (Modul 11) — Code und Spec gegen DoD, Plan und die Entscheidungen; Frage: Bauen wir es
richtig? Kein Code-Review, keine Validierung.

**Gegenstand:** slice-192 auf Zweigspitze `7deb94fd` (`origin/slice-192`, Merge von `origin/main` auf `9a71bacd`);
Review-Report `2026-12-04-slice-192-review` (0 HIGH, 1 MEDIUM, 3 LOW, 2 INFO, Stand `95ee683d`) und die Nacharbeit
dazu (Option C, Commit `fabef55c`), die keinen zweiten Review-Lauf hatte.

**Skill:** keiner (Verifier-Rolle) · Gleiche Maschine, anderer Kontext (frischer Verifier-Lauf; Worktree
`open-iam-slice-192` gelesen und gefahren, Mutationen in einer Wegwerfkopie des committeten Stands).
**Modell:** Sonnet 5.5 (`claude-sonnet-5-5`) · **Datum:** 2026-12-04

> **Zitier-Form.** Dieser Report friert ein. Er zitiert Kennungen (`slice-192`, `SPEC-382`,
> [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md)), `make <target>` und Baseline-Stellen als Tag + Pfad in
> Inline-Code. Das Feld `Pfad` nennt den Stand des Laufs.

**Eingangs-Kontext:**

- Slice-Plan slice-192 (§1 bis §3, §6), `slice-163` (done: §3 „Benannt statt gebaut“), `slice-193` (`open/`, G-163-1
  und G-163-2) als genannte Träger
- [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation),
  [LH-QA-20](../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)
- [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)
- Spezifikation auf `origin/main` (Stand `9a71bacd`, im Zweig byte-gleich): `SPEC-382` Nr. 1 b) und Nr. 3, `SPEC-500`
  (`SRP-CT-03`, `CKP-CT-03`), `SPEC-087`, `SPEC-121` Nr. 2 und Nr. 4
- Review-Report `2026-12-04-slice-192-review`
- `AGENTS.md` (§3.2, §3.7, §3.8, §4, §6)

**Läufe dieses Verifiers:**

- `make gates` im Worktree auf `7deb94fd`: Exit 0 im ersten Lauf (kein `NoSuchFileException`); `contract-test` Status
  PASS, 384 Fälle PASS, 0 FAIL (`blf-testing` 330, `open-iam-testing` 54); `stempel-check` gültig; danach Arbeitsbaum
  sauber (der Lauf schrieb keinen Stempel um).
- Die Änderung berührt Dateien außerhalb von `docs/`, `spec/`, `stempel/`, `.claude/`, `.harness/`, die keine
  Markdown-Datei sind (`blf-testing`). Beleg nach
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a), auf `7deb94fd`:
  `make durchstich` Exit 0, `make durchstich-keycloak` Exit 0, `make durchstich-ganzer-weg` Exit 0 (Docker lief,
  PostgreSQL und Keycloak kamen aus Compose hoch).
- Mutationsprobe in einer Wegwerfkopie des committeten Stands (`git clone`, Stand `7deb94fd`, eigener Gradle-Lauf je
  Mutation über `tools/repo/gradle.sh contract`, also `:blf-testing:test` und `:open-iam-testing:test`; Grundlauf ohne
  Mutation grün, 2993 Tests). Sechs Mutationen, alle erkannt:

  | Mutation | Ort | Ergebnis |
  |---|---|---|
  | M1 `attemptWithException` fängt `Throwable` statt `Exception` | `ContractCases` | erkannt: `ROLE_ERROR_ON_OUTAGE` und `KEY_ERROR_ON_OUTAGE` rot (Exit 1, 2 von 2993 Tests) |
  | M2 beide Doubles werfen bei Ausfall eine `Exception` statt eines `Error` | `MemoryAccess` | erkannt: beide Einträge rot (die erwartete `ERROR`-Menge bleibt leer) |
  | M3 `Error` wird still zu `Result.failure` (Fall gilt als bestanden) | `ContractCases` | erkannt: beide Einträge rot |
  | M4 `Error` wird unverändert weitergeworfen (`FAIL` statt `ERROR`) | `ContractCases` | erkannt: beide Einträge rot (die Menge der `failures` weicht ab) |
  | M5 `SRP-CT-03` zurück auf `runCatching` | `SystemRoleContract` | erkannt: `ROLE_ERROR_ON_OUTAGE` rot, `KEY_*` bleibt grün |
  | M6 `CKP-CT-03` zurück auf `runCatching` | `CursorKeyContract` | erkannt: `KEY_ERROR_ON_OUTAGE` rot, `ROLE_*` bleibt grün |

  Die konforme Seite (Double wirft bei Ausfall eine `Exception`, liefert nichts oder eine Menge ohne die Rolle) ist der
  Grundlauf: `PolicyViolationTest` ohne Verletzung und `ContractGateTest` bleiben grün, `make contract-test` meldet
  PASS.
- Nicht gefahren: `make skalierungsmessung`, `make pre-push-probe` (berührt der Slice nicht). Konfliktmarker
  (`<<<<<<<`, `>>>>>>>`, `=======` am Zeilenanfang) in den geänderten Dateien: kein Treffer. Neue Kotlin-Zeilen über
  120 Zeichen: keine; Suppression: keine; Commit-Nachrichten: nennen `slice-192`,
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) bzw.
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität), keine `SPEC-*`/`ARC-*`.

---

## DoD Zeile für Zeile (Kästchen nicht gesetzt)

| # | Zusage | Befund am Code | Stand |
|---|---|---|---|
| 1 | `CursorKeyContract.refuses` und der Aufruf in `SystemRoleContract` fassen allein `Exception`; ein Double, das bei Ausfall einen `java.lang.Error` wirft, macht `SRP-CT-03` bzw. `CKP-CT-03` zu `ERROR`, ein Double mit `Exception` bleibt grün (je ein Eintrag im Katalog, `PolicyViolationTest`) | Beide Stellen rufen `attemptWithException`; `catch (Exception)` liefert `Result.failure`, `catch (Error)` wirft `ContractError`, das `runCases` je Fall zu `ERROR` macht (`isUnreachable`). Zwei Einträge im Katalog (`errors(...)` mit leerer `failing`- und genau einer `erroring`-Menge), `PolicyViolationTest` prüft beide Mengen. M1 bis M6 erkannt; konforme Seite grün | erfüllt |
| 2 | `make gates` grün | Exit 0 auf `7deb94fd` | erfüllt |
| 3 | Review durchgeführt, Report liegt vor | Report liegt vor, bezieht sich auf `95ee683d` (Verdikt `FAIL` bei `Error`, F-5); die Nacharbeit (Option C) hat keinen zweiten Review-Lauf (V-1) | Report vorhanden, Nacharbeit ungeprüft durch Review |
| 4 | Doku-Update, falls ein öffentlicher Vertrag berührt ist | Kein Target, keine Zeile in `harness/README.md` §Sensors berührt (kein `make`-Ziel geändert); `spec/` unverändert | erfüllt (nichts zu tun) |
| 5 | Closure-Notiz mit Lerneintrag | §7 „offen bis zur Closure“ | offen (Closure-Schritt) |
| 6 | Beobachtungs-Register fortgeschrieben | nichts im Diff unter `observations/`; §7 „offen bis zur Closure“ | offen (Closure-Schritt) |
| 7 | Jedes Risiko aus §6 mit Ausgang | das eine Risiko trägt „weiter offen; Träger: Architect-Entscheid“ — kein Ausgang im Sinn der Closure | offen (Closure-Schritt, V-2) |
| 8 | Drei Paarungen getragen | nicht prüfbar vor Closure | offen (Closure-Schritt) |

## Plan gegen Code: Option C

Ziel (§1), DoD Zeile 1, §3 („Lesart“, „Verdikt bei einem `Error` — Option C gewählt“, „Mutation je Zusage“) und §6
nennen dasselbe Verdikt: `ERROR`, nie bestanden, nicht `FAIL`. Der Code leistet es genau so, `runCases` bleibt
unverändert. Das Drift aus dem Review (F-2, DoD nannte `expectFailure`) ist in DoD und Ziel behoben.

**Bericht-Semantik (`SPEC-087`, `SPEC-121` Nr. 2 und Nr. 4).** `SPEC-087` nennt „nicht beobachtbarer Zustand“ `ERROR`;
`SPEC-121` Nr. 4 bildet `ERROR` auf Exit 2 („Werkzeugfehler“) ab. Ein `Error` des Providers als `ERROR` zu melden ist
damit vertretbar: Der Fall kann nicht entscheiden, ob der Adapter die Zusage hält, und die Spezifikation legt für
`SystemRoleProvider` und `CursorKeyProvider` das Verdikt nicht fest. Gelesen am Code:

- `ContractError` bricht **nur den Fall**, nicht den Lauf: `runCases` fängt `Throwable` je Fall; die übrigen Fälle des
  Ports laufen weiter und tragen ihr eigenes Verdikt. Der Gesamtstatus des Berichts wird bei einem `ERROR`-Fall
  `ERROR` (`ReportStatus`), also Exit 2 für `make contract-test`.
- Für ein Spec-konformes Double, das bei Ausfall eine `Exception` wirft (oder eine Menge ohne die Rolle liefert),
  ändert sich nichts: `attemptWithException` liefert `Result.failure`, der Fall bleibt `PASS`. Belegt durch den
  Grundlauf von `make gates` (`contract-test` PASS, 384 Fälle, 0 FAIL, kein `ERROR`) und den Grundlauf der Mutationen.
- Die Meldung des Falls nennt den Typ des `Error` (`endet mit <Typ>: <Meldung>`), die Ursache hängt an `ContractError`.
- Grenze: Ein `Error` des Aufrufs heißt hier „nicht beobachtbar“, obwohl er im Adapter liegt und kein Werkzeugfehler
  ist; das Exit-Code-Etikett „Werkzeugfehler“ (Exit 2) trifft ihn nur über `SPEC-087`, nicht über seine Ursache. Der
  `PolicyPort` führt denselben `Error` als `FAIL` (`POLICY_UNAVAILABLE_AS_ERROR` färbt `POL-CT-02` und `POL-CT-18`
  rot, über `runCases`), `SRP-CT-03` und `CKP-CT-03` als `ERROR` (V-3).

## Gegen die Listen „Benannt statt gebaut“ und „Ausdrücklich NICHT“

Jede DoD-Zeile gegen §1 und §3 gelesen. Zeile 1 sagt keinen neuen Fall und keine neue Verletzung über die Einengung
hinaus zu (zwei Verletzungen sind die Mutation je Zusage, die §3 nennt); sie sagt nichts zu `POL-CT-20`
(`slice-160`), zu `ISO-01` (`slice-193` G-163-1) und zu den übrigen Hinnahmen von `Throwable` (`expectFailure`,
`SPV-CT-03`, `ProcessExecutionContract.refuses`) — alle stehen in §3 „Benannt statt gebaut“, ohne DoD-Zusage. Die
Vorgänger-Grenze aus `slice-163` (`SRP-CT-03`/`CKP-CT-03` ausgenommen, „Benannt statt gebaut“ letzter Punkt) ist mit
diesem Slice für `Error` eingelöst; die Hinnahme des `ISO-01` und der übrigen Verträge bleibt benannt. `SPEC-500` für
`SRP-CT-03` lautet „nie eine Menge mit der Rolle“, für `CKP-CT-03` „Ausnahme, nie ein Ersatzschlüssel“: Beide
Orakel bleiben unverändert gefasst, die Hinnahme des `Error` ist enger als der Wortlaut von `SPEC-500` für
`SRP-CT-03` und bleibt als Risiko in §6.

## Zur Nacharbeit: F-1 bis F-6 des Reviews

- **F-1 (Lesart des `Error` auf andere Ports übertragen): gemildert, nicht erledigt.** Der Code ruft den Adapter nicht
  mehr „nicht konform“ (`FAIL`), sondern „nicht beobachtbar“ (`ERROR`); Plan, Ziel und KDoc kennzeichnen die Lesart als
  offene Frage an den Architect (`slice-193` G-163-2). Offen bleibt die Antwort selbst; §6 führt es als „weiter
  offen“.
- **F-2 (DoD nennt `expectFailure`): behoben.** DoD und Ziel nennen `CursorKeyContract.refuses` und den Aufruf in
  `SystemRoleContract`.
- **F-3 (Folge-Hinnahmen ohne Träger): nicht behoben, Closure-Schritt.** §3 nennt sie mit Vorschlag an den Planner;
  angelegt ist kein Slice in `open/`, §7 steht „offen bis zur Closure“ (V-4).
- **F-4 (`ISO-01` ohne Träger in der DoD von `slice-193`): nicht behoben.** `slice-193` nennt `slice-192` und G-163-1,
  aber keine DoD-Zeile „`current(WITHOUT_KEYS)` fasst allein `Exception`“ (V-4).
- **F-5 (Bericht-Semantik: `Error` ist `FAIL`): überholt.** Der Review hat `FAIL` gelesen; Option C macht es zu `ERROR`.
  Die Zeile des Reviews stimmt nicht mehr mit dem Code (V-1).
- **F-6 (Mutation durch den Katalog gedeckt): bestätigt.** M1, M3 bis M6 fahren genau die Mutationen, die F-6 als
  gedeckt nannte, plus die neue Bericht-Seite (M4: `FAIL` statt `ERROR` wird erkannt).

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Die Nacharbeit `fabef55c` (Option C: `attemptWithException`, `ContractError`, `erroring`-Menge in `PolicyViolationTest`, zwei Zeilen in `MemoryAccess`) hat keinen Review-Lauf. Der Review-Report (`95ee683d`) beurteilt „Error ist `FAIL`“ (F-5) und prüft ein Verdikt, das nicht mehr gilt; DoD Zeile 3 „Review durchgeführt“ stützt sich auf einen Bericht über den Vor-Option-C-Stand. Der Verifier hat die Nacharbeit gelesen und gefahren (sechs Mutationen) und keinen Mangel gefunden. | DoD Zeile 3; `AGENTS.md` §6 (Beleg nennt den belegten Stand) | `…/testing/ContractCases.kt` · „internal fun <T> attemptWithException“; `docs/reviews/2026-12-04-slice-192-review.md` · „F-5“ | ja — `git diff 95ee683d..7deb94fd` | Nacharbeit nach Review ohne zweiten Lauf |
| V-2 | LOW | §6 trägt ein Risiko mit „weiter offen; Träger: Architect-Entscheid (Frage gestellt)“; §3 nennt Option A (`FAIL`) und B (Durchreichen) weiter als Alternativen „bis zur Entscheidung des Architect“ und „Option C gewählt“ ohne zu sagen, von wem. Die Vorgabe des Architect („`catch (Exception)` beibehalten, als Lesart kennzeichnen, `Error` nicht als `FAIL` melden“) steht in keinem Artefakt des Repos, `slice-193` G-163-2 nennt sie nicht (dort geht es um die Linie zwischen Sicht und Port). Closure braucht einen Ausgang (eingetreten, entfallen, weiter offen mit Träger); „Frage gestellt“ ohne Fundstelle ist keiner. | Plan §3 und §6; `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Offene Risiken werden bei Closure aufgelöst | `docs/plan/planning/in-progress/slice-192-…md` · „Option C gewählt“ | nein — gegen §3, §6 und `slice-193` gelesen | Entscheid ohne Fundstelle, Risiko ohne Träger |
| V-3 | LOW | Das Verdikt des `Error` ist je Port verschieden: Der `PolicyPort` führt ihn als `FAIL` (`runCases`, `POLICY_UNAVAILABLE_AS_ERROR` färbt `POL-CT-02` und `POL-CT-18`), `SystemRoleProvider` und `CursorKeyProvider` als `ERROR` (Exit 2), `LKP-CT-03`, `SPV-CT-03` und die weiteren `runCatching`-Stellen als bestanden. Plan und KDoc nennen die Ungleichheit als Lesart bis G-163-2, aber keiner der drei Wege ist in der Spezifikation festgelegt; die Wahl `ERROR` begründet das KDoc von `attemptWithException` mit `SPEC-382` Nr. 1 b), nicht mit `SPEC-087`, der die Abbildung auf `ERROR` trägt. | `SPEC-087`; `SPEC-121` Nr. 4; `SPEC-382` Nr. 1 b) | `…/testing/ContractCases.kt` · „weil SPEC-382 Nr. 1 b) für Ports außer dem `PolicyPort` offen lässt“; `…/PolicyViolationTest.kt` · „POLICY_UNAVAILABLE_AS_ERROR“ | ja — Double mit `Error` bei Ausfall gegen `POL-CT-02`, `SRP-CT-03`, `LKP-CT-03` | Verdikt des `Error` je Port uneinheitlich |
| V-4 | LOW | Die Träger aus F-3 und F-4 des Reviews sind nicht angelegt: kein Slice in `open/` für die übrigen Hinnahmen von `Throwable` bei Ausfall (`expectFailure`, `SecretProviderContract.refuses`, `ProcessExecutionContract.refuses`), keine DoD-Zeile in `slice-193` für `ISO-01` `current(WITHOUT_KEYS)`. Der Plan nennt beides nur als „Vorschlag an den Planner“; §1 verlangt die Nennung in §7 als Folge-Slice. | Plan §1 „Ausdrücklich NICHT“ (letzter Punkt), §3 „Benannt statt gebaut“ | `…/testing/ContractExpect.kt` · „runCatching(call)“; `docs/plan/planning/open/slice-193-…md` · „G-163-1“ | ja — `grep` nach `runCatching` in `blf-testing` `main`; Verzeichnis `open/` | Benannt statt gebaut ohne angelegten Träger |
| V-5 | INFO | `runCases` beschreibt im KDoc „eine Ausnahme des Adapters … `FAIL`, eine verstrichene Frist (`ContractError`) und eine nicht erreichbare Infrastruktur `ERROR`“; der `Error` mit `ERROR` steht allein im KDoc von `ContractError` und `attemptWithException`. Das KDoc ist nicht falsch, aber nicht vollständig (`AGENTS.md` §3.7: nennt Prüfung und Folge). | `AGENTS.md` §3.7 | `…/testing/ContractCases.kt` · „eine Ausnahme des Adapters oder ein Fehler im Aufbau ist `FAIL` mit Grund“ | nein — KDoc gegen Code gelesen | KDoc unvollständig |
| V-6 | INFO | Der Beleg (`make gates`, drei Durchstiche) gilt für `7deb94fd`, den Merge-Stand auf `9a71bacd`; `origin/main` liegt zur Zeit des Laufs auf `9a71bacd` (Stand nach `git fetch`), also nicht davor. | `AGENTS.md` §6 (Beleg nennt den belegten Stand) | — | nein | — |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `SPEC-382` Nr. 1 b) und Nr. 3, `SPEC-500` (`SRP-CT-03`, `CKP-CT-03`), `SPEC-087`, `SPEC-121` Nr. 2 und Nr. 4 (auf `origin/main`) | geprüft, ohne Abweichung über V-3: `ERROR` ist für „nicht beobachtbar“ vertretbar; `Exception` bleibt grün; der Slice ändert keine Stelle von `spec/` |
| Bericht-Semantik (`ContractError` bricht den Fall, nicht den Lauf) | geprüft, ohne Befund: je Fall `ERROR`, Gesamtstatus `ERROR` (Exit 2) nur bei einem `Error` des Adapters; konforme Doubles unverändert grün |
| Kommentare (`AGENTS.md` §3.7) | geprüft, ohne Befund über V-5 hinaus: KDocs im Indikativ, kein Konjunktiv über verworfene Alternativen; die KDocs der Verträge nennen die Lesart und den Träger |
| Stempel (`AGENTS.md` §3.8) | geprüft, ohne Befund: vier Stempel (`blf-testing`, `open-iam-testing`, JDK 21 und 25); der `make gates`-Lauf ließ den Baum sauber, `make stempel-check` grün; Von-Hand-Stempel am Diff nicht beweisbar |
| Zahlen im Bestand (`AGENTS.md` §4) | geprüft, ohne Befund: der Diff ändert keine Zelle von `harness/README.md`; der Plan nennt keine Zahl aus dem Bestand |
| Zeilenlänge, Suppression, Konfliktmarker | geprüft, ohne Befund: keine neue Kotlin-Zeile über 120 Zeichen, kein Inline-Suppress, kein Marker am Zeilenanfang |
| Commit-Nachrichten und Hard Rules §3.1, §3.3, §3.5, §3.6 | geprüft, ohne Befund: nennen `slice-192` und `LH-*`, keine `SPEC-*`/`ARC-*`; kein `git mv`, keine ADR geändert, keine Schwelle gesenkt |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 3 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Nacharbeit nach Review ohne zweiten Lauf · Entscheid ohne Fundstelle, Risiko ohne
Träger · Verdikt des `Error` je Port uneinheitlich · Benannt statt gebaut ohne angelegten Träger · KDoc unvollständig

## Verdikt

**Merge-blockierend:** nein. Der Code erfüllt DoD Zeile 1 und Zeile 2 genau; `make gates` und alle drei Durchstiche
sind grün, alle sechs Mutationen sind erkannt, ein konformes Double bleibt unverändert grün. Option C (`ERROR` je Fall,
nicht `FAIL`, nicht Lauf-Abbruch) ist nach `SPEC-087` und `SPEC-121` Nr. 4 vertretbar.

**Closure-blockierend:** ja — V-1 (zweiter Review-Lauf der Nacharbeit, Suffix `-r2`, oder ein vom Planner
dokumentierter Verzicht), V-2 (Fundstelle der Architect-Vorgabe und Ausgang des Risikos in §6 mit Träger) und V-4
(Träger anlegen, `slice-193` nachziehen, bevor der Slice nach `done/` geht). V-3 gehört als Eintrag in die Frage an den
Architect (`slice-193` G-163-2: das Verdikt des `Error` je Port, nicht nur die Lesart). Die DoD-Zeilen 3, 5, 6, 7 und 8
sind offen bzw. Closure-Schritte; Kästchen sind nicht gesetzt.

**Übergabe:** V-1 an den Implementer (Review-Lauf `-r2`), V-2 und V-4 an den Planner (Fundstelle, Ausgang, Träger), V-3
an den Architect, V-5 an den Implementer. Die Finding-Klassen gehen in die Slice-Closure §7 und von dort in den
Zähler.

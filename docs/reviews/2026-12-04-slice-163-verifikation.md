# Review-Report: slice-163 (Verifikation) — 2026-12-04

**Review-Art:** Verifikation (Modul 11) — Code und Spec gegen DoD, Plan und die Entscheidungen; Frage: Bauen wir es
richtig? Kein Code-Review, keine Validierung.

**Gegenstand:** slice-163 auf Zweigspitze `54672a9d` (`origin/slice-163`, Merge von `origin/main` auf `5303ae80`);
Review-Report `2026-12-04-slice-163-review` (0 HIGH, 3 MEDIUM, 1 LOW, 2 INFO) und die Nacharbeit dazu.

**Skill:** keiner (Verifier-Rolle) · Gleiche Maschine, anderer Kontext (frischer Verifier-Lauf; Worktree
`open-iam-slice-163` gelesen und gefahren, Mutationen in einer Wegwerfkopie des committeten Stands).
**Modell:** Sonnet 5.5 (`claude-sonnet-5-5`) · **Datum:** 2026-12-04

> **Zitier-Form.** Dieser Report friert ein. Er zitiert Kennungen (`slice-163`, `SPEC-304`,
> [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)), `make <target>` und
> Baseline-Stellen als Tag + Pfad in Inline-Code. Das Feld `Pfad` nennt den Stand des Laufs.

**Eingangs-Kontext:**

- Slice-Plan slice-163 (§1 bis §3, §6, §8), `slice-137` (V-4, „Benannt statt gebaut“), `slice-177`, `slice-160` und
  `slice-073` als genannte Träger
- [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)
- [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)
- Spezifikation auf `origin/main` (nach `git fetch`, Stand `c42c13b6`): `SPEC-304` Nr. 1, `SPEC-382` Nr. 1 b),
  `SPEC-385` Nr. 6, `SPEC-387` Nr. 7 c), `SPEC-388` Nr. 1 und Nr. 7, `SPEC-500`
- Review-Report `2026-12-04-slice-163-review`
- `AGENTS.md` (§3.2, §3.7, §3.8, §4, §6)

**Läufe dieses Verifiers:**

- `make gates` im Worktree auf `54672a9d`: Exit 0 im ersten Lauf; `contract-test` Status PASS, 230 Fälle PASS, 0 FAIL
  (`blf-testing` 230, `open-iam-testing` 0); `stempel-check` gültig; danach Arbeitsbaum sauber (der Lauf schrieb keinen
  Stempel um). `PolicyViolationTest` 123 Fälle, 0 Fehler.
- Die Änderung berührt Dateien außerhalb von `docs/`, `spec/`, `stempel/`, `.claude/`, `.harness/`, die keine
  Markdown-Datei sind (`blf-testing`). Beleg nach
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a), auf `54672a9d`:
  `make durchstich` Exit 0, `make durchstich-keycloak` Exit 0, `make durchstich-ganzer-weg` Exit 0 (Docker lief).
- Mutationsprobe in einer Wegwerfkopie des committeten Stands (`git archive`, eigener Gradle-Lauf je Mutation über
  `make contract-test`-Skript, Grundlauf ohne Mutation grün, 230 Fälle); sieben Mutationen:

  | Mutation | Ort | Ergebnis |
  |---|---|---|
  | M1 Fehlerzweig von `endsUnavailable` auf `false` | `PolicyContract` | erkannt: `POLICY_THROWS_ON_OUTAGE` und `POLICY_VIEW_THROWS_ON_OUTAGE` rot |
  | M2 `viaPort` fängt `Throwable` statt `Exception` | `PolicyContract` | erkannt: `POLICY_UNAVAILABLE_AS_ERROR` rot |
  | M3 `dataSource.view` vor dem `try` | `PolicyContract` | erkannt: `POLICY_VIEW_THROWS_ON_OUTAGE` rot |
  | M4 `unitOfWork.execute` selbst im `try` (Ausnahme der Transaktion zählt als nicht auswertbar) | `PolicyContract` | **nicht erkannt**, Exit 0 |
  | M5 Prüfung der Anzahl der Antworten im Stapel entfernt | `PolicyContract` | **nicht erkannt**, Exit 0 |
  | M6 Stapel-Zeilen aus `ISO-01` von `PolicyPort` entfernt | `PolicyIsolationCases` | erkannt: `POLICY_BATCH_REVERSED` rot |
  | M7 Zeilen nach dem Entzug unter B aus `ISO-03` von `SystemRoleProvider` entfernt | `SystemRoleContract` | erkannt: `ROLE_REVOKE_ALL_TENANTS` rot |

- Nicht gefahren: `make skalierungsmessung`, `make pre-push-probe` (berührt der Slice nicht). Konfliktmarker
  (`<<<<<<<`, `>>>>>>>` am Zeilenanfang) außerhalb des vendored Baums: kein Treffer. Neue Kotlin-Zeilen über 120
  Zeichen: keiner; Suppression: keine.

---

## DoD Zeile für Zeile (Kästchen nicht gesetzt)

| # | Zusage | Befund am Code | Stand |
|---|---|---|---|
| 1 | Je Port der Policy die anwendbaren `ISO-*` benannt, grün gegen konformes, rot gegen verletzendes Double, in der Soll-Liste von `ContractGateTest` | §3 begründet je Port gegen `SPEC-304` Nr. 1 (die Ports stehen dort als „Policy-Port und die Verträge nach `SPEC-388` Nr. 1“); `ISO-01`/`-03` für `PolicyPort`, `SystemRoleProvider`, `CursorKeyProvider`, `ISO-01` für `PolicyDataSource` laufen in den vier `cases`-Listen; Soll-Liste führt sie; je Port Verletzungen mit genauer Menge roter Fälle; M6 und M7 erkannt | erfüllt |
| 2 | `endsUnavailable` im Kontrakt fasst allein `FAILED`/`POLICY_UNAVAILABLE` und die Ausnahme von Sicht oder Port; `Error`, Ausnahme der Transaktion und Fehler im Aufbau des Falls enden nicht als bestandener Fall; `SRP-CT-03`/`CKP-CT-03` ausgenommen | Code erfüllt: `viaPort` fängt `Exception` innerhalb der Transaktion, `Error` (M2), Transaktion und Auswertung des Falls liegen außerhalb; `SRP-CT-03`/`CKP-CT-03` unverändert und in §3 benannt. Belegt sind Port-Ausnahme (M1), Sicht-Ausnahme (M3) und `Error` (M2); die Ausnahme der Transaktion und der Fehler im Aufbau (Anzahl im Stapel) haben keinen Fall (M4, M5) | Code erfüllt, zwei Teilzusagen ohne Beleg (V-1) |
| 3 | `make gates` grün | Exit 0 auf `54672a9d` | erfüllt |
| 4 | Review durchgeführt, Report liegt vor | Report liegt vor, bezieht sich auf `5a258f1e`; die Nacharbeit (Stand `54672a9d`) hat keinen zweiten Review-Lauf | Report vorhanden, Nacharbeit ungeprüft durch Review (V-5) |
| 5 | Doku-Update, falls ein Vertrag berührt | Zelle `make contract-test` in `harness/README.md` nennt [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation); 196 Zeichen, keine Zahl aus dem Bestand; `AGENTS.md` §4 erfüllt | erfüllt |
| 6 | Closure-Notiz mit Lerneintrag | §7 „offen bis zur Closure“ | offen (Closure-Schritt) |
| 7 | Beobachtungs-Register fortgeschrieben | nichts im Diff unter `observations/`; §7 „offen bis zur Closure“ | offen (Closure-Schritt) |
| 8 | Jedes Risiko aus §6 mit Ausgang | alle drei Zeilen „Ausgang: bei Closure“ | offen (Closure-Schritt) |
| 9 | Drei Paarungen getragen | nicht prüfbar vor Closure | offen (Closure-Schritt) |

## Gegen die Listen „Benannt statt gebaut“ und „Ausdrücklich NICHT“

Jede DoD-Zeile gegen §1 und §3 gelesen. Zeile 1 sagt nichts zu, was §1 ausschließt (Persistenz-Ports, Driving Adapter,
Persistenzadapter von `PolicyDataSource`). Zeile 2 nimmt `SRP-CT-03` und `CKP-CT-03` ausdrücklich aus und folgt damit
§3 „Benannt statt gebaut“; F-3 des Reviews (Zeile weiter als §3) ist damit behoben. Zeile 2 sagt aber „Ausnahme der
Transaktion“ und „Fehler im Aufbau des Falls“ zu; §3 nennt beides als Lesart und KDoc, kein Fall trägt es (V-1).
Vorgänger-Grenzen aus `slice-137` (V-4, `ISO-*` ungebaut) sind mit diesem Slice für die vier Ports eingelöst; die
übrigen Verträge nach `SPEC-388` Nr. 1 bleiben benannt (V-3).

## Zur Nacharbeit: F-1 bis F-4 des Reviews

- **F-1 (Linie zwischen Sicht und Port): behoben.** `SPEC-385` Nr. 6 nennt „eine nicht lesbare Datenhaltung“
  `POLICY_UNAVAILABLE`, `SPEC-382` Nr. 1 b) „eine Ausnahme des Adapters“; die Lesart „Ausnahme beim Bilden der Sicht,
  im Lesen der Sicht oder im Port zählt“ deckt beide Sätze. `POLICY_VIEW_THROWS_ON_OUTAGE` ist ein konformes Double ohne
  roten Fall, M3 färbt es rot. Außerhalb von `viaPort` bleiben: die Transaktion der `UnitOfWork`, ein `java.lang.Error`
  (M2 erkannt), das Auswerten des Falls (`getOrThrow`, `oracle`, `single()` entfällt). Offen bleibt, dass die Zusage
  „auch im Lesen der Sicht“ (`view.find` wirft) keinen eigenen Double hat und in §3 und §6 nicht als Restrisiko steht
  (V-2).
- **F-2 (Träger): nicht behoben, Planner-Aufgabe.** §3 trägt je Posten einen Vorschlag; angelegt ist kein Slice.
  `slice-177` (auf `origin/main` inzwischen `in-progress/`) führt weiter „Isolationsfälle der Policy-Ports“ als „nicht
  in diesem Slice“ mit Zeiger auf `slice-163`; die sechs Verträge nach `SPEC-388` Nr. 1 und `POL-CT-20` nennt außer
  diesem Plan kein Slice (V-3).
- **F-3 (DoD Zeile 2 weiter als §3): behoben.** Zeile 2 nimmt `SRP-CT-03` und `CKP-CT-03` ausdrücklich aus.
- **F-4 (Ausnahme-Seite ohne Fall): behoben.** `POLICY_THROWS_ON_OUTAGE` ist konform ohne roten Fall; M1 (Zweig auf
  `false`) färbt es rot.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | DoD Zeile 2 sagt zu, dass eine Ausnahme der Transaktion und ein Fehler im Aufbau des Falls nicht als bestandener Fall enden. Der Code leistet es durch die Lage des `try`, aber kein Double wirft in der Transaktion und keines liefert bei Ausfall eine falsche Anzahl Antworten: M4 (Transaktions-Ausnahme zählt als nicht auswertbar) und M5 (Anzahl-Prüfung entfernt) bleiben grün. Das KDoc von `viaPort` behauptet die Grenze („Die Transaktion der `UnitOfWork` liegt außerhalb“). | DoD Zeile 2; `BEO-ALL/tragende-stelle-ohne-fall`; AGENTS.md §3.7 (Kommentar sagt, was die Stelle hat) | `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/PolicyContract.kt` · „Die Transaktion der `UnitOfWork` liegt außerhalb“; „oracle(decisions.size == asked)“ | ja — Mutation M4 bzw. M5 in `PolicyContract.kt` mit `make contract-test` | DoD-Zusage ohne Fall |
| V-2 | LOW | Die Lesart „Ausnahme in einem Lesen der Sicht (`view.find`) ist nicht auswertbar“ steht in KDoc und §3, hat aber kein Double und steht nicht als Restrisiko in §6; die Zusage hängt am selben `try` wie die Port-Ausnahme und ist darüber nur mittelbar gedeckt. | `SPEC-385` Nr. 6; Plan §3 „Lesart von `endsUnavailable`“ | `…/testing/PolicyContract.kt` · „in einem Lesen der Sicht“; Plan §6 | ja — Double, dessen `find` bei Ausfall wirft, gegen `POL-CT-02` | Lesart ohne Double und ohne benanntes Restrisiko |
| V-3 | MEDIUM | Die Träger der benannten Posten bestehen nur als Vorschlag: kein Slice für `RightsChangeGuard`, `PolicyModelCompiler`, `CalculatedValuePreview`, `EffectiveRoleSource`, `PlannedRelationSource`, `ResponsibilitySource` und für `POL-CT-20`/`POLICY_MAX_DURATION`; `slice-177` zeigt für „Isolationsfälle der Policy-Ports“ weiter auf `slice-163`, das `PolicyQueryPort` ausdrücklich nicht führt. Der Implementer hat `slice-177` nicht angefasst (das ist Sache des Planners, §3). | `SPEC-304` Nr. 1; `SPEC-382` Nr. 8; Plan §3 „Benannt statt gebaut“ | Plan slice-163 §3 · „Je Posten ein Vorschlag für den Träger“; `slice-177` · „Isolationsfälle der Policy-Ports —“ | nein — Suche in `docs/plan/planning` nach den sechs Verträgen und `POL-CT-20` | Benannt statt gebaut ohne angelegten Träger |
| V-4 | INFO | Anwendbarkeit gegen `SPEC-304` Nr. 1 gelesen: stimmt mit der Tabelle; das Orakel von `ISO-03` für `PolicyPort`, `SystemRoleProvider` und `CursorKeyProvider` ruht auf Mitteln des Aufrufers (`revoke`, `assign`, `put`), nicht auf einer Operation des Ports (Lesart, vom Review als F-5 genannt). Die Probe „Mandant ohne Schlüssel“ setzt kein Orakel, das die Spec nicht trägt. | `SPEC-304` Nr. 1; `SPEC-382` Nr. 1 g) | `…/PolicyIsolationCases.kt`, `…/CursorKeyContract.kt` | nein | — |
| V-5 | INFO | Der Review (Stand `5a258f1e`) hat die Nacharbeit nicht gesehen; ein zweiter Review-Lauf fehlt. Außerdem liegt `origin/main` vor dem Merge-Stand (`slice-177` ändert `ContractGateTest` und `MemoryPolicyQuery`); ein Merge ist textuell konfliktfrei (`git merge-tree`), das grüne `make gates` gilt für `54672a9d`, nicht für den Stand nach dem Merge. | AGENTS.md §6 (Beleg nennt den belegten Stand) | Zweigspitze `54672a9d` | ja — `make gates` nach dem Merge | Beleg gilt für den Vor-Merge-Stand |
| V-6 | INFO | Zwei Leerzeilen vor `refuses` in `CursorKeyContract`. | Wartbarkeit | `…/CursorKeyContract.kt` · vor „private fun refuses“ | ja — Formatprüfung | Format |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `SPEC-382` Nr. 1 b), `SPEC-385` Nr. 6, `SPEC-387` Nr. 7 c), `SPEC-388` Nr. 1 und Nr. 7, `SPEC-304` Nr. 1 (auf `origin/main`) | geprüft, ohne Abweichung: Lesart von `viaPort` deckt Ausnahme des Adapters und nicht lesbare Datenhaltung, schließt `Error` aus; `ISO-01`/`-03` sind die anwendbaren Fälle |
| Spezifikation, Sicht, Lastenheft im Diff | geprüft, ohne Befund: der Slice ändert keine Stelle von `spec/` |
| Kommentare (AGENTS.md §3.7) | geprüft, ohne Befund über V-1 hinaus: KDocs im Indikativ, kein Konjunktiv über verworfene Alternativen |
| Stempel (AGENTS.md §3.8) | geprüft, ohne Befund: vier Stempel (`blf-testing`, `open-iam-testing`, JDK 21 und 25); der `make gates`-Lauf ließ den Baum sauber, `make stempel-check` grün |
| Zahlen im Bestand (AGENTS.md §4) | geprüft, ohne Befund: die geänderte Zelle und der Plan nennen keine Zahl aus dem Bestand |
| `harness/README.md` | geprüft, ohne Befund: eine Zelle geändert, 196 Zeichen (Grenze 200) |
| Hard Rules §3.1, §3.2, §3.3, §3.5, §3.6 | geprüft, ohne Befund: keine Suppression, kein Move, keine ADR geändert, keine Schwelle gesenkt |
| Commit-Nachrichten | geprüft: nennen `LH-*`, `ADR-*` bzw. `slice-163`, keine `SPEC-*`/`ARC-*` |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 1 |
| INFO | 3 |

**Finding-Klassen dieses Laufs:** DoD-Zusage ohne Fall · Lesart ohne Double und ohne benanntes Restrisiko · Benannt
statt gebaut ohne angelegten Träger · Beleg gilt für den Vor-Merge-Stand

## Verdikt

**Merge-blockierend:** nein für den Code — er erfüllt die DoD-Zeilen 1, 3 und 5 und Zeile 2 in der Sache; alle drei
Durchstiche und `make gates` sind grün, fünf von sieben Mutationen sind erkannt. **Closure-blockierend:** ja — V-1
(Zeile 2: entweder Fälle für die Ausnahme der Transaktion und die Anzahl im Stapel oder die Zeile um beides kürzen und
beides als „benannt statt gebaut“ führen) und V-3 (Träger anlegen, `slice-177` und `slice-160` nachziehen, bevor der
Slice nach `done/` geht). V-2 gehört als Restrisiko in §6 mit Ausgang. Vor dem Push auf `main` läuft `make gates` auf
dem Stand nach dem Merge von `origin/main` (V-5). Die DoD-Zeilen 4, 6, 7, 8 und 9 sind Closure-Schritte und stehen
offen; Kästchen sind nicht gesetzt.

**Übergabe:** V-1 und V-2 gehen an den Implementer, V-3 an den Planner (Träger anlegen), V-5 an den Implementer
(Merge, `make gates`, zweiter Review-Lauf der Nacharbeit). Die Finding-Klassen gehen in die Slice-Closure §7 und von
dort in den Zähler.

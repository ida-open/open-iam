# Verifikation für Slice 544 vom 2026-12-18

**Review-Art:** Verifikation (DoD und Spec), nicht Code-Review.

**Gegenstand:** `2eff0faea` auf Zweig `slice-544`, Diff `074af8db1..2eff0faea` (Basis ist `git merge-base HEAD main`).
Das Code-Review `2026-12-18-slice-544-code.md` und die Prüfung des Architects entstanden parallel. Sie sind weder
gelesen noch geprüft.

**Rolle:** Verifier · **Modell:** Claude (claude-opus-5-5) · **Datum:** 2026-12-18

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

**Eingangs-Kontext:**

- slice-544 §1 bis §8 am Stand `2eff0faea`: Ziel, „Ausdrücklich NICHT“, DoD, Datei-Tabelle, Lesarten, Zustands- und
  Satztabelle (17 Zeilen), Mutationen, Fall → Ziel, §6.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell); `SPEC-401` Nr. 3 a) und c), Nr. 4 c) bis h),
  `SPEC-124` (`pathChanges`, `branchReturns`), `SPEC-123` (Auswahl eines Prozessschritts), `SPEC-542` Anm. 10 Nr. 7.
- [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a) und b),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md); `AGENTS.md` §3.8, §6;
  `v7.0.0` · `regelwerk/modul-11-verification.md`.

---

## Laufbelege

Selbst gefahren, nicht aus dem Plan übernommen:

- **Gate-Nachweis.** `.harness/state/gates-passed.head` nennt `a7bfe854f`. `tools/harness/working-tree-hash.sh` in
  einem Wegwerf-Arbeitsbaum von `887169d27` ergibt `f2f69f9e…3a6e`, gleich `gates-passed.diffsha`: `make gates` lief
  auf dem Inhalt von `887169d27`, also Code und Stempel. `2eff0faea` ändert danach allein
  `docs/developer/spec-abdeckung.md` (F-3).
- **`make stempel-check`** (3 GB) Exit 0, „Selbstprobe und Stempel gueltig“. Die einzige genannte Einheit ist
  `integration-open-iam-connector-keycloak-jdk21` („Stempel ungueltig … — make integration-test“). Sie ist bekannt und
  eine Closure-Pflicht nach [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a), kein Befund
  gegen diesen Diff.
- **`make umzugsbilanz`** (3 GB) Exit 0: Basis `074af8db1`, Fälle 3059 → 3068, bilanzpflichtig 4, Befunde 0. Die vier
  Hinweise sind genau die vier Zeilen von „Fall → Ziel“.
- **Mutationen** in einer Wegwerfkopie von `2eff0faea` unter dem Scratchpad, je
  `:blf-process:test` unter `MemoryMax=6G`, 11 GB verfügbar, daneben ein fremdes `make gates`:
  - M1 (Prüfbereich der Grenze ab `throughObjectVersion` statt `+ 1`): rot „Rueckwechsel sperrt den N-Zweig bei
    unveraenderter Grundlage“, „irrelevante Fremdaenderung hebt die Grenze nicht auf“, „Replay nach Rueckwechsel
    bleibt bei O“; die übrigen sechs Fälle grün. Damit sind Kopie und Lauf als wirksam belegt.
  - M2 (`Wegwechsel.of` hält alle Regelergebnisse des Kandidaten, ohne den Filter „vor dem Branch“):
    `ProcessWegwechselTest` und `ProcessStandwahlTest` ganz grün (F-2).
  - Die Kopie ist entfernt.
- **Mutationstabelle gegen den Stand.** Zwischen `fef72641c` (Stand der Mutationen in §3) und `2eff0faea` ändert sich
  im Hauptquelltext nichts; der Diff betrifft allein `ProcessStandwahlTest`, `ProcessWegwechselTest` und
  `StandwahlFixture`. Die in §3 genannten Fälle tragen dieselben Namen; neun liegen jetzt in `ProcessWegwechselTest`.
- Keine E2E-Targets gefahren (Closure, siehe DoD).

## Satztabelle gegen Fälle

Orakel aus dem durchgerechneten Zustand von `ProcessStandwahl.choose`, `returnLimited`, `Wegwechsel.of` und
`ProcessKernel.applyStep`. `WEGE` ist `check` → `route` (then `t_cmd`, otherwise `o_cmd`) → je Befehl → `halt`. Die
Regel ist `dept = berichte`. Der Kern wertet `check` auf der jeweils letzten Version aus.

| # | Rechnung | Ergebnis |
|---|---|---|
| 1 | `verschiedene Felder…`: Weg O = N = gelaufen, Felder verschieden → `FOREIGN_CHANGE`, kein `pathChange`. `Abweisung von N…`: Rückgriff auf O, Weg gleich → `wege` = 0, leer | stimmt |
| 2 | v1 `berichte` (p1) → gelaufen `t_cmd`; v2 `vertrieb` (p3): O → `t_cmd`, N → `o_cmd` (nicht erreicht, Felder `null`); hinzugekommen {a3}, kein Befehl betroffen, Grenze leer → `FOREIGN_CHANGE`, N. Erster abweichender Abzweig `route`; Ergebnisse `{check}` von N mit Basis (N, 2, 2); Zahl 1, Rückwechsel leer (N); Ziel `o_cmd`; Audit N, Branch `route`, Schritt `t_cmd` | stimmt |
| 3 | Zweiter Aufruf: gelaufen = N = `o_cmd`, O weicht ab → `FOREIGN_CHANGE`, Weg gleich → `prepare` mit p1, p3, `identityId` `OTHER`, `commandId` `…:o_cmd:1` | stimmt (`SPEC-401` Nr. 3 c)) |
| 4 | Standard-Definition: I1 Ereignis v2 `vertrieb`, Kern lief `check` auf v3 `berichte` → `assign`. N-Befehl nennt `subject` = Identität von p2, also `ADDED_IDENTITY`, O → `END`. Rückwechsel `route`/`assign`/3, Folgeinstanz (3, p2) im selben Commit, `COMPLETED`; I2 `OWN_ADVANTAGE_REJECTED` → `FAILED` | stimmt (e), f)) |
| 5 | Gelaufen `assign`, N gleicher Weg, `p3` blockiert → Rückgriff, O → `END` → `pathChange` mit `OWN_ADVANTAGE_FALLBACK`, Rückwechsel `route`/`assign`/2, keine Folgeinstanz | stimmt (d), e)) |
| 6 | v1 `vertrieb`, v2 `berichte` (Kern → `t_cmd`), v3 `vertrieb`: O = N (`o_cmd`, Felder `null`) → `sameWay`, Grund `null`, Weg weicht vom gelaufenen ab → `BRANCH_CHANGE`, Rückwechsel `route`/`t_cmd`/3 | stimmt (Lesart in §3) |
| 7 | `path_changes` entfernt → decodiert 0 → `…:assign:0` gefunden → Replay, keine Vorbereitung, `COMPLETED` | stimmt (`SPEC-124`) |
| 8 | Erster Commit scheitert am Auswahl-Audit → Zahl 0, `t_cmd`, keine Folgeinstanz, kein Audit; zweiter Lauf → Zahl 1, eine Folgeinstanz, ein Audit | stimmt; Ausnahme bei der Mutation trägt |
| 9, 10 | Nach Rückwechsel (gelaufen `o_cmd`, O-Ergebnis `false`): N nimmt `t_cmd` = `fromTarget`, gelaufen `o_cmd`, Bereich 3..2 leer → `RETURN_LIMIT`, O, `prepare` mit p1, `OTHER`; keine zweite Folgeinstanz; Zahl und Rückwechsel bleiben | stimmt (c) letzter Satz, h)) |
| 11 | v3 ändert allein `other` → `changed(v2, v3)` = {`other`} ∌ `dept` → gesperrt, Audit mit gesperrter Version 3 | stimmt |
| 12 | v3 `vertrieb`, v4 `berichte` → v3 ändert `dept` → frei → `FOREIGN_CHANGE`, N, Wegwechsel nach `t_cmd`, Zahl 2, Rückwechsel bleibt | stimmt |
| 13 | Eintrag `anderer`/`t_cmd` bzw. `route`/`halt` → kein Treffer → `FOREIGN_CHANGE`, N → `t_cmd` | stimmt |
| 14 | Aufgezeichnetes `…:o_cmd:1` → Replay vor der Standwahl, kein Audit, Zahl 1 | stimmt |
| 15, 16 | Ausnahmen (slice-545; Träger `SPEC-441` Nr. 4 f)) | Grund trägt; „Ausdrücklich NICHT“ nennt slice-545 |
| 17 | K-1 im Quellsatz `durchstich`: an `n_first` wirkt N (Y nicht hinzugekommen), nach dem Ereignis an `n_cmd` beträfe N X → `ADDED_IDENTITY`, O → `END`, eine Folgeinstanz, Rückwechsel `route`/`n_first` | Rechnung stimmt; Lauf erst an der Closure |

Zum Ziel nach dem Wechsel: `applyStep` löst es mit `settleBranches` über die gefilterten Ergebnisse auf. Der Kontext
eines folgenden Befehls nimmt `decisionId` aus `instance.results.lastOrNull()`. Deshalb trägt der Filter in
`Wegwechsel.of` (F-2).

## DoD Punkt für Punkt

| DoD-Punkt | Urteil | Beleg |
|---|---|---|
| Wegwechsel in `make test` | erfüllt | Zeilen 1 bis 8 oben; `commandId` mit `pathChanges` in `ProcessKernel.kt`; Folgeinstanz und `processSelection` mit Branch im Commit des Wechsels; F-2 |
| Rückwechselgrenze in `make test` | erfüllt | Zeilen 9 bis 14; „andere Grundlage bei unverändertem Zweigziel“ im Fall „Abweisung von N faellt auf O zurueck“ (0, leer); M1 rot |
| K-1 am produktiven Weg | offen bis zur Closure | Fall „K-1 wechselt nach dem Warteereignis…“ liegt im Quellsatz `durchstich`; die Rechnung stimmt, `make e2e-embedded` läuft an der Closure |
| Zustands- und Satztabelle | erfüllt | 17 Zeilen vor dem Code-Commit (`2f1838efa` vor `fef72641c`); jede Zeile mit Fall, Mutation oder Ausnahme |
| Tags, `make spec-abdeckung`, Matrix | teilweise | `@spec` an jedem neuen und geänderten Fall; Matrix mit Commit, aber vor dem Merge von `main` (F-4) |
| E2E an der Closure | offen | Auslöser nach `SPEC-542` Anm. 10 Nr. 7 liegt vor (Dateien unter `referenzanwendung/`) |
| `make stempel-check` | Befund an der Closure | nennt `integration-open-iam-connector-keycloak-jdk21` → `make integration-test` an der Closure |
| `make gates` grün | belegt für `887169d27` | F-3 |
| Review | entsteht parallel | — |
| Doku-Update `docs/user/regelpakete.md` | erfüllt | Wegwechsel, Rückwechsel und Audit mit Branch beschrieben |
| Closure-Notiz, Register, Risiken, Paarungen | offen | Closure; §6 trägt vier Risiken ohne Ausgang |

Abgleich der DoD mit „Ausdrücklich NICHT“: Keine Liefer-Zeile sagt die Eigenänderung (slice-545), die Prüfung der
Rückkehrbereiche (slice-313) oder `result` (slice-312) zu. Liefer-Punkt 2 nennt Replay, irrelevante Fremdänderung und
unveränderte Grundlage, nicht die Eigenänderung aus h).

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | LOW | Die Datei-Tabelle in §3 nennt `ProzessRechteFixture.kt` (neue Helfer `ref`, `wege`, `followUps`) und `ProcessCommandStepTest.kt` (Anpassung an `Gewaehlt`) nicht. | `v7.0.0` · `regelwerk/modul-09-implementierung.md` §Rücksprungkanten-Regeln | Slice-Plan §3, Datei-Tabelle | ja — `git diff --stat main...slice-544` | Datei-Tabelle gegen Diff |
| F-2 | MEDIUM | Der Filter „Regelergebnisse vor dem abweichenden Branch“ in `Wegwechsel.of` hat keinen Fall. M2 (alle Ergebnisse des Kandidaten) bleibt in beiden Klassen grün. Ohne den Filter erhielte ein Befehl direkt am Ziel die `decisionId` einer späteren, nur vorausgewerteten Regel. Alle Definitionen der Fälle haben eine Regel vor dem Branch. | DoD Liefer-Punkt 1 („passenden Regelresultate“), `SPEC-401` Nr. 4 e), Nr. 3 a) | `ProcessWegwechsel.kt` · `chosen.results.filter { it.stepId in before }` | ja — M2 in einer Wegwerfkopie | tragende Stelle ohne Fall |
| F-3 | INFO | Der Gate-Nachweis deckt den Inhalt von `887169d27`, nicht `2eff0faea`. Die Differenz ist allein die Matrix; `make docs-check-host` dieses Laufs prüft sie mit. | `AGENTS.md` §6 (Beleg mit Commit) | `.harness/state/gates-passed.head` · `a7bfe854f` | ja — `working-tree-hash.sh` | Gate-Nachweis vor dem letzten Commit |
| F-4 | INFO | `main` ist seit der Basis um 29 Commits weiter. Er ändert `ProzessRechteFixture.kt`, `CO-008`, `docs/developer/spec-abdeckung.md`, Stempel und den Keycloak-Stempel. Matrix, `make stempel-check`, `make gates` und E2E laufen daher nach dem Merge neu. | DoD Tags; [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) | `git log 074af8db1..main` | ja — `git merge-base HEAD main` | Closure-Stand weicht von der Basis ab |
| F-5 | INFO | Das Referenzbeispiel legt je Befehlsschritt von I1 eine Folgeinstanz zum selben Ereignis an (zwei, beide `OWN_ADVANTAGE_REJECTED`). Das deckt `SPEC-401` Nr. 4 f) (Eindeutigkeit je Elterninstanz und Schritt). §6 legt die Frage dem Architect vor; K-1 hält „genau einmal“. | §6 drittes Risiko | `ProzessStandwahlPostgresTest` · „je Befehlsschritt von I1 eine Folgeinstanz“ | nein — Spec-Frage | Spec-Frage aus dem Bau |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `ProcessStandwahl`: Wahlfolge `ADDED_IDENTITY` vor `RETURN_LIMIT` vor `FOREIGN_CHANGE`, keine Folgeanlage bei `RETURN_LIMIT` (c)) | geprüft, ohne Befund |
| `returnLimited`: Branch, Ziel, gelaufenes Ziel, Lesemenge der Branch-Regel für N, Versionsbereich nach der gesperrten (e)) | geprüft, ohne Befund |
| `Wegwechsel.of`: Rückwechsel allein bei O, Ersetzen des Eintrags je Branch, Zahl + 1 in derselben Zeilenänderung (`SPEC-124`) | geprüft, ohne Befund |
| `ProcessCommandStep`: Wegwechsel ohne `prepare`, `apply`, `record`; auch nach dem Rückgriff; genau ein `PROCESS_STEP_SELECTION` je Commit mit `branchStepId` (`SPEC-123`) | geprüft, ohne Befund |
| `commandId` mit Wegwechselzahl, 0 erhält den alten Schlüssel (`SPEC-401` Nr. 3 c)) | geprüft, ohne Befund |
| `CO-008` R-47 aufgelöst, KDoc ohne Zwischenausgang | geprüft, ohne Befund |
| `docs/user/regelpakete.md` gegen e) und f) | geprüft, ohne Befund |
| Tags `@spec` an den Fällen von `ProcessWegwechselTest`, `ProcessStandwahlTest`, `ProzessStandwahlPostgresTest` | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 1 |
| INFO | 3 |

**Finding-Klassen dieses Laufs:** tragende Stelle ohne Fall · Datei-Tabelle gegen Diff · Gate-Nachweis vor dem letzten
Commit · Closure-Stand weicht von der Basis ab · Spec-Frage aus dem Bau

## Verdikt

**Merge-blockierend:** nein. Keine Liefer-Zusage ist verletzt: Der Code hält die passenden Ergebnisse, und jede
Rechnung der Satztabelle stimmt mit dem Fall überein. F-2 ist MEDIUM, weil die Sicherung tragend ist und bei M2 kein
Fall rot wird (`BEO-ALL/tragende-stelle-ohne-fall`, §6 zweites Risiko). Sie ist im selben Slice mit einem Fall zu
schließen, dessen Kandidatenweg hinter dem Branch eine weitere Regel auswertet. Offen bis zur Closure bleiben K-1 in
`make e2e-embedded`, alle E2E-Targets nach dem Merge von `main`, `make integration-test` für den Keycloak-Stempel,
Matrix und `make gates` auf dem Stand nach dem Merge.

**Übergabe:** F-1 und F-2 gehen an den Implementer, F-5 geht mit §6 an den Architect. Die Klassen gehen in die
Closure §7.

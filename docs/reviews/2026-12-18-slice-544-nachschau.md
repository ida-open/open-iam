# Review-Report: slice-544 (Nachschau) — 2026-12-18

**Review-Art:** Code, gezielte Nachschau nach dem Code-Review und der Verifikation von slice-544 — gegen Plan,
Entscheidungen und Hard Rules (Modul 10 §Drei Review-Arten). Dies ist die einzige Nachschau.

**Gegenstand:** slice-544, Zweig `slice-544`, Diff `25c33e696..e4edf21fd` (Commits `3a29e4649`, `cf1dd72f2`,
`5ea99e831`, `5f01b6347`, `e4edf21fd`). Geprüft sind (1) die Schließung von F-1 und F-4 des Code-Reviews
(`2026-12-18-slice-544-code.md`) und von F-1 und F-2 der Verifikation (`2026-12-18-slice-544-verifikation.md`),
(2) der Rechtezähler für `END_ASSIGNMENT` nach `SPEC-386` Nr. 6.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 (`3ec2742b8`) ·
**Modell:** claude-opus-5-5 · **Datum:** 2026-12-18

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

**Eingangs-Kontext** (die Verträge, gegen die geprüft wurde — ohne
diese Liste ist der Lauf nicht reproduzierbar):

- slice-544, §1, §2 (DoD), §3 (Lesart Rechtezähler, Zustands- und Satztabelle Zeilen 18 bis 27, Mutationen der
  Nachschau), §6
- `SPEC-386` Nr. 6, `SPEC-401` Nr. 3 b), c) und e), Nr. 4 e) und h), `SPEC-441` Nr. 2 e)
- [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) Nr. 5
- [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 6
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)
- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)
- `AGENTS.md` (Hard Rules, insbesondere §3.3, §3.7)
- Code-Review und Verifikation von slice-544 vom selben Tag

---

## Findings

Spalten gespiegelt aus dem §Output-Schema des Reviewer-Skills; bei Abweichung gilt der Skill bzw.
`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | LOW | Das KDoc des Falls sagt „endet … mit `CONFLICT` als Versuch“; der Fall prüft `RETRY`, Zähler 0 und `current_step`, nicht `step_attempts`. `RETRY` entsteht auch ohne Versuch (`POLICY_RETRY_CODES`). Der Code zählt den Versuch (`finishStepFailure`, `countAttempt` bei Code `null`), der Fall belegt es nicht. | `AGENTS.md` §3.7 | `ProcessRechtezaehlerTest.kt` · `nach \`transactionAttempts\` Wechseln mit \`CONFLICT\` als Versuch` | ja — Mutation `countAttempt = false` für `TransactionFailed`, `:blf-process:test` | Test-KDoc sagt mehr als der Fall |
| N-2 | INFO | Die Mutationstabelle der Nachschau nennt die Stände `3a29e4649` und `5ea99e831`, die bisher nur auf dem Zweig liegen. Nach dem Merge müssen sie auf `main` auflösen; sonst greift die LOW-Regel „Commit löst auf `main` nicht auf“. | Reviewer-Skill (LOW, seit slice-082) | slice-544 §3 · `Wegwerfkopien der Stände \`3a29e4649\` und \`5ea99e831\`` | ja — `git merge-base --is-ancestor` nach dem Merge | — |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Code-Review F-1 (Lesemenge der Grenze) | geschlossen: „Fremdaenderung ausserhalb der Branch-Regel haelt die Grenze“ ändert `role`, das N allein in `t_rule` hinter dem Branch liest. Jede Bedingung von `returnLimited` hat einen roten Fall: Branch und Ziel (Zeile 13), gelaufener Weg (19), Lesemenge (18), Versionsbereich oben und unten (20). Das ist die verlangte Abdeckung der Klasse. |
| Code-Review F-4 (Wechsel von N nach `END`) | geschlossen: „Wegwechsel zu N endet ohne Befehl“ (Zeile 22), Rumpf gegen `SPEC-401` Nr. 4 e) gerechnet: `COMPLETED`, Zahl 1, Ergebnis `check` mit `processBasis` N/2/2, Auswahl-Audit mit Branch `route` |
| Verifikation F-1 (Datei-Tabelle §3) | geschlossen: `ProzessRechteFixture.kt` und `ProcessCommandStepTest.kt` stehen in §3, dazu die neuen Testdateien |
| Verifikation F-2 (Filter vor dem Branch) | geschlossen: „Wegwechsel traegt allein die Regelergebnisse vor dem Branch“ (Zeile 21); `o_rule` wird vorausgewertet und fehlt im Ergebnis |
| `checkEnding` gegen `SPEC-386` Nr. 6 und [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) Nr. 5 | geprüft, ohne Befund. Ohne Standwahl folgt die Prüfung dem Ergebnis von `execute`, mit Standwahl dem `prepared.outcome` vor `apply`. Im Wegwechsel gilt `ends = false`, auch nach dem Rückgriff auf O. Ein Beenden unter `SHARED` rollt zurück, bevor es festgeschrieben wird. Jeder schreibende Weg prüft die Sperre. Kein Pfad beendet eine Zuweisung, ohne den Zähler zu erhöhen. |
| Begrenzung der Moduswechsel | geprüft, ohne Befund: `++changes > transactionAttempts` → `CONFLICT`; `changes` zählt alle Wechsel des Schritts (Replay, `commandModes`, `checkEnding`) |
| Abweisung und Replay | geprüft, ohne Befund: `CommandRejected` entsteht vor `checkEnding`, rollt zurück und erfasst in `fail` unter `SHARED`. Ein Replay liefert `null` vor jedem Handler. Unter `ADVANCE` wechselt es weiterhin nach `SHARED`. `FinalWithoutEffect` endet in eigener geteilter Transaktion. |
| Entfallene Kernregel in `applyWithRights` | geprüft, ohne Befund: Der Schritt beginnt weiter mit `ADVANCE`, die Forderung nach `ADVANCE` unter `SHARED` liegt jetzt im Befehlsschritt |
| Neue Fälle gegen die Spec gerechnet | geprüft, ohne Befund: Sperrfolgen in `ProcessRechtezaehlerTest` (2/3/4 Transaktionen, `revision` 0/1/0), `rightsModes` im Wegwechsel und die vier Aufrufe in `ProcessCommandStepTest` stimmen mit Code und `SPEC-386` Nr. 6 |
| Tags gegen Rümpfe | geprüft, ohne Befund: `@spec SPEC-386 Nr. 6` an jedem Fall zum Zähler, `SPEC-401 Nr. 4 e)`/`h)` an den Grenzfällen, `SPEC-441 Nr. 2 e)` (Wiederholung bei `CONFLICT`) am Wechselfall |
| KDocs im Hauptquelltext (§3.7) | geprüft, ohne Befund: `checkEnding`, `pathChange`, Kopf von `ProcessKernel` beschreiben den Ist-Zustand ohne verworfene Alternative |
| Plan vor Code, §3.3 | geprüft, ohne Befund: `cf1dd72f2` (§1, DoD in §2, §3, §6) liegt vor dem Code in `5ea99e831`, kein `git mv` im Diff |
| Zeilenlänge `src/main` | geprüft, ohne Befund: keine neue Zeile über 120 Zeichen |
| Eigene Mutationen (Wegwerfkopie von `e4edf21fd`, `:blf-process:test`, `MemoryMax=6G`, 10 GB verfügbar, ein fremdes `make gates`) | M1 `checkEnding` lässt Beenden unter `SHARED` ohne Wechsel zu: rot „Beenden nach geteiltem Neubeginn …“, „Wechsel der Sperrmodi …“, „END_ASSIGNMENT ohne Standwahl …“ (3 von 108). M2 Wechsel von `ADVANCE` nach `SHARED` beim Replay im Kern entfernt: rot „Konflikte vor und nach Replay-Umschalten …“, „END_ASSIGNMENT wiederholt unter SHARED …“ (2 von 108). Kopie entfernt. |
| `END_ASSIGNMENT` aus einer Activity (`SPEC-401` Nr. 3 b)) | nicht geprüft: nicht im Diff |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Test-KDoc sagt mehr als der Fall

## Verdikt

**Merge-blockierend:** nein. Die vier Befunde der Vorläufe sind geschlossen, die Klasse aus F-1 ist je Bedingung
abgedeckt. Der Rechtezähler folgt `SPEC-386` Nr. 6 und
[ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) Nr. 5 ohne Lücke zu Lasten der Sicherheit. N-1 ist
eine Überzusage im Test-KDoc ohne Fehler im Code.

**Übergabe:** N-1 geht an den Implementer (im Slice behebbar, ohne weitere Nachschau), N-2 an die Closure. Die Klasse
geht in die Slice-Closure §7. Dieser Report ersetzt keine Verifikation.

# Review-Report: slice-570 — Nachschau zu F-1 — 2026-12-20

**Review-Art:** Code-Review, gezielte Nachschau zum Fehlervertrag der beiden Audit-Schreiber.

**Gegenstand:** slice-570-abweichungen-von-blf-security-angleichen,
[Erstbericht F-1](2026-12-20-slice-570-abweichungen-von-blf-security-angleichen.md#findings).
Basis auf `main` ist `ff91ed37f`. Geprüft ist der Stand `aa7290750` des Slice-Zweigs mit der Korrektur aus `1d81bd393`.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 ·
**Modell:** GPT-6 (Codex) · **Datum:** 2026-12-20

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

- Slice-Plan §3 F59 und Nacharbeit zu F-1,
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit).
- [SPEC-440](../../spec/specification.md#spec-440--objekt--und-relationsports) Nr. 6 d) und
  [SPEC-441](../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) Nr. 2 g) und Nr. 7.
  Suchausdrücke im Vertragsabgleich waren `AuditWriter.append`, `ScopeViolation`,
  `SPEC-440 Nr. 6 d)` und `Kettengeltungsraum`.
- [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5,
  `AGENTS.md` §3.7, §3.8, §4 und §6.

## Findings

F-1 **behoben**. Beide Schreiber prüfen den Mandanten beziehungsweise die Installationskennung jedes Entwurfs
gegen die angegebene Kette und werfen bei Abweichung `ScopeViolation`. Sie prüfen die gesamte Liste vor dem
ersten Aufruf von `AuditLog.append`. Der gemeinsame Fall ruft beide Schreiber über `AuditWriter.append` auf
und verlangt den genauen Ausnahmetyp. Ein eigener Fall verlangt bei der I-JSON-Zahl 2⁵³ genau
`IllegalArgumentException`. Damit unterscheidet der Fall auch die Unterklasse `ScopeViolation` von ihrer Oberklasse.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/adapters/driven/blf-persistence-postgresql/` und `blf/core/blf-security/` | Geprüft, ohne Befund. In `Kettenglieder.append` und `ChainedAuditWriter.validate` steht die Prüfung der Kette vor `AuditJson.requireAppendable`. Beide Schreiber beginnen erst in einer getrennten zweiten Schleife mit dem Schreiben. |
| `referenzanwendung/src/test/` | Geprüft, ohne Befund. Der Kettenfall setzt ein fremdes zweites Ereignis einmal in eine Mandantenkette und einmal in die Installationskette. Der Zahlfall setzt einen unzulässigen zweiten Entwurf in die Mandantenkette. In beiden Fällen wirft schon der Eintritt in den Speicherport einen `AssertionError`. |
| `harness/` | Geprüft, ohne Befund. Die Beschreibung von `make test` deckt die Beobachtung am öffentlichen Port und die getrennten Fehlerausgänge. |

**Laufbelege.** Die vorliegenden JUnit-Berichte der Rotprobe zu `Kettenglieder.append` zeigen auf JDK 21 und 25
je einen Fehler im Fall „beide Schreiber weisen ein Ereignis aus einer fremden Kette mit ScopeViolation ab“.
JUnit meldet an der Prüfung des Testschreibers die tatsächliche `IllegalArgumentException` und die erwartete
`ScopeViolation`. Der erste Schleifendurchlauf prüft die Mandantenkette.
Wegen des Abbruchs ist die Installationsvariante
in dieser Rotprobe nicht separat beobachtet. Das Gate-Protokoll übernimmt für `test-referenzanwendung-jdk21`
und `test-referenzanwendung-jdk25` jeweils den passenden PASS-Stempel. Der Integrationslauf weist
`integration-blf-persistence-postgresql-jdk21` als ausgeführt und bestanden aus. Die Nachschau hat die
Protokolle und den festen Quellstand gelesen.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen. Die Klasse des behobenen F-1 lautet
„Abweichender Fehlervertrag im Testschreiber“.

## Verdikt

**Merge-blockierend:** nein. F-1 ist geschlossen.

**Übergabe:** an den Verifier. Die Änderung an `referenzanwendung/src/test/` löst die E2E-Pflicht an der Slice-Closure
nach [SPEC-542](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 10 Nr. 6 b) und Nr. 7 aus.
Der Nachweis dieser Läufe gehört zur Verifikation.

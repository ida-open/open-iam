# Review-Report: slice-570 — 2026-12-20

**Review-Art:** Code-Review gegen den Slice-Plan und die Konventionen.

**Gegenstand:** slice-570-abweichungen-von-blf-security-angleichen, ausgehend von `f0cbd40fe`.
Geprüft sind die Änderungen am Audit-Writer, seinen Unit-Fällen, den Format- und Loggerfällen,
der Abdeckungsmatrix, den Stempeln, dem Sensor und dem Plan.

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

- slice-570, §3 F58 bis F61, sowie die Abnahmegrenze zu slice-514.
- [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), `ARC-082`.
- `SPEC-222` Nr. 2 c), `SPEC-440` Nr. 6 d), `SPEC-441` Nr. 2 g) und Nr. 7,
  `SPEC-314` Nr. 4 c), `SPEC-352` Nr. 1, `SPEC-382` Nr. 1 b) und Nr. 2 f), `SPEC-128`.
- `SPEC-542` Anm. 10 Nr. 6 und 7 mit `SPEC-513` Anm. 6 Satz 3,
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) und
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5.
- `AGENTS.md` §3.7, §3.8 und §4. Suchbegriffe für den Vertragsabgleich waren unter anderem
  `AuditWriter`, `ScopeViolation`, `installationId`, `ABORTED`, `Log-Handler` und `Kettenglieder`.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Beim selben Paket mit einem fremden Mandanten wirft der Core jetzt `ScopeViolation`, der Testschreiber der PostgreSQL-Integration weiterhin `IllegalArgumentException`. Der gemeinsame Kopplungsfall akzeptiert die Oberklasse für beide Eingabefehler, sodass der abweichende Fehlervertrag im Integrationsaufbau grün bleibt. | `SPEC-440` Nr. 6 d), F59 | `Kettenglieder.kt` · `require(draft.tenantId == scope.tenantId)` und `AuditKopplungCoreTest.kt` · `for (invalid in listOf(tooLarge, foreign))` | Ja, am öffentlichen `append` beider Schreiber im vorhandenen Kopplungsfall mit getrennten Soll-Ausnahmen. | Abweichender Fehlervertrag im Testschreiber |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Prüfpunktformat F58 | Der benannte Fall vergleicht feste Prüfsummen der Formatbytes für zwei benachbarte Long-Werte, den Höchstwert und Installationsvarianten. Die Unicode-Gegenfälle rufen die Formatfunktion auf. Der Plan ordnet die Prüfung am Erzeuger slice-514 zu. |
| Core-Writer und Governance F59 | Der Writer validiert die gesamte Liste vor dem ersten Portaufruf. Der Test zählt bereits den Eintritt in den Port. Positive und negative Zahlgrenzen, ungültige Zeichen und der Konstruktorfall mit verschachtelten und zyklischen Werten haben passende Orakel. |
| Logger F60 und F61 | Der Abbruchfall prüft Fehleridentität und strukturierte Felder einschließlich leerer Parameter und fehlendem Throwable. Die DENY- und FAILED-Fälle prüfen Ausgang und Fehlertyp des fachlichen Aufrufs mit beiden Handlern. |
| Vorliegende Laufbelege | Die JUnit-Berichte der Rotprobe auf JDK 21 und 25 nennen beim Core-Scope-Fall die erwartete und die beobachtete Ausnahme. Das Gate-Protokoll endet mit gültigen Stempeln. Die Formprüfung der Tags meldet null Befunde. |
| E2E-Auslöser | Die geänderten Pfade liegen unter `blf/`, `docs/`, `harness/` (Markdown) und `stempel/`. Keiner gehört zu `referenzanwendung/`, zum Build-Rahmen oder zu den drei in Nr. 7 genannten E2E-Skripten. Für diesen Diff greift kein E2E-Pflichtlauf. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Abweichender Fehlervertrag im Testschreiber

## Verdikt

**Merge-blockierend:** ja. F-1 betrifft den vertraglichen Ausgang einer Audit-Eingabe im Integrationsaufbau.

**Übergabe:** F-1 an den Implementer zur Korrektur und anschließend zur unabhängigen Nachschau.

# Verifikation von slice-574 am Stand 6116ac154 — 2027-01-01

**Review-Art:** Unabhängige Verifikation von DoD, Entscheidungen und Plan gegen Diff vor der Closure.

**Gegenstand:** `a6d4a8a20..6116ac154` auf dem Zweig `slice-574`.

**Rolle:** Verifier nach `.claude/agents/verifier.md` und `v7.0.0` · `regelwerk/modul-11-verification.md`
**Modell:** claude-opus-5-6 · **Datum:** 2027-01-01

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse**.
> Ein `pfad`-Feld auf den geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- Plan und Review-Report von slice-574; Register `BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung`
- [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-QA-14](../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler)
- SPEC-382 Nr. 1 b), SPEC-388 Nr. 1 a) und Nr. 7 e), SPEC-441 Nr. 1 und Nr. 2, SPEC-542 Anm. 10 Nr. 6 und Nr. 7
- `AGENTS.md` (Hard Rules)

---

## Verdikt

Die Regel ist verkörpert, und der Abgleich belegt ihre Anwendung. Kein Befund blockiert. Eine Zeile des Abgleichs
war ungenau (N-1); dieser Bericht stellt sie richtig.

| DoD | Verdikt | Beleg |
|---|---|---|
| Regel in beiden Guide-Dateien | bestätigt | `implement-slice` Schritt 18 und Reviewer-Skill Version 19 gelesen: Anker `seit slice-574`, Durchsetzung und `permanent` in beiden; keine neue Fallpflicht, keine Schwelle |
| Unabhängiger Anwendungsbeleg | bestätigt mit N-1 | Stichprobe am Code, unten |
| Registereintrag `verkörpert` | offen, Closure | `state.md` steht auf „geplant“ |
| `make gates` | bestätigt | Nachweis des Arbeitsbaums nennt `6116ac154`; der geprüfte Tree `eb32cdfdc` ist der Tree dieses Commits, der Hash des Arbeitsbaums stimmt überein. Nicht neu gefahren |
| Review mit Bericht | bestätigt | 0 HIGH, 0 MEDIUM; F-1 und F-2 am Diff von `6116ac154` nachgelesen, beide behoben |
| Verifikation mit Bericht | dieser Bericht | — |
| `make stempel-check` | bestätigt | Selbst gefahren: Exit 0, „Selbstprobe und Stempel gueltig“, keine Integrations- oder Generator-Einheit genannt |
| E2E-Auslöser | kein Lauf geschuldet, Dateiliste in §7 offen | Der Diff ändert vier Markdown-Dateien unter `.claude/`, `.harness/` und `docs/`; keine ist ein Auslöser nach SPEC-542 Anm. 10 Nr. 7 |
| Closure-Notiz, Register, Risiken | offen, Closure | §7 ist leer, beide Risiken aus §6 ohne Ausgang |
| Drei Paarungen | offen | Wellen-Closure |

**Einstufung.** Der Liefer-Punkt ist eine Review-Regel ohne Wirkung auf laufenden Code. Ein Rot-Beleg durch Mutation
entfällt; an seine Stelle tritt der Abgleich am Bestand.

**Abgrenzung.** Keine Zeile der DoD sagt etwas zu, was §1 ausschließt.

## Stichprobe am Code

Gelesen, nicht gefahren.

| Nr. im Review | Stelle | Ergebnis |
|---|---|---|
| 7, „hält“ | `ProcessClaimPlanner.plan`, `verifyExpiredLease` | Urteil bestätigt: Den Stand trägt allein die vermerkte Ladeabweisung, und `ProcessKernelGrundlageTest` löst vier Arten an der Leseprobe aus. Der genannte Ausgang ist ungenau (N-1) |
| 8, „hält“ und V-2 | `DefaultAuthorizationStep.policyAttempt` | Bestätigt. Sicht und Policy liegen im Fang; `SecurityTest` löst geprüfte Ausnahme, `TransactionFailed`, `ScopeViolation` und `Error` an beiden Aufrufen aus. Ein SQL-Fehler fällt unter `catch (_: Exception)` |
| 9, V-1 | `ModelRightsChangeGuard.check` über `outcome` | Bestätigt. Erst `PostgresUnitOfWork.execute` stuft eine `SQLException` ein; `outcome` fängt sie vorher mit `catch (_: Exception)` |
| 10, V-1 | `RuleGraphCalculationPreview`, `failed` | Bestätigt. Die Vorschau meldet den SQL-Fehler nach der ersten Rechnung als `PreviewUnavailable`, davor fängt ihn `outcome` |

V-1 und V-2 weisen nur ab.

## Befunde

### N-1 — Ausgang in Zeile 7 des Abgleichs ungenau (LOW)

- Der Report sagt, eine Ausnahme ohne Code sei `PERSISTENCE_UNAVAILABLE`. Der Code bildet so eine `BlfException` ab,
  deren Code die Leseprobe nicht kennt. Eine Ausnahme ohne Code geht unverändert weiter (SPEC-441 Nr. 2 a)); der Fall
  hält das mit `assertSame` für eine `IllegalArgumentException` fest.
- **Ausgang:** mit dieser Zeile richtiggestellt; der Review-Report bleibt eingefroren.

### N-2 — Wellenzuordnung widerspricht sich (INFO, vorbestehend)

Die Roadmap sagt im Abschnitt zur laufenden Arbeit, slice-574 gehöre zu keiner Welle; der Plankopf und die Zeile von
`wave-019-pruefregeln-und-pruefwerkzeuge` ordnen ihn dieser Welle zu. Die Closure zieht es gerade.

## Plan gegen Diff

- Beide Guide-Dateien, der Review-Report und der Plan stehen in §3. Der Diff enthält keine weitere Datei.
- `state.md` steht in §3 und fehlt im Diff; der Plan legt sie auf die Closure.
- Hard Rules: kein Gate gelockert, keine ADR und kein Stempel geändert, keine Struktur-ID in den Commits.

## Offen für die Closure

1. Folge-Slice in `open/` mit V-1 und V-2: Code und je Stelle die geschuldeten Fälle. Kennung und Schnitt vergibt der
   Planner.
2. `state.md` auf `verkörpert` mit beiden Zielorten, `seit slice-574` und Beleg. Die acht Belege bleiben; V-1 und V-2
   sind ein weiteres Auftreten und gehören als `evidence/slice-574.md` mit dem Folge-Slice als Träger dazu.
3. §7 mit Lerneintrag, `liegt in` je Zielort und der Dateiliste zu den E2E-Auslösern.
4. Je ein Ausgang für die beiden Risiken aus §6.
5. Häkchen der DoD; die Zeile zu den drei Paarungen prüft die Wellen-Closure.

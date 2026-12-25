# Verifikations-Report: slice-762 — Fremde Zeilen in der Policy verwerfen — 2026-12-25

**Review-Art:** Verifikation — Stand gegen DoD, Plan, Spezifikation und Entscheidungen
(`v7.0.0` · `regelwerk/modul-11-verification.md`).

**Gegenstand:** `slice-762`, Zweig `slice-762`, Stand `a752c03c7`, Diff gegen die Basis `246869a59`.

**Skill:** Rolle Verifier, ohne eigene Skill-Datei · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als Tag und Pfad in Inline-Code statt als Link. Ein `pfad`-Feld auf den **geprüften Gegenstand** ist
> davon nicht betroffen.

**Eingangs-Kontext:**

- Plan von `slice-762` §1 bis §8, Code-Review vom 2026-12-25
- Protokolle des Implementers zu den fünf Läufen, Ergebnisse seiner Mutationen, Gate-Nachweis
- SPEC-300 Nr. 5 und Nr. 6, SPEC-385 Nr. 4 bis 6, SPEC-386 Nr. 4, SPEC-388 Nr. 1, SPEC-441 Nr. 1,
  SPEC-542 Anm. 10 Nr. 5 bis 7
- [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c),
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation)
- [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)
- `harness/conventions.md` §Kritikalität von DoD-Punkten

---

## Kritikalität

- **Mandant (P1 bis P7, Q4): sicherheitskritisch.** Geschützt ist die Mandantentrennung. Verletzt gibt die Zeile eines
  anderen Mandanten ein Recht, oder ein Verbot läuft leer.
- **Vertrag der Sicht (P8, P9): sicherheitskritisch.** Geschützt ist, dass ein Ausfall nie Zugriff gibt.

## DoD

| Punkt | Verdikt | Beleg |
|---|---|---|
| Mandant | im Code erfüllt, Beleg unvollständig | Code gegen SPEC-300 Nr. 5 gelesen; P1 bis P7 grün und rot unter eigener Mutation. Für die Sicht mit Zeitgrenze fehlt der Fall (V-1) |
| Vertrag der Sicht | im Code erfüllt, Beleg wie oben | P8 und P9 grün; „Ausfall gilt als Erlaubnis“ macht 29 Fälle rot |
| Jede Zelle in ihrer Stufe, rot unter ihrer Mutation; Satztabelle | erfüllt | alle Zellen auf Unit-Stufe; 35 Läufe mit Mutation des Implementers, alle rot. Danach ändert sich kein Quelltext, den sie prüfen, außer der dort genannten Datei. Satztabelle stimmt |
| `@spec` und Matrix | erfüllt auf `a752c03c7` | Lauf auf `88aab3138`, 0 Befunde; danach kommen allein Matrix und Stempel. Nach dem Einmischen von `main` neu zu erzeugen |
| Gültige Stempel der Integrations- und Generator-Einheiten | erfüllt | Protokolle von `make stempel-check` und `make gates`: keine Einheit genannt |
| E2E an der Closure | entfällt | kein Auslöser, siehe unten |
| `make gates` | erfüllt auf `a752c03c7` | Exit 0; der Nachweis nennt den Commit, sein Baum ist der des Commits. Auf `main` offen |
| Review | erfüllt | frei; F-1 bis F-3 ändern allein den Plan und kommen mit der Closure |
| Closure-Notiz, Register, Ausgang des Risikos „Aufwand“ | offen | §6 und §7 |
| Drei Paarungen | offen | Sache der Wellen-Closure |

Keine Zeile der DoD sagt zu, was §1 ausschließt oder was `slice-434` als Grenze nennt.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Kein Fall liefert der Entscheidung fremde oder vertragswidrige Zeilen über eine Sicht mit Zeitgrenze. `decideForAuthorization` hat dafür einen eigenen Zweig, und die Sicht des PostgreSQL-Adapters läuft immer durch ihn. Fehlt die Hülle allein dort, bleiben alle 501 Fälle von `blf-policy` grün, und eine fremde Beziehung gibt ein Recht. Der gebaute Code ist richtig | DoD „Mandant“; SPEC-300 Nr. 5; [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) | `TenantModelPolicy.kt` · `view.withinPolicyBudget` | ja, Mutation 2 unten | Zweig des Betriebs ohne Beleg |
| V-2 | INFO | In der Tabelle der Dateien in §3 fehlt `harness/sensors/test.md`, das der Diff ändert | Plan §3 | Plan | ja, Diff | Plan weicht vom Stand ab |

Einen Fehler im Code habe ich nicht gefunden. F-1 des Reviews ist bestätigt: Abweisung und Ereignis zu
`POLICY_UNAVAILABLE` hält `ObjectMutationRightsOrderTest`.

## Vorschläge

**V-1:** ein Fall in `ForeignRowsDecisionTest`, die Sicht `Slow` ist dort schon vorhanden. In der Wegwerfkopie ist er
grün, und unter Mutation 2 ist er der einzige rote:

```kotlin
val state = state().link("document_editor", DOCUMENT, IDENTITY)
val foreign = setOf(state.lastEdge())
assertEquals(PolicyDecision(Outcome.ALLOW), decide(Slow(MixedView(state.view()), 0), editors))
viewLog {
    assertEquals(PolicyDecision(Outcome.DENY), decide(Slow(MixedView(state.view(), foreign), 0), editors))
}
```

Dazu KDoc mit `@spec SPEC-300 Nr. 5` und die Mutation in der Tabelle von §3.

**V-2:** die Datei in der Tabelle ergänzen, zusammen mit F-1 bis F-3.

## Eigene Mutationen

Wegwerfkopie von `a752c03c7`, je Mutation alle Fälle von `blf-policy` auf JDK 21; unverändert sind 501 grün.

| Nr. | Mutation | Rot |
|---|---|---|
| 1 | Hülle fehlt an der Entscheidung | 6 |
| 2 | Hülle fehlt allein im Zweig mit Zeitgrenze | **0** (V-1) |
| 3 | Hülle fehlt in der Prüfung auf Vorteile | 1 |
| 4 | fehlendes Objekt gilt als fehlender Wert | 1 |
| 5 | dasselbe allein für das Ziel | 1 |
| 6 | fremde Beziehung wird verwendet, Objekte bleiben geprüft | 5 |
| 7 | vertragswidrige Seite gilt als leer | 1 |
| 8 | Ausfall gilt als Erlaubnis | 29 |

Die Meldungen passen zur Mutation: bei 1 und 6 `ALLOW` statt `DENY`, bei 3 bis 5 `Allow` statt `POLICY_UNAVAILABLE`.

## Plan gegen Code

| Festlegung | Stand |
|---|---|
| Hülle ist `MutationReadView` mit leerem Delta, gesetzt an zwei Stellen | so gebaut |
| `CaseFormView` geht unverändert durch, `checkCandidate` ohne Hülle | so gebaut |
| `evaluate` und `ModelEvaluation.kt` unverändert | so; `make process-proof-check` ist auf dem Endstand ohne Befund |
| Fehlendes Objekt hinter einer Beziehung ist ein Ausfall, außer bei `subject.*` | so gebaut |
| Aufrufertabelle | stimmt mit einer eigenen Suche im Hauptquelltext überein; zu den übrigen Quellen F-3 |
| `MutationReadView`, `count` und Gleichheitsformen nicht geändert | so, kein Diff in `blf-engine` |

## E2E

Kein Auslöser nach SPEC-542 Anm. 10 Nr. 7. Der Diff ändert `blf/core/blf-policy/`, `docs/`, `harness/sensors/` und
`stempel/`. Nichts davon liegt unter `referenzanwendung/` oder `referenzanwendung-typen/`, gehört zum Rahmen oder ist
ein Skript der E2E-Targets. Die geänderten Stempel von `test-referenzanwendung-*` sind kein Auslöser.

## Läufe

| Lauf | Stand | Ergebnis |
|---|---|---|
| `make test`, `make contract-test`, `make stempel-check`, `make spec-abdeckung` (Implementer) | `88aab3138` | Protokolle gelesen, bestanden; sechs Einheiten gefahren, ihre Hashes stehen in den Stempeln |
| `make gates` (Implementer) | `a752c03c7` | Protokoll und Nachweis gelesen, Exit 0 |
| `blf-policy` unverändert und mit acht Mutationen | `a752c03c7` | wie oben |
| `blf-policy` mit dem Fall aus V-1, unverändert und mit Mutation 2 | `a752c03c7` | 502 grün; 1 rot |
| `make gates`, Integration, E2E | — | von mir nicht gefahren |

## Verdikt

**Frei: nein, bis V-1 geschlossen ist.** Es fehlt ein Testfall, kein Code. Kommt der Fall wie vorgeschlagen, sind
danach `make test`, `make spec-abdeckung` und `make gates` zu fahren; eine Nachverifikation braucht es dafür nicht.

## Ausstehend für die Closure

- V-1 im Test, V-2 und F-1 bis F-3 im Plan.
- `main` einmischen: Allein die Matrix steht im Konflikt; sie und die Stempel entstehen dort neu.
- Danach `make stempel-check` auf ungültige Integrations-Stempel ansehen und `make gates` fahren. E2E bleibt ohne
  Auslöser, solange der Zweig gegenüber `main` keine Datei aus Nr. 7 ändert.
- §6 mit Ausgang, §7 mit Lerneintrag, Register.

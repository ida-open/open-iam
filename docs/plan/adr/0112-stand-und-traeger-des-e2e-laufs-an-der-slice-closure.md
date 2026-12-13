# ADR-0112: Stand und Träger des E2E-Laufs an der Slice-Closure

**Status:** Accepted

**Datum:** 2026-12-13

**Autor:** Claude (Architect)

**Supersedes:** [ADR-0102](0102-teststufen-unit-integration-e2e.md), allein in zwei Stellen: Nr. 4 b) in den Worten
„auf dem Stand der Verifikation“ und in der Zeile „Grenze, kein Gate“ der Fitness Function die Zuordnung von Nr. 4 b)
zur Verifikation. Alles Übrige der 0102 gilt fort, darunter Nr. 4 a) (Stempel am Stand der Verifikation), die Liste
der Auslöser in Nr. 4 b), „nie gestempelt“, „Beleg Exit 0 mit Commit“ und Nr. 4 c) und d).

**Bezug:**
[`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[ADR-0102](0102-teststufen-unit-integration-e2e.md) — teilweise abgelöst, siehe `Supersedes`;
[ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) (Nr. 3 a), dort schon durch die 0102 abgelöst);
[ADR-0103](0103-e2e-an-der-slice-closure-je-betroffener-komposition.md) (Proposed, Nr. 2)

**Schärft:** [`SPEC-542`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) (Anm. 10 Nr. 6 b)
und Nr. 11). Diese ADR ändert keine Spec-Datei; die Schärfung landet nach ihrer Annahme mit dem Wortlaut aus
§Folgen für die Spezifikation.

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

[ADR-0102](0102-teststufen-unit-integration-e2e.md) Nr. 4 b) lässt an einer Slice-Closure mit Auslöser alle
E2E-Targets „auf dem Stand der Verifikation“ laufen, und ihre Fitness Function nennt für Nr. 4 b) als Träger die
Verifikation. Den Wortlaut übernahm sie aus [ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)
Nr. 3 a). `SPEC-542` Anm. 10 Nr. 6 b) und Nr. 11 folgen ihr.

Gelebt wird etwas anderes, und zwar schon vor der 0102: Die Verifikation fährt die E2E-Targets nicht und verlangt
keinen Beleg von ihnen. Die Closure fährt sie je Slice einmal, nacheinander, nach dem letzten Merge von `main` in den
Zweig und vor dem Merge nach `main`, und nennt Exit und Commit in der Closure-Notiz. So schreiben es die Rollen-Typen
von Planner und Verifier und der Workflow des Implementers.

Die beiden Stände fallen auseinander, sobald `main` zwischen Verifikation und Closure weiterläuft. Was ein Lauf auf
dem Stand der Verifikation belegt, gilt dann für einen Stand, der nie nach `main` geht: Ein Bruch der Verdrahtung,
der erst aus dem Zusammenführen mit fremden Änderungen entsteht, fiele dort nicht auf. Der Lauf an der Closure hat
diesen Stand im Blick. Der Wortlaut der 0102 verlangt also einen Lauf, der weniger hält als der gelebte, und nennt
einen Träger, der ihn nicht fährt.

Nach dem Konflikt-Pfad ist das kein Fall „die Entscheidung gilt, der Träger irrt“: Der gelebte Ort hält mehr als der
entschiedene. Es ist auch keine Präzisierung im Rahmen von Nr. 4 b), denn sie änderte Stand und Träger, die Nr. 4 b)
und ihre Fitness Function ausdrücklich nennen. Die Korrektur ist diese Folge-ADR.

## Entscheidung

Wir wählen **den Lauf an der Closure auf dem Stand, der nach `main` geht, mit dem Beleg in der Closure-Notiz**
(Option C).

1. **Stand.** Ändert der Diff eines Slice einen Auslöser nach
   [ADR-0102](0102-teststufen-unit-integration-e2e.md) Nr. 4 b), laufen die E2E-Targets je einmal und nacheinander
   auf dem Stand, der nach `main` geht: nach dem letzten Merge von `main` in den Zweig und vor dem Merge nach `main`,
   nicht zugleich mit dem E2E-Lauf eines anderen Slice. Ändert sich danach bis zum Merge nach `main` mehr als
   Dateien der Ausnahme der Spezifikation (Dokumente, `stempel/`; nicht `referenzanwendung/`), laufen sie erneut.
2. **Beleg.** Die Closure-Notiz nennt je Target Exit 0 mit Commit. Ist einer rot, geht der Slice zurück an den
   Implementer; der Merge nach `main` wartet.
3. **Träger.** Die Closure fährt die Läufe und schreibt den Beleg. Die Verifikation fährt die E2E-Targets nicht und
   verlangt keinen Beleg von ihnen; sie hält weiter Nr. 4 a) der 0102 und die Bedingung der vollständigen Umstellung.
4. **Welche Targets** laufen, sagt weiter Nr. 4 b) der 0102. Wird
   [ADR-0103](0103-e2e-an-der-slice-closure-je-betroffener-komposition.md) angenommen, gilt Nr. 1 bis 3 hier für
   die Targets, die ihre Nr. 2 auswählt; ihr Wortlaut „auf dem Stand der Verifikation“ ist vor der Annahme an Nr. 1
   hier anzugleichen.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Wortlaut halten: die Verifikation fährt die E2E-Targets auf ihrem Stand, die Träger werden angepasst | Ein unabhängiger Kontext fährt und belegt; die 0102 bleibt unberührt | Belegt einen Stand, der nach einem Merge von `main` nie nach `main` geht; ein Bruch aus dem Zusammenführen bleibt bis zur Welle-Closure unentdeckt; der Verifier braucht Docker und Speicher für Läufe von mehreren Minuten |
| B — beide: Verifikation und Closure fahren | Unabhängiger Lauf und Lauf am richtigen Stand | Zwei E2E-Läufe je Slice mit Auslöser, ohne dass der erste etwas hält, was der zweite nicht hält; doppelte Last auf einem Rechner, der zwei schwere Läufe zugleich nicht trägt |
| **C — Closure auf dem Stand, der nach `main` geht, Beleg in der Closure-Notiz (gewählt)** | Belegt genau den Stand, der nach `main` geht; ein Lauf je Slice; entspricht den Trägern, keine Änderung an ihnen | Den Beleg prüft kein zweiter Kontext vor dem Merge (Konsequenzen) |
| D — nach dem Merge auf `main` fahren | Stand ist sicher der von `main` | Ein roter Lauf steht schon auf `main`; der Rückweg ist ein Revert, nicht ein Rückgang an den Implementer |

C hält am meisten mit einem Lauf und ändert keinen Träger. A hielte den Wortlaut, aber weniger als heute.

## Konsequenzen

- Positiv: Der E2E-Beleg einer Slice-Closure gilt für den Commit, der nach `main` geht, und nennt einen Commit auf dem
  Hauptzweig.
- Positiv: Spezifikation, ADR und Träger sagen nach der Annahme dasselbe; der Widerspruch zwischen dem Rollen-Typ des
  Verifiers und `SPEC-542` Anm. 10 Nr. 11 entfällt.
- Negativ, akzeptiert: Ob die Closure-Notiz den Beleg nach Nr. 2 trägt und ob sein Commit der nach Nr. 1 ist, prüft
  vor dem Merge kein zweiter Kontext. Akzeptiert, weil die Welle-Closure alle E2E-Targets auf einem frischen Klon fährt
  ([ADR-0102](0102-teststufen-unit-integration-e2e.md) Nr. 4 c)) und ein fehlender oder falscher Slice-Beleg dort als
  Bruch auffällt; ein eigener Prüfer lohnt erst mit dem Trigger unten.
- Folgepflicht (bei Annahme): Die Schärfung nach §Folgen für die Spezifikation landet; der Index führt die 0102 als
  „teils abgelöst durch 0112 (Nr. 4 b), Stand)“; die Verweise der Rollen-Typen von Planner und Verifier und des
  Workflows des Implementers auf „ADR-0102 Nr. 4 b)“ nennen die 0112 daneben. Ihr Inhalt bleibt.

## Folgen für die Spezifikation

Nach der Annahme, in `SPEC-542` Anm. 10:

- **Nr. 6 b)** lautet: „**Slice-Closure, E2E:** Ändert der Diff einen Auslöser nach Nr. 7, laufen alle E2E-Targets
  (Nr. 1) je einmal und nacheinander auf dem Stand, der nach `main` geht: nach dem letzten Merge von `main` in den
  Zweig und vor dem Merge nach `main`, nie gestempelt. Beleg ist Exit 0 je Target mit Commit in der Closure-Notiz.
  Ändert sich danach bis zum Merge nach `main` eine Datei außerhalb der Ausnahme, laufen sie erneut. Ein Diff ohne
  Auslöser fährt keines.“
- **Nr. 11**, der Satz zu den Pflichtläufen, lautet: „Die Pflichtläufe nach Nr. 6 hält kein Gate: a) und die
  Bedingung der vollständigen Umstellung hält die Verifikation der Slice-Closure, b) die Slice-Closure mit ihrem
  Beleg, c) die Welle-Closure.“

Nr. 6 a) bleibt beim Stand der Verifikation.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| Grenze, kein Gate | Nr. 1 und 2: die Closure, Beleg in der Closure-Notiz; Nr. 3: die Verifikation fährt die E2E-Targets nicht; ein fehlender Beleg fällt an der Welle-Closure auf ([ADR-0102](0102-teststufen-unit-integration-e2e.md) Nr. 4 c)) | — |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- eine Welle-Closure einen Bruch der E2E findet, den ein Slice mit Auslöser verursacht hat, dessen Closure-Notiz
  keinen Beleg nach Nr. 2 trägt oder einen Commit vor dem letzten Merge von `main` nennt (ein Fall) — dann ist ein
  zweiter Kontext für den Beleg zu wägen;
- ein Runner mit Docker und Netz hinzukommt, der die E2E-Targets auf dem Stand vor dem Merge fahren kann;
- [ADR-0103](0103-e2e-an-der-slice-closure-je-betroffener-komposition.md) angenommen oder verworfen wird;
- [ADR-0102](0102-teststufen-unit-integration-e2e.md) Nr. 4 abgelöst oder `Deprecated` wird.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-13 | Proposed | — |
| 2026-12-13 | Accepted, Annahme durch den Menschen | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).

# Review-Report: Übernahme von ADR-0196, ADR-0197 und ADR-0198 — 2026-12-23

**Review-Art:** Design — Übernahme gegen die angenommenen Entscheidungen.

**Gegenstand:** `0ae755a8b`, `74394ec59` und `68229fe77` auf dem Zweig `plan-start` (nicht auf `main`). Spezifikation
und Sicht sind aus `68229fe77` gelesen, die Entwürfe aus `6d4deb52c`, `d033c74bd` und `be80df7d9`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse.

**Eingangs-Kontext:**

- [ADR-0196](../plan/adr/0196-abwesenheit-nach-einem-versionswechsel-des-connectors.md),
  [ADR-0197](../plan/adr/0197-abwesenheit-einer-ressource-bestaetigen.md),
  [ADR-0198](../plan/adr/0198-zielbindung-ohne-ressourcenklassen.md)
- SPEC-675 Nr. 3 bis 7, SPEC-676 Nr. 1, SPEC-677 Nr. 2, 4, 7 und 8, SPEC-679 Nr. 1 bis 4, SPEC-681, SPEC-682,
  Sicherheitstests, Bedrohungsregister und `ARC-223`

**Vorgehen:** Ein Skript hat jeden Satz der zitierten Blöcke, jede Fallzeile und die Zeile im Bedrohungsregister in
Spezifikation und Sicht gesucht. Kürzere Einfügungen und alle entfallenen Wörter sind im Wort-Diff von Hand gelesen.
Abläufe sind am Text hergeleitet, nichts ist ausgeführt.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM, blockiert | Nach der zweiten Bestätigung wird der Entzug eines Mitglieds oder Feldwerts nicht `VERIFIED`. SPEC-677 Nr. 4 verlangt für einen Inhalt, den ein anderer Zugang oder jetzt eine andere `connectorVersion` bestätigt hat, einen gesendeten Aufruf mit `APPLIED`; Nr. 7 a) sagt, das gehe vor, „auch nicht nach e)“, also auch bei fehlender Ressource. Der Aufruf trifft ein Objekt, das es nicht gibt, und der Auftrag endet in `QUARANTINED`. [ADR-0197](../plan/adr/0197-abwesenheit-einer-ressource-bestaetigen.md) sagt für diesen Ablauf „Lesen, `VERIFIED`, kein Aufruf“. Vorher war der Fall unerreichbar, weil `ABSENT` dort mehrdeutig war. Der Fehler steckt schon im Entwurf, nicht in der Übernahme | [ADR-0197](../plan/adr/0197-abwesenheit-einer-ressource-bestaetigen.md) Entscheidung Nr. 4 | `spec/specification.md` · „wie ein anderer Zugang“ | ja, `PRV-CT-171` | Zwei Regeln für denselben Fall |
| F-2 | LOW | Der Satz „Für diese Regel, auch wo …“ steht einen Satz später als im Entwurf. Das ist richtig: Er schließt so auch die Abweisung durch das Ziel ein, die `PRV-CT-169` prüft. Anders als bei den beiden anderen fehlt der Vermerk in der ADR | [ADR-0196](../plan/adr/0196-abwesenheit-nach-einem-versionswechsel-des-connectors.md) | §Entwurf der Spezifikation | nein, Review | Folgestelle |
| F-3 | LOW | In SPEC-675 Nr. 5 b) folgt auf den eingefügten Satz zur Bindung ohne Klassen „Es verlangt darüber hinaus“. Das „Es“ hat seinen Bezug auf `approveBinding` verloren | SPEC-675 Nr. 5 b) | `spec/specification.md` · „die übrigen Bedingungen gelten. Es verlangt“ | nein, Review | — |

## Wortlaut

**W-1 (F-1).** SPEC-677 Nr. 4, nach „wie ein anderer Zugang.“:

> Sie gilt nicht, solange die Abwesenheit der Ressource nach SPEC-675 Nr. 6 von zwei Personen bestätigt ist: Ergibt das
> Lesen dann `ABSENT`, ist der Entzug damit erfüllt, ohne Aufruf.

`PRV-CT-171`: statt „Entzug weiter offen“ „Entzug eines vor dem Wechsel bestätigten Mitglieds weiter offen“. Mutation:
„Der Entzug wird trotz bestätigter Abwesenheit gesendet“, rot in `PRV-CT-171`.

**W-2 (F-2, blockiert nicht).** Unter „Mit der Annahme … übernommen“: „- Abweichung: Der Satz zu `SPEC-677` Nr. 4 steht
hinter dem folgenden Satz und schließt so die Abweisung durch das Ziel ein.“

**W-3 (F-3, blockiert nicht).** „`approveBinding` verlangt darüber hinaus …“.

## Antworten auf die gestellten Fragen

- **Wortgleich?** Ja. Kein Satz und kein Fall fehlt; entfallen sind allein Wörter, die der Entwurf ersetzt. Die ADRs
  ändern sich sonst nur in Status, Vermerk und Geschichte.
- **`FOUR_EYES_VIOLATION`, `SEC-534`:** Richtig und vollständig. `SEC-534` und `THR-513` sind eindeutig vergeben.
- **„Bestätigung der Umgebung, die nichts beendet“:** Nötig. Ohne den Zusatz bliebe die erste Bestätigung einer
  Abwesenheit ohne Ereignis.
- **`ARC-223`, Rückverfolgbarkeit:** Richtig. Bindungen von `iam` führen immer Klassen und bleiben erfasst.

## Zusammenspiel

- **SPEC-675 Nr. 5 b):** Die Regeln zu Version, `unprovenOperations`, stabiler Kennung und Bindung ohne Klassen stehen
  nebeneinander. Ohne Klassen sind die Prüfungen je Klasse leer.
- **SPEC-675 Nr. 6:** „der vorige Absatz“ meint weiter „Abwesenheit unter dem aktuellen Zugang“. Der neue Zweifel aus
  dem Versionswechsel läuft über Nr. 5 b) und ist damit bestätigbar. Eine bestätigte Abwesenheit gilt bei einem weiteren
  Wechsel als zuletzt verifiziert.
- **SPEC-679 Nr. 2 bis 4:** Die Ergänzungen verdrängen sich nicht. Der Vermerk zur Bestätigung enthält keine Angaben
  im Sinne von Nr. 4; der Vermerk nach SPEC-675 Nr. 4 e) ist überall mit seiner Stelle genannt, wo beide gemeint sein
  könnten.
- Eine Bindung ohne Klassen führt keine Ressource; die beiden anderen Entscheidungen berühren sie nicht.

## Verdikt

**`68229fe77` nach `main`:** nein. Mit W-1 in einem Folge-Commit ja, ohne weitere Nachschau.

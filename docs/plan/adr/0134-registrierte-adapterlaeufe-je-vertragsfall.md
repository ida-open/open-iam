# ADR-0134: Registrierte Adapterläufe je Vertragsfall in der Abdeckungsmatrix

**Status:** Accepted

**Datum:** 2026-12-20

**Autor:** Codex (Architect)

**Supersedes:** [ADR-0114](0114-kennungen-aus-vertragsberichten-pruefen.md) Nr. 1 und 4 teilweise, für die
Zählung und Duplikatprüfung bei ausdrücklich registrierten weiteren Umsetzungen eines Falls.

**Bezug:** [`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[ADR-0044](0044-vertrag-des-policy-ports.md), [ADR-0117](0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md).

**Schärft:** [`SPEC-545`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 12
Nr. 2 b), 3 a) und b), 4 und 5.

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

`SPEC-078` und `SPEC-299` Nr. 2 c) ordnen jedes Ergebnis seiner Umsetzung zu. Im Bericht trägt
`modul` deren `adapterId` (`SPEC-081`). Im Policy-Vertrag laufen dieselben registrierten Fälle gegen das
Double und den gelieferten Adapter. Beide Ergebnisse gehören in den Bericht. In der Abdeckungsmatrix zählt
ein Fall je Port. Der Leser nach ADR-0114 meldet bei jedem zweiten Ergebnis desselben Falls einen Formfehler.

Die Gegenprobe `b_vertragspaare` liefert denselben Fall aus beiden Testkit-Berichten unter verschiedenen
Adaptern. Der zweite Bericht beansprucht einen fremden Fall. Der andere Fall mit derselben Fixture-Kennung
an einem anderen Port ist zulässig.

## Entscheidung

1. Ein Paar `portId/ruleId` bezeichnet einen Fall. Ein Testkit darf in seiner Katalogzeile für diesen Fall
   mehrere geprüfte Umsetzungen registrieren. Die Zeile führt den Fall einmal mit seiner ersten Umsetzung
   unter `faelle`. `weitereAdapter` benennt die zusätzlichen Umsetzungen aller dort geführten Fälle.
   Jede registrierte Umsetzung verlangt genau ein Ergebnis im selben Bericht.
2. Die Fallliste weist jede gültige Ausführung mit ihrem Modul und Ergebnis aus. Der Fall trägt genau eins zur
   Contract-Spalte bei, wenn alle verlangten Ergebnisse vorliegen und bestanden haben. Ein fehlender Lauf
   oder ein gültiges `FAIL` ergibt null für dieses Paar. Jeder fehlgeschlagene Lauf bleibt sichtbar.
3. Der Leser prüft Anmeldung und Ergebnisse unabhängig von der Reihenfolge der Ergebnisse. Mehrdeutige
   Anmeldungen, fremde Berichte, unregistrierte weitere Umsetzungen, wiederholte oder fehlende Ergebnisse
   ergeben Formbefunde nach `SPEC-545` Anm. 12 Nr. 4. Für Paare ohne Anmeldung weiterer Adapter gilt
   weiterhin die Duplikatprüfung nach der ersten Ergebniszeile über beide Berichte.
4. Schreib- und Prüfziel wenden dieselbe Regel an. Die Kennungsdefinition und Linkprüfung nach ADR-0114
   sowie Vergleich, Gate-Bindung und Exit-Vorrang nach ADR-0117 gelten weiter.

## Alternativen erwogen

| Option | Vorteil | Nachteil |
|---|---|---|
| A — Paarprüfung unverändert | Erkennt jeden zweiten Anspruch auf eine Fixture. | Meldet die zweite beauftragte Ausführung als Formfehler. |
| B — Port, Regel und Adapter überall als Fallschlüssel | Jeder Adapter kann einen eigenen Nachweis liefern. | Ein anderer Adapter verdeckt einen fremden Anspruch aus dem zweiten Testkit. Zwei Umsetzungen zählen als zwei fachliche Fälle. |
| C — Nur ein Ergebnis für die Matrix auswählen | Die Paarprüfung kommt ohne Register aus. | Der Matrixleser verliert den Einzelnachweis und kann einen Fehler der zweiten Umsetzung übersehen. |
| **D — Zusätzliche Ausführungen im zuständigen Katalog registrieren** | Beide Ergebnisse bleiben überprüfbar. Die Zahl der Fälle und der Schutz vor fremden oder doppelten Einträgen bleiben erhalten. | Der Leser muss die erwarteten Umsetzungen mit den Ergebnissen des Berichts abgleichen. |

## Konsequenzen

- Die Abdeckung eines Vertragsfalls lässt sich bis zu jeder beteiligten Umsetzung im Bericht zurückverfolgen.
- Die Registrierung gehört zum Bericht aus derselben Testeinheit. Erzeuger und Leser müssen den Geltungsbereich
  der Anmeldung gleich auslegen.
- Für eine fehlende verlangte Ausführung gibt es einen Formbefund an der Katalogzeile. Wer zusätzliche
  fachliche Fälle registriert, muss diese weiterhin mit einer eigenen gültigen Fixture-Kennung ausweisen.

## Fitness Function

| Prüfung | Regel | Make-Target |
|---|---|---|
| Einzel- und Mehrfachlauf im gestellten Bericht | Zwei registrierte PASS ergeben einen Fall. Ein FAIL in jeder der beiden Positionen oder ein fehlendes Ergebnis ergibt null. Die Fallliste benennt jede gültige Ausführung. | `make spec-abdeckung-selbsttest` |
| Duplikate im gestellten Bericht und über beide Berichte | Zweite Ergebniszeile derselben Umsetzung, unregistrierte Umsetzung, mehrdeutige Anmeldung und fremder Bericht werden beanstandet. Dieselbe Regel an zwei Ports ist zulässig. | `make spec-abdeckung-selbsttest` |
| Katalog und aktuelle Berichte | Das Testkit liefert je angemeldeter Umsetzung und Fixture genau ein zugeordnetes Ergebnis. | `make contract-test` |

## Re-Evaluierungs-Trigger

Ein Vertragsfall benötigt mehrere unterscheidbare Ausführungen für dieselbe `adapterId` im selben Testkit-Bericht.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-20 | Proposed | `slice-375` |
| 2026-12-20 | Accepted nach gemeinsamem Review und Freigabe der Spezifikation durch den Operator | [Design-Review](../../reviews/2026-12-20-adr-0134-design-review.md) |

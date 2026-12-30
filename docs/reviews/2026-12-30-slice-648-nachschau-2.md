# Review-Report: slice-648 — zweite Nachschau vom 2026-12-30

**Review-Art:** Unabhängige Nachschau von F-4 und F-7 am Korrekturdiff

**Gegenstand:** slice-648, Basis `7075c365e` auf `main`, Archivabzug einschließlich „Jüngste Urheber
offener Regeln übernehmen und die Suche am nächsten Befehl begrenzen“ und „Bestätigte Stempel und
Abdeckungsmatrix für die neuesten Träger übernehmen“.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-30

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

**Eingangs-Kontext**

- Erstbericht, erste Nachschau, Übergabe zur zweiten Korrektur und §§1 bis 3 des Plans von slice-648.
  O18 a) aus slice-641, Z7, Z8, Z16 und Z17.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), ARC-004, ARC-086, ARC-087,
  SEC-53, [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md),
  [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md),
  [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
  [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) und
  [ADR-0167](../plan/adr/0167-ende-des-wartens-bei-fremder-aenderung.md).
- `AGENTS.md`, `.claude/agents/reviewer.md`, `.claude/commands/implement-slice.md`, `harness/README.md`.
  Die ergänzende Suche in der Spezifikation nach `ProcessCandidateCauseEvaluation`, `StepReadCauses`,
  `OpenConditionReads`, `BRANCH`, `EVALUATE_RULE`, `Urhebermenge`, `neueste` und `SPEC-401`
  umfasst SPEC-401 Nr. 4 a) und e), SPEC-402 Nr. 7 d) und e), SPEC-457 Nr. 5 und 6
  sowie SPEC-462 Nr. 1 bis 3.

## Ausgang der bisherigen Befunde

| ID | Ausgang | Nachschau |
|---|---|---|
| F-4 | geschlossen | `Evaluator` liest die weiteren Eingänge der offenen Bedingung im selben Aufruf. `ProcessStepEvaluation` übergibt die Mengen aus dem gemeinsamen Lesestand über `OpenConditionReads`. `OpenRoutes` bindet die Ausgabe und `OpenRevocations.original` vereinigt sie mit den Einträgen und den Ursachen von N und Instanz. |
| F-7 | Speicherbedarf korrigiert, HIGH für die wiederholte Wegsuche offen | Die Suche hält die offenen Alternativen auf einem Stapel. Der Fall aus der ersten Nachschau erzeugt keine Menge vollständiger Wege mehr. Die Auswahl kann denselben Schritt nach einem Zusammenlauf weiterhin für jeden davor möglichen Weg besuchen. |
| F-1 bis F-3 | weiter geschlossen | Der neue Aufbau berücksichtigt den gelaufenen Anfang, fehlende Ergebnisse und die bereits festgelegte Richtung einer Regel. Die entsprechenden Gegenproben sind rot. |
| F-5 und F-6 | weiter geschlossen | Die Tags bleiben erhalten. Die Zählung am gesamten Diff seit der Basis ergibt keine neue oder geänderte Kotlin-Zeile über 120 Zeichen in `src/main`. |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-7 | HIGH | Steht nach mehreren Zusammenläufen eine bereits bestätigte Wirkung, die N über die jeweils zweite Alternative erreicht hat, verwirft die Suche einen abweichenden Anfang erst an dieser Wirkung. Sie besucht den Schritt für jede Kombination, sodass der letzte und gültige Weg zum Entzug exponentiell viele Besuche voraussetzt. | SPEC-401 Nr. 4 a) (5), Z16 b), Z17, O18 a) | `OpenRevocations.kt` · `stack.addAll(successors(visit).asReversed())` | nein, Z16 zählt Auswertungen und Übernahmen beim Graphaufbau | Suche je Weg trotz Zusammenlauf |
| F-8 | MEDIUM | Die Klassenbeschreibung beansprucht für jeden Fall dieselbe Prüfung am gespeicherten Objekt und am Kandidaten. Der neue Fall zur offenen Position prüft ausschließlich die Kandidatenauswertung. | AGENTS.md §3.7 | `ProcessStepReadCausesTest.kt` · „je Fall am gespeicherten Objekt und am Kandidaten mit gleicher“ | nein, Vergleich der Aussage mit dem Aufruf | Kommentar sagt mehr als der Code |

### Begründung und Belege

**F-4.** Die echte Engine liefert die Urheber der fachlichen Objektgrundlage, der direkten Eingabe
einschließlich eines Nachtrags ohne Versionswechsel und der Kantenmenge und des Zielattributs.
Der Fall prüft beide Reihenfolgen mit der offenen Position. Der Kernfall prüft die zweite Regel, die
allein O erreicht. Ohne eigenen Eintrag führt deren Urheber zur Abweisung mit
`OWN_ADVANTAGE_REJECTED` und es entsteht keine Wirkung. Die Mutationen lassen die Empfangsmeldung,
die weitere Eingabe, die Kantenmenge, das Ziel und die Übernahme durch den Kern getrennt aus.
`OpenConditionReads` übergibt innerhalb der Kandidatenauswertung ausschließlich die schon
vorgesehene Herkunftsausgabe. Der Aufruf von `evaluateWithCauses` bleibt unverändert.

**F-7.** Die Kombination der beiden vorhandenen Aufbauten reicht zur Herleitung. Wie in Z16 b)
folgen mehrere offene Regeln mit je zwei Zweigen und einem gemeinsamen Nachfolger aufeinander.
Danach steht wie in Z17 die bereits ausgeführte Meldung. N hat in jeder Stufe den rechten Weg
genommen. Nach der Meldung führt eine weitere offene Regel zur betroffenen Vergabe oder zum Entzug.

Die Rückwärtssuche `reachable` lässt alle Vorgänger der Meldung stehen. Nach einem abweichenden Schritt
trägt `Visit.prefix` den Wert `-1`. Bis zur Meldung erzeugt `successors` trotzdem an jeder folgenden
offenen Verzweigung zwei weitere Besuche. Erst an der Meldung scheidet der Weg aus. Die Zahl der Besuche
dieser einen Meldung beträgt pro Durchlauf bei sechs Stufen 64 und bei 25 Stufen 33.554.432.
Dasselbe gilt für eine schon ausgeführte Schreibung. Liegt stattdessen die widersprüchliche Verzweigung
aus Z7 nach den Zusammenläufen, kann auch der Ausschluss des letzten Ziels alle Wege durchlaufen.
Hinzu kommt bei `onlyRevocations` der Durchlauf bis zum ersten Ziel durch `iterator().hasNext()`
vor der erneuten Iteration in `revoke`.

Der neue Z16-Fall zählt die Übernahme der Kantenmenge in `extend`. Er endet vor dem Aufruf von
`candidates`. Das andere Orakel zählt Regelaufrufe und bleibt auch bei den mehrfachen Besuchen grün.
Die wiederkehrende Klasse verlangt vollständige Abdeckung der Suche einschließlich der Auswahl nach
dem Graphaufbau. Die Besuchszahlen folgen aus dem Kontrollfluss. Die Nachschau führte keinen Lastlauf aus.

**F-8.** Für eine offene Kandidatenposition ist die Beschränkung auf den Kandidaten sachlich richtig.
Der neue Fall ruft die Überladung mit `CandidateSubject` auf. Die Hilfsfunktion `both`, die zusätzlich
das gespeicherte Objekt prüft, wird nur in den übrigen Fällen verwendet.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-engine` · Lesung und Ausgabe der Urheber | geprüft, ohne Befund |
| `blf/ports/blf-api` und `tools/repo/ports` · Empfänger und Signaturstand | geprüft, ohne Befund |
| `blf/core/blf-process` · Bindung der Mengen sowie die bisherigen Fälle F-1 bis F-4 | geprüft, ohne Befund |
| `blf/testing/blf-testing` · tatsächliche Kandidatenaufrufe außerhalb F-8 | geprüft, ohne Befund |
| `docs/developer` und `docs/plan/planning` · Nachweise außerhalb F-7 | geprüft, ohne Befund |
| `harness` und `harness/sensors` · Bindung der neuen Fälle | geprüft, ohne Befund |
| `stempel` · Zuordnung zum Korrekturlauf | geprüft, ohne Befund |

Die JUnit-Berichte zeigen vor der Korrektur die zwei roten Kernfälle und einen roten Enginefall.
Danach sind 30 Kernfälle und 17 Enginefälle grün. Die neun gezielten Gegenproben und die vier
Varianten der zweiten Engineprobe wurden anhand ihrer Fehler und der Mutationsdifferenzen abgeglichen.
Das Protokoll des Implementers vom 30. Dezember, 11.05 bis 11.25 Uhr MEZ, belegt
`make -k test contract-test integration-test spec-abdeckung stempel-check gates` mit Exit 0.
Die Nachschau wertete vorhandene Läufe aus. Die vollständigen E2E-Läufe gehören zur Closure.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Suche je Weg trotz Zusammenlauf · Kommentar sagt mehr als der Code

## Verdikt

**Merge-blockierend:** ja, F-7 und F-8.

**Übergabe:** Beide Befunde liegen dem Implementer und der Koordination vor. Die Finding-Klassen
gehen an die Closure. Der Bericht enthält kein Urteil zur DoD.

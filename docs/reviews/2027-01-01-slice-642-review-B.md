# Review-Report: slice-642, Teil B — 2027-01-01

**Review-Art:** Code, gegen Plan, Spezifikation und Konventionen.

**Gegenstand:** `git diff origin/main...0279b7bf1` auf dem Zweig `slice-642`, Basis `c97c531f7`: W7, V1 bis V5, W8 samt
d) und W9.

**Skill:** `.harness/skills/reviewer.md` @ Version 19
**Modell:** claude-opus-5-6 · **Datum:** 2027-01-01

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> `slice-<Kennung>` statt seines Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- Plan slice-642, §3 und §4 zu Teil B; die Reports zu Spezifikation und Plan vom selben Tag
- `SPEC-004` h), `SPEC-124`, `SPEC-166`, `SPEC-382` Nr. 7, `SPEC-401` Nr. 4 a), `SPEC-457` Nr. 6 i), `SPEC-1000`
- [`LH-FA-03`](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [`LH-FA-04`](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [`LH-FA-50`](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)
- [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md),
  [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md)
- `AGENTS.md` (Hard Rules)

Gelesen, nicht gefahren: Kein Test, kein Gate des Codes und keine Mutation lief in diesem Review. Nicht geprüft sind
die drei Fragen, die der Architect parallel beantwortet (Frage je Urhebermenge, Zählung in `blf.recalculation.deferred`,
Belege der Stufen).

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | LOW | Der neue Absatz sagt, die Wartezeit eines nicht gezählten Durchlaufs wachse. `recordFailure` bildet sie aus `attempts` und setzt den Zähler danach zurück; der nächste Durchlauf rechnet mit derselben Zahl, die Wartezeit bleibt gleich. Die Obergrenze von 5 Minuten stimmt. | `AGENTS.md` §3.7; Maintainability | `docs/user/auftraege-und-warteschlangen.md` · „die Wartezeit wächst bis auf höchstens“ | ja — Fall in `make test`, der `nextRunAt` über mehrere Durchläufe vergleicht | Text sagt mehr als die Quelle |
| F-2 | INFO | Ist auf O ein Befehlsfeld offen und endet ein späteres Feld mit einem anderen Fehler, gilt jetzt dieser Fehler statt der offenen Position. Bisher endete die Auswertung am offenen Feld. In Frage kommen vor allem Aufwands- und Zeitgrenze; Regeln verhalten sich ebenso, und es wirkt nichts. Kein Fall hält den Vorrang fest. | `SPEC-401` Nr. 4 a) (5) | `ProcessStepEvaluation.kt` · „if (failure !is OpenConditionReads) throw failure“ | ja — Fall in `make test` | Vorrang zweier Fehler nicht festgelegt |

„Text sagt mehr als die Quelle“ stand schon im Report zu Spezifikation und Plan (dort F-3). Abgedeckt ist die Klasse
für diesen Diff: Alle geänderten Sätze in `docs/user/`, `harness/sensors/` und die KDoc-Blöcke in `src/main` wurden
gegen den Code gelesen; F-1 ist die einzige Abweichung.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf-process`, Urheber der Einträge (W8, d)) | geprüft, ohne Befund: Kandidat O in Regel und Feldern, `OpenRoutes` und `OpenRevocations` je bekannt und offen fragen über `RecordedCauses.of`; Einträge und Ergebnisbezüge tragen die Mengen weiter. Keine Lesestelle ohne Frage gefunden; `unknown` löst die Frage aus und gilt nicht als erlaubt |
| `blf-process`, gesperrter Stand (W9) | geprüft, ohne Befund: `RecordedCauses.none` |
| `blf-process`, Warten (V3 bis V5) | geprüft, ohne Befund: Allein die beiden Ladecodes der Frage werden zum Warten; kein Versuch, Zähler und Logeintrag je Durchlauf, Ereignis bei vermerkter Ladeabweisung. Der gebundene Stand und jeder andere Fehler behalten ihre Folge |
| `blf-engine`, `calculationInputs` (V1, V2) | geprüft, ohne Befund: `TransactionFailed` und `PERSISTENCE_UNAVAILABLE` gehen unverändert weiter |
| `blf-engine`, Signal der Neuberechnung (W7) | geprüft, ohne Befund: nach dem Commit an allen drei Buchungsstellen; eine Ausnahme des Ports ändert nichts |
| `blf-api`, `signaturstand.txt` | geprüft, ohne Befund: allein `calculationInputs` kommt hinzu, wie im Plan |
| `tools/repo/process-proof/soll.tsv` | geprüft, ohne Befund: vier Hashes, je durch die Übergabe von `RecordedCauses` begründet; kein Eintrag entfällt, Auswahllisten und Ortsregeln sind unverändert |
| `ProcessWorkerTest` (`a452ba6ff`) | geprüft, ohne Befund: Das Signal sichert das erste Entfernen im Fenster, die Obergrenze hält weiter die Zusage zum Abstand |
| Merge `c37f1f4e4` mit slice-568 | geprüft, ohne Befund: `ObjectComponent`, `ObjectProcessObjectCommands`, `ObjectProcessRelationCommands` und `EngineObjectWriter` gleichen `origin/main`; Konflikte lagen allein in `harness/README.md` und der Historie der Spezifikation, beide Seiten sind erhalten |
| Tests zu V1 bis V5, W7 bis W9 | geprüft, ohne Befund außer F-2: Jede Zelle der Matrix hat ihren Fall |
| `ProzessUrheberDurchstichTest`, zwei Stufen | gelesen, kein Hindernis gefunden: Attribut, Paket, Auslöser und erwartete Ausgänge passen zum Code. Der Fall lief noch nicht; den Beleg gibt `make e2e-embedded` |
| `spec/specification.md` | geprüft, ohne Befund: gesucht nach `calculationInputs`, „Eingängen berechneter“, `blf.recalculation.deferred`, `stepDeferrals`; gelesen `SPEC-004` h), `SPEC-124`, `SPEC-382` Nr. 7, `SPEC-401` Nr. 4 a) (4) und (5), `SPEC-457` Nr. 6 |
| `docs/user/`, Planung und Chronik | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Text sagt mehr als die Quelle · Vorrang zweier Fehler nicht festgelegt

## Verdikt

**Merge-blockierend:** nein. F-1 wird in diesem Slice berichtigt; eine Nachschau ist dafür nicht nötig.

**Übergabe:** Die Findings gehen an den Implementer, die Klassen in die Closure §7. Der Report ersetzt keine
Verifikation.

## Nachschau

**Gegenstand:** `91b788614`, begrenzt auf `fcc09b8fe` (Spezifikation), `6503a490b` (Code) und `316cf8099` (Plan).
**Skill:** `.harness/skills/reviewer.md` @ Version 19 · **Modell:** claude-opus-5-6 · **Datum:** 2027-01-01

Gelesen, nicht gefahren. Die vorliegenden Berichte von `make test` führen `ProcessOpenPrecedenceTest`,
`ProcessStepReadCausesTest` und `RecalculationDeferralSignalsTest` auf beiden JDKs ohne Fehler.

| Befund | Stand |
|---|---|
| F-1 | erledigt: Die Wartezeit wächst jetzt im Code, der Satz der Anwenderdoku stimmt |
| F-2 | erledigt: `SPEC-401` Nr. 4 a) (5) legt den Vorrang der offenen Position fest, W8 e) belegt ihn |

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | LOW | Die neue Ausnahme gilt nicht, wenn das Berechtigungsmodell nicht lädt: Dann geht der Auftrag nach `PENDING` und zählt. Der Absatz darüber nennt diesen Fall aber ebenfalls `POLICY_UNAVAILABLE`, sodass der Satz ihn mit einschließt. | `SPEC-004` h) und j) | `docs/user/auftraege-und-warteschlangen.md` · „bleibt der Auftrag bei einem Ausfall der Policy“ | ja — `die Pruefung einer abgelaufenen letzten Lease zaehlt allein mit ihrer Buchung` | Text sagt mehr als die Quelle |

| Bereich | Ergebnis |
|---|---|
| `ProcessStepEvaluation`, `Evaluator`, `RelationExpressionReads`: Vorrang der offenen Position | geprüft, ohne Befund: Alle direkten Lesestellen werden vor der ersten Berechnung geprüft, also unabhängig von der Reihenfolge und gleich für Regeln und Felder. Danach werden allein Eingänge gelesen: direkte Positionen, Kanten, Ziele und Regelresultate, auch die der scheiternden Ausdrücke |
| Andere Fehler bei dieser Lesung | geprüft, ohne Befund: Ein Fehler der Datenhaltung und ein fehlender Herkunftsbeleg gehen der offenen Position vor und behalten ihre Folge |
| `RecalculationRunner.recordFailure` | geprüft, ohne Befund: Ohne Versuch folgt die Wartezeit `leaseVersion`, 2 s bis 300 s; gezählte Versuche folgen weiter `attempts`. Umwandlung und Exponent sind begrenzt, ein Überlauf ist ausgeschlossen |
| W8 e), Ergänzung zu W7 | geprüft, ohne Befund: Die Fälle decken die vier Codes, beide Reihenfolgen, Regel und Feld, beide Wege zum Entzug und die Gegenproben; W7 deckt alle drei Buchungsstellen und den gezählten Versuch danach |
| `spec/specification.md`, neue Sätze | geprüft, ohne Befund: `SPEC-004` h) und j), `SPEC-401` Nr. 4 a) (5), `SPEC-457` Nr. 2 und Nr. 6 i) (1) widersprechen einander und dem Code nicht |

**Merge-blockierend:** nein. N-1 kann ohne weitere Nachschau berichtigt werden.

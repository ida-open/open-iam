# Review-Report: Planreview slice-787 — 2026-12-25

**Review-Art:** Plan · **Gegenstand:** slice-787 auf `main` `ffcd48394`; dazu der Entwurf `s-641-zwei-wege-r2.patch` zu
SPEC-401 und SPEC-124, noch nicht auf `main`

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse; ein
> Pfad auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:** SPEC-235 bis SPEC-238, SPEC-241 Nr. 1, SPEC-242 (`PSEUDO-E2E-024`), SPEC-401 Nr. 4 a), SPEC-457
Nr. 5; [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md),
[ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md); Pläne slice-615,
slice-635, slice-641; `AGENTS.md`.

**Verfahren:** nur gelesen. Kein Gate, kein Testlauf.

**Schon gebaut bzw. geplant:** Der Eintrag eines pseudonymisierten Attributs nennt allein seine Eingaben, weder Wert
noch Form (slice-617). `OriginalStateValues` macht eine gescheiterte Auswertung offen und reicht
`PSEUDONYMIZATION_UNAVAILABLE` durch. Den Vergleich gespeicherter Eingaben baut slice-635 (P9). Es fehlt allein der
Vergleich eines Werts, den O erst ausrechnet: Er steht dort als Klartext und hat keine Form.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Zwei Arten von Klartext müssen verschieden enden und sehen gleich aus. Den Wert, den O aus Eingaben ausrechnet, vergleicht die Engine über Formen. Der Klartext einer Version, die vor dem Release entstand, ist nicht entscheidbar. Beide erreichen die Engine als Text an einem pseudonymisierten Attribut. `CandidateSubject` nennt die Herkunft nicht; seine Felder stehen wörtlich in SPEC-457 Nr. 5. | SPEC-238 Nr. 1 c) Satz 3 und e), SPEC-241 Nr. 1 | `OriginalStateValues.kt` · „RecordedValue.Known“; `ProcessVersionHistory.kt` · „fun subject“ | ja — O2 gegen O6 | Herkunft geht verloren |
| F-2 | MEDIUM | O3 ist mit slice-635 belegt: P9 (c) prüft den vernichteten Schlüssel an `evaluateRecorded` bis zur Wahl im echten Prozesskern. O4 überschneidet sich mit P9 (d); eigen ist allein der Ausfall beim Bilden der Formen für den ausgerechneten Wert. | — | slice-635 §3 · P9; Plan §3 · O3, O4 | ja — Review | Doppelte Zellen |
| F-3 | MEDIUM | O6 hat kein beobachtbares Orakel. „O trägt die Form des Schreibers“ sieht niemand; sichtbar ist das Ergebnis eines späteren Vergleichs. Offen bleiben `DETERMINISTIC` nach einem Schlüsselwechsel, `TOKENIZED` mit vorhandenem Eintrag und der Wert ohne Eintrag gegen sich selbst. | SPEC-238 Nr. 1 c), SPEC-237 Nr. 4 | Plan §3 · O6 | ja — O6, O19 | Orakel offen |
| F-4 | MEDIUM | Der neue Text zu offenen Positionen verlangt einen Vergleich: Schriebe O den Wert, den es an der Position schon trägt, ist sie nicht offen. An einem pseudonymisierten Attribut steht Klartext gegen Form. Ohne Formen gilt die Position als offen, und ein Entzug im Zweifel träte ein, den die Spezifikation nicht vorsieht. | SPEC-401 Nr. 4 a) (5), Entwurf | `OriginalStateRecording.kt` · „sameEffect“; slice-641 O16 c) | ja — O20 | Neuer Satz ohne Zelle |
| F-5 | LOW | Die Zellen der Stufe Unit brauchen Engine, Tresor und Prozesskern zugleich. Das leistet `blf-testing` (`ProcessPseudonymKernelWorld`), nicht `blf-process`. | [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) | Plan §3, Dateitabelle | ja — Build-Datei | Testort falsch |
| F-6 | LOW | O14 nennt den Vorlauf nicht: `END_ASSIGNMENT` beendet allein eine Rolle, die dasselbe Paket zugewiesen hat. | SPEC-401 Nr. 1 b) | Plan §3 · O14 | ja — O14 | Aufbau nicht genannt |

## Frage an den Architect (vor dem Start)

Woran erkennt die Engine einen auf O ausgerechneten Wert? Empfehlung: ein Feld an `CandidateSubject`, neuer Satz in
SPEC-457 Nr. 5 a):

> `evaluatedAttributes` nennt die Positionen, deren Wert aus einer erneuten Auswertung stammt (SPEC-401 Nr. 4 a) (2));
> an einem pseudonymisierten Attribut ist er Klartext, und den Vergleich führt SPEC-238 Nr. 1 c). Jeder andere Klartext
> an einem solchen Attribut ist ein Wert ohne Form (SPEC-238 Nr. 1 e)).

Die Formen liefert `Pseudonymizer.equalityForms`. `propose` ist dafür nicht geeignet: Bei
`TOKENIZED` sperrt es die Siegelzeile und scheitert ohne nutzbaren `VAULT`-Schlüssel, obwohl nichts geschrieben wird.

## Wortlaute

**§1, Ziel:** ersetzen

> **Ziel:** Rechnet ein Prozess auf der Ereignisgrundlage O einen pseudonymisierten Wert aus gespeicherten Eingaben aus,
> vergleicht er ihn wie einen geschriebenen. Fällt dabei die Schlüsselverwaltung aus, wartet der Schritt, statt zu
> wählen.

**§2, Liefer-Punkte:** ersetzen

> - [ ] **Vergleich auf O:** Ein auf O ausgerechneter Wert wird mit den Formen seines Klartexts verglichen, ohne
>       Tresoreintrag; der Klartext einer gespeicherten Version nie (O2, O6, O14, O19, O20).
> - [ ] **Ausfall:** Fallen die Formen aus, gibt es keine Wahl und keinen gezählten Versuch (O4).

**§3, Matrix:** ersetzen

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| O2 | Feld mit `eq` zwischen einer Position des auslösenden Objekts und derselben eines Pfadziels; ein neues Release deklariert das Attribut als pseudonymisiert, die gespeicherten Versionen tragen weiter gleichen Klartext | `EVALUATION_ERROR`, die Position ist offen | Unit | jeder Klartext erhält Formen und gilt als gleich |
| O4 | `keys` fällt aus, während O einen ausgerechneten `DETERMINISTIC`-Wert vergleicht; dasselbe mit `TOKENIZED` beim Suchen des Eintrags; danach behoben | keine Wahl, kein gezählter Versuch; danach wirkt der Schritt genau einmal | Unit | Position gilt als offen; Vergleich gilt als ungleich |
| O6 | Schritt 1 schreibt X aus S; O und N ergeben verschiedene Klartexte. Eine spätere Regel vergleicht X mit X eines Objekts M; auf O (a) `DETERMINISTIC`, M gleich, allein unter dem abgelösten Schlüssel, (b) verschieden, (c) `TOKENIZED`, M gleich, Eintrag vorhanden | (a) und (c) gleich, (b) ungleich; O folgt je dem Weg; weder Klartext noch Form in Eintrag, Audit und Log | Unit | Klartext gegen Form verglichen; allein die Form unter dem aktiven Schlüssel; O mit dem Wert von N |
| O14 | `PSEUDO-E2E-024` (f): ein Prozess desselben Pakets weist U vorher die Rolle zu; danach Ablauf wie bisher | wie bisher, dazu: Die Folgeinstanz beendet keine zweite Rolle; `refCount` und Zahl der Einträge folgen allein der Schreibung von N | Unit, E2E | Wert ohne Eintrag gilt als nicht entscheidbar; das Auswerten legt einen Eintrag an |
| O19 | ausgerechneter `TOKENIZED`-Wert ohne Eintrag: `eq(X, X)`, `ne(X, X)`, `exists`, `isNull` | wahr, falsch, wahr, falsch | Unit | fehlende Form gilt als fehlender Wert; dieselbe Position ist nicht entscheidbar |
| O20 | wie O16 c) aus slice-641 an einem pseudonymisierten Attribut: O erreicht den Schreibschritt nur bei einem der möglichen Werte und schriebe den Klartext, den X auf O schon trägt, einmal aus einer gespeicherten Form unter abgelöstem Schlüssel, einmal ausgerechnet; Gegenprobe: anderer Klartext | nicht offen, kein Entzug im Zweifel, Urheber beider Wege; Gegenprobe offen | Unit | Klartext gegen Form gilt stets als verschieden |

**§3, Dateitabelle:** ersetzen

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `CandidateSubject` in `blf-api`, `tools/repo/ports/signaturstand.txt` | update | Herkunft eines ausgerechneten Werts |
| `OriginalStateValues.kt`, `ProcessVersionHistory.kt`, `OriginalStateRecording.kt` in `blf-process` | update | Herkunft bis zum Kandidaten; Gleichheit in O20 |
| `ProcessStepEvaluation.kt` und der gemeinsame Vergleich aus slice-615 in `blf-engine`; Vertrag für die Formen eines Klartexts neben `PseudonymVersionForms` | update / neu | Vergleich ohne gespeicherte Form |
| Umsetzung in `blf-security` über `PseudonymEqualityForms`; `Basiskomposition.kt` | update | Bindung |
| `RecordedFieldEvaluationTest.kt` (`blf-engine`); neue Klasse in `blf-testing` neben `ProcessPseudonymStepTest` | update / neu | O2; O4, O6, O14, O19, O20 |
| `ProzessPseudonymDurchstichTest.kt`, `ProzessPseudonymFixture.kt` | update | O14 |
| `tools/repo/process-proof/soll.tsv`, `docs/developer/spec-abdeckung.md`, `harness/sensors/`, `stempel/` | update | wie bisher |

**§3, Größe:** neu, „etwa 11 Kotlin-Dateien, davon 7 im Hauptcode“.

**§3, Satztabelle:** ersetzen bzw. ergänzen

| Satz | Ausgang |
|---|---|
| (5) „Offen“: Schlüssel vernichtet; Ausfall an gespeicherten Eingaben | Ausnahme: slice-635 (P9) |
| (5) „Offen“: inzwischen pseudonymisiert | O2 |
| (5): gleicher Wert auf beiden Wegen ist nicht offen | O20; übrige Attribute: Ausnahme, slice-641 (O16) |
| (2) letzter Satz; SPEC-238 Nr. 1 c) Satz 3 | O6, O14, O19 |
| [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md), Fitness Function, Teil „pseudonymisiert“ | O2; vernichteter Schlüssel slice-635 |
| DoD Vergleich auf O / Ausfall | O2, O6, O14, O19, O20 / O4 |

**§4, Start:** ergänzen

> Der Architect hat die Frage zu `CandidateSubject` beantwortet, und die Sätze zu offenen Positionen und zu SPEC-457
> stehen auf `main`.

**Rückführung „blockiert“:** streichen; die Frage ist vor dem Start entschieden.

**slice-641:** Bei O16 ergänzen: „An einem pseudonymisierten Attribut gilt c) erst mit slice-787; bis dahin ist die
Position offen.“ Das ist vorsichtiger als die Spezifikation und gibt niemandem ein Recht, kann aber eine Rolle im
Zweifel beenden, sobald slice-648 gebaut ist. **slice-648:** In §1 dieselbe Grenze nennen.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Entwurf `s-641-zwei-wege-r2.patch` | verträglich; seine Regel zu gleichen Werten ergibt O20, die übrigen Sätze berühren diesen Slice nicht |
| Direkt gelesener Klartext der Ereignisversion | kein Eintrag, also nicht „offen“: Der Versuch scheitert wie bisher; keine Lücke dieses Slice |
| Weitergabe von X in andere Felder | schon bei der Übergabe abgewiesen (slice-614, slice-635 T2) |
| slice-704 (B2) | anderer Weg: Dort bildet die Vorbereitung des Befehls die Formen |
| slice-648, slice-780 | keine Abhängigkeit in beide Richtungen |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 4 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen:** Herkunft geht verloren · Doppelte Zellen · Orakel offen · Neuer Satz ohne Zelle · Testort falsch ·
Aufbau nicht genannt

## Verdikt

**Baubar:** in der heutigen Fassung nein. Danach ja, ohne Schnitt, sobald F-1 bis F-4 eingearbeitet sind, der Architect
geantwortet hat, slice-635 und slice-641 in `done/` liegen und der Nutzer den Bau freigibt. Eine Nachschau ist nicht
nötig, wenn die Wortlaute unverändert übernommen werden und der Architect der Empfehlung folgt.

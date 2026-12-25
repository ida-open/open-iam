# Review-Report: Planreview slice-768 — 2026-12-25

**Review-Art:** Plan · **Gegenstand:** slice-768 auf `plan-start` `9df6f07e6`; Code auf slice-296 `a58d6f805`

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse; ein
> Pfad auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:** SPEC-083 bis SPEC-087, SPEC-085 (E2E-042), SPEC-402 Nr. 3 c), SPEC-542 Anm. 10 Nr. 7;
[LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
[LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme); `AGENTS.md` (Hard Rules).

**Verfahren:** nur gelesen. Kein Gate, kein Testlauf.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | N-4 erwartet „keine Prozessinstanz“. Das Nachholen schreibt aber selbst einen neuen Wert und erzeugt ein frisches `ObjectChanged.v2`. Startet der Consumer, beginnt der Prozess dafür zu Recht. Der Fall wird entweder rot, obwohl alles stimmt, oder er zählt so grob, dass er nichts belegt. | SPEC-085, E2E-042: „die **späten** Ereignisse … starten keinen Prozess“ | Plan §3 · N-4 | ja — `make e2e-embedded` | Orakel unterscheidet die Ursache nicht |
| F-2 | MEDIUM | Dass das Recht **entfällt**, belegt keine Zelle: Es fehlt die Frage vor der Änderung. Mit einem Modell, das nie erlaubt, wäre der Fall grün. | SPEC-085, E2E-042 | Plan §3 · N-1 bis N-3 | ja — Vorher-Frage | Wegfall ohne Vorher-Stand |
| F-3 | MEDIUM | §4 schiebt offen in den Bau, wie ein Schritt die Uhr stellt, den Consumer anhält und die Zeile entfernt. SPEC-083 lässt dafür „kontrollierte Fault-Injection-Aktionen“ zu; das Fixture muss sie benennen, sonst liest slice-512 etwas anderes. | SPEC-083, SPEC-087 | Plan §4 · „`in-progress` → `open` (blockiert)“ | nein — Review | Format vor dem Bau nicht festgelegt |
| F-4 | MEDIUM | „Prüft das Fixture gegen das Schema“ setzt einen Prüfer für JSON-Schema voraus. Das Repo führt keinen; eine neue Abhängigkeit braucht Pin, Prüfsumme und eine Angabe im Plan. | `AGENTS.md` §3.1 | Plan §2 · „prüft das Fixture gegen das Schema“ | ja — `make test` | Werkzeug nicht benannt |
| F-5 | MEDIUM | N-7 ändert nur Wert und Zahl der Aufgaben. SPEC-083 verlangt sieben Felder in `expected`; liest der Fall die übrigen nicht, fällt das nicht auf. | SPEC-083 | Plan §3 · N-7 | ja — Mutation je Feld | Orakelfeld ohne Prüfung |
| F-6 | LOW | E2E-042 hat nur den Lauf `distributed`. Trägt der Fall am Kern den Tag ohne Zusatz, führt die Matrix das Szenario als belegt. | SPEC-085, Spalte „Läufe“; SPEC-086 | Plan §2 · „Neue Fälle tragen `@spec`“ | ja — `make spec-abdeckung` | Tag sagt mehr als der Fall |
| F-7 | LOW | Der Haken „ändert Start oder Verdrahtung der Komposition“ trifft nicht zu. | Plan §1 | Plan §2 | nein — Review | Haken ohne Gegenstand |

## Wortlaute

**§3, Matrix** (N-1 bis N-4 und N-7 ersetzen bzw. ergänzen):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| N-0 | vor jeder Änderung, Uhr am Anfang | dieselbe Anfrage, die danach verweigert wird, gelingt über den Driving Port | E2E | Modell erlaubt nie |
| N-1 | wie im Plan | wie im Plan; die Anfrage aus N-0 ist nach der Neuberechnung `ACCESS_DENIED`, vorher noch nicht | E2E | wie im Plan; Recht unabhängig vom berechneten Wert |
| N-4 | danach startet der Consumer; er erhält die späten Ereignisse und das Ereignis des Zurückschreibens | jedes späte: `CAUSES_MISSING`, quittiert, keine Instanz mit seiner `eventId` als `triggerEventId`, keine zweite Aufgabe; das des Zurückschreibens beginnt genau eine Instanz | E2E | Frist nicht geprüft; jedes Ereignis abgewiesen |
| N-7 | je Feld aus `expected` ein geänderter Erwartungswert: `objectState`, `decisionTrace`, `processState`, `audit`, `outbox`, `snapshotVersion` | der Fall wird je Feld rot; `externalEffects` ist `notApplicable` mit Begründung | E2E, als Mutation | Fall liest das Feld nicht |

Der Prozess beobachtet den Objekttyp des geänderten Werts. Für das entfernte Relationsereignis (N-3) gilt aus N-4 allein
`CAUSES_MISSING` ohne zweite Aufgabe, weil kein Prozess darauf wartet.

**§3, Festlegung zum Format** (F-3, F-4), und in §4 die Rückführung „blockiert“ streichen:

> Ein Schritt trägt entweder `command` mit Port, Operation und Eingabe oder `fault` mit genau einer Aktion aus:
> `ADVANCE_CLOCK { duration }`, `PAUSE_CONSUMER { role }`, `RESUME_CONSUMER { role }`, `PURGE_OUTBOX { sentUntil }`,
> `RUN_WORK { work }`. Eine andere Aktion weist die Prüfung ab. `RUN_WORK` führt fällige Arbeit einmal aus und
> ersetzt keine Wartezeit; wer asynchron wartet, pollt nach `SPEC-087`.
>
> Das Schema heißt `scenario.schema.json`. Die Prüfung in `make test` ist eigener Code auf `JsonReader`, ohne neue
> Abhängigkeit: Pflichtfelder, bekannte Felder, Aktionen, Grund bei `notApplicable`. Ein Fall hält Schema und Prüfung
> gleich: Er liest Pflichtfelder und Aktionen aus dem Schema und vergleicht sie mit denen der Prüfung.

N-6 ergänzen: „… mit unbekanntem Feld, mit unbekannter Aktion“, je abgewiesen.

**§2, Haken zu den Tags** (F-6): „Der Fall trägt `@spec SPEC-085 E2E-042, Teil am Kern mit Broker-Double; Lauf
distributed: slice-512`.“ **§2** (F-7): Den Haken zu Start und Verdrahtung streichen.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Ist-Angaben | stimmen; Nachholen mit und ohne Zeile und `CAUSES_MISSING` sind belegt, ohne Modell und ohne Prozess |
| Registriertes `role` ohne Nennung im Fixture | richtig; SPEC-083 bleibt gewahrt |
| Vorgänger slice-073, Folge slice-512 | stimmen; `wave-004-kern` nennt den Slice |
| `tests/e2e/` als Eingang beider Läufe | richtig. Grenze: Eine spätere Änderung allein dort ist nach SPEC-542 Anm. 10 Nr. 7 kein Auslöser der E2E an der Closure; das betrifft erst slice-512 |
| Größe | passt in einen Slice |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 5 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen:** Orakel unterscheidet die Ursache nicht · Wegfall ohne Vorher-Stand · Format vor dem Bau
nicht festgelegt · Werkzeug nicht benannt · Orakelfeld ohne Prüfung · Tag sagt mehr als der Fall · Haken ohne Gegenstand

## Verdikt

**Baubar:** ja, sobald die Wortlaute eingearbeitet sind und slice-073 in `done/` liegt. Eine Nachschau ist nicht nötig,
wenn sie unverändert übernommen werden.

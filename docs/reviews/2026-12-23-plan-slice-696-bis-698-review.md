# Review-Report: Pläne slice-696, slice-697 und slice-698 — 2026-12-23

**Review-Art:** Plan — Slice-Pläne gegen Spezifikation und Entscheidung, vor `next/`.

**Gegenstand:** Zweig `plan-start`: slice-697 und slice-698 am Stand `e9a67868f`, slice-696 am Stand `8a6a219a3`; dazu
die Reihenfolge in `wave-016` und die Startbedingungen von slice-659, 694 und 687. Der Übergang von slice-302 ist gegen
dessen Zweig am Stand `34b5969a4` gelesen.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse.

**Eingangs-Kontext:**

- [ADR-0207](../plan/adr/0207-zielbindung-mit-unausfuehrbarem-rest-stilllegen.md)
- SPEC-675 Nr. 7 f), SPEC-677 Nr. 2 a), SPEC-679 Nr. 2, Nr. 3 und Nr. 4 e), SPEC-682 (`PRV-CT-202`, `PRV-CT-203`),
  `SEC-538`
- SPEC-340 Nr. 3 d) und Nr. 7, SPEC-401 Nr. 2 und Nr. 4 d), SPEC-402 Nr. 7 (Stand `0926afb46`), SPEC-461 Nr. 3 und Nr. 6

**Vorgehen:** Jeder Teilfall der beiden Fälle und jeder Satz in SPEC-675 Nr. 7 f) ist einer Zelle zugeordnet, danach je
Mutation geprüft, ob ihre Zelle rot wird. Bei slice-696 ebenso für SPEC-402 Nr. 7 f). Nichts ist ausgeführt.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Der Plan setzt eine Sperre voraus, die slice-302 nicht hat. Auf dessen Zweig nennt der Plan weder Sperre noch slice-696, will die Prozessbefehle nicht anfassen, und `ObjectProcessObjectCommands.kt` prüft keine Validierung. Geht slice-302 so nach `done/`, schreibt ein Prozess bis slice-696 still an einer verletzten Validierung vorbei. Außerdem heißen S1 bis S6 dort schon die Zellen zu den beiden Sichten; „S1 kehrt sich um“ träfe eine Zelle, die bleiben muss | SPEC-461 Nr. 3 a) | slice-696 §1, §2; slice-302 | ja, Text und Zelle | Übergang |
| F-2 | MEDIUM | A6 erwartet `EVALUATION_BASIS_DORMANT`, wenn eine ruhende Beziehung das Ergebnis bestimmt. Für eine Validierung gilt das nicht: Die Ablehnung in einer Sicht lehnt ab, der Code gilt für `DECIDE` und unbestimmte Attribute, und die nennt keine Validierung. Wer A6 baut, liefert den falschen Code. W4 nutzt denselben Code | SPEC-340 Nr. 3 d) (2) und Nr. 7 a), SPEC-461 Nr. 3 f) | slice-696 §3 | ja, Zelle | Erwartung gegen den Text |
| F-3 | MEDIUM | Die Urheber der gelesenen Stände sind am Relationsbefehl allein mit `unknown` geprüft (D2d). Der Handler ist eigener Code: Vereinigt er die Menge erst nach der Vorteilsprüfung, bleibt jede Zelle grün, und U verschafft sich über `CREATE_RELATION` eine Beziehung | SPEC-402 Nr. 7 f) | slice-696 §3 | ja, Mutation | Satz ohne Zelle |
| F-4 | MEDIUM | Keine Zelle belegt, dass die Stilllegung bei einem nicht zugelassenen oder nicht nachgewiesenen Connector gelingt. SR-1 liest dort nur den Rest, SR-2 läuft im Aufbau ohne Umsetzung. Gälte `DENIED` als brauchbar, wäre die Bindung nie stillzulegen, und alles bliebe grün. Ebenso fehlen Versionssperre und fehlende Zuordnung (3. und 5.) und die erneute Frage statt der gehaltenen Antwort | SPEC-675 Nr. 7 f) (2), SPEC-677 Nr. 2 a) 3. bis 6., `PRV-CT-202` | slice-697 §3 | ja, Mutation | Satz ohne Zelle |
| F-5 | LOW | „Scheitert schon das Ermitteln, wirkt der Befehl nicht“ hat keine Zelle für den Fall, dass N auch einen Vorteil bringt. A7 prüft ihn ohne Vorteil | slice-696 §1 | slice-696 §3 | ja, Zelle | Satz ohne Zelle |
| F-6 | LOW | Die Satztabelle ordnet SPEC-461 Nr. 3 c) den Auswertungsfehlern zu. c) sagt etwas anderes: Eine Relation, die nicht beim Objekt beginnt, prüft das Objekt nicht erneut. Dafür fehlt die Zelle. Der Satz zum angelegten Objekt verweist auf A1, das die Urheber nicht prüft | SPEC-461 Nr. 3 c), SPEC-402 Nr. 7 f) | slice-696 §3 | ja, Zelle | Satz ohne Zelle |
| F-7 | LOW | `statedBy` im Rest und die Form von `causeCode` haben keine Zelle; dass `BINDING_ABANDONED` gemeldet wird, hat keine Mutation | SPEC-675 Nr. 7 f), SPEC-677 Nr. 6 a), SPEC-679 Nr. 2 | slice-697 §3 | ja, Zelle | Satz ohne Zelle |
| F-8 | LOW | Die Satztabelle nennt die Abweisungen „in dieser Folge“. Der Text legt keine Folge fest, und keine Zelle prüft sie | SPEC-675 Nr. 7 f) (2) | slice-697 §3 | nein, Review | Behauptung ohne Grundlage |
| F-9 | LOW | Die Naht trägt in beiden Plänen nicht. slice-697: Ist `abandonBinding` im ersten Teil stets `OPERATION_NOT_RELEASED`, sind SR-3 bis SR-13 dort nicht prüfbar. slice-698: BB-15 verlangt im ersten Teil die Feststellung aus dem zweiten | — | slice-697 §4, slice-698 §4 | nein, Review | Naht |

F-1 ist zu beheben, bevor slice-302 nach `done/` geht. F-2 und F-3 vor `next/` von slice-696, F-4 vor `next/` von
slice-697. Die übrigen gehen mit demselben Nachzug mit.

**Klasse „Satz ohne Zelle“:** Sie trat schon in den Berichten zu slice-688 bis 694 und zu slice-695 auf. Verlangt ist
deshalb die ganze Abdeckung: SPEC-675 Nr. 7 f) (1) bis (5) und der Satz zu Validierungen in SPEC-402 Nr. 7 f) sind hier
vollständig durchgesehen; offen sind allein F-3 bis F-7.

## Korrekturen

**F-1,** slice-302, §3, neue Zellen; das Präfix ist dort frei:

| Zelle | Klasse | Erwartung | Rote Mutation |
|---|---|---|---|
| PB1 | Objekt- und Relationsbefehl eines Prozesses auf einen Typ mit aktiver Validierung, auch einer nicht zutreffenden | `PORT_NOT_CONFIGURED`, nichts geschrieben | der Befehl schreibt ohne Auswertung |
| PB2 | derselbe Befehl auf einen Typ ohne aktive Validierung | geschrieben | die Sperre gilt für jeden Typ |

Dazu in slice-302 §4 der Satz zu `ObjectProcessObjectCommands.kt`: „Die Datei erhält allein die Sperre nach PB1 und
PB2; die Auswertung liefert slice-696.“ Ebenso `ObjectProcessRelationCommands.kt`. Ist die Sperre dort schon
beauftragt, genügt es, ihre Zellen anders als S1 bis S4 zu nennen.

slice-696, §1: „Die Zelle PB1 aus slice-302 kehrt sich um: Eine Regel, die nicht zutrifft, lässt den Befehl jetzt wirken
(A1, A2). PB2 und S1 bis S6 bleiben grün.“ §2: „PB2 und S1 bis S6 aus slice-302 bleiben grün. PB1 ersetzen A1 und A2“.

**F-2,** slice-696:

- A6, Klasse: „Ruhende Beziehung: Die Validierung lehnt allein in einer Sicht ab, je Sicht ein Lauf. Eigener Lauf:
  Ausdruck scheitert (`EVALUATION_ERROR`). Beides auch bei `DELETE_RELATION`“.
- A6, Erwartung: „`VALIDATION_RULE_REJECTED` bzw. `EVALUATION_ERROR`, nichts geschrieben“.
- A6, Mutation: „allein eine der beiden Sichten zählt; der Fehler gilt als ‚nicht verletzt‘“.
- W4, Klasse: „N nützt U, und die Validierung endet mit `EVALUATION_ERROR` bzw. `EVALUATION_BUDGET_EXCEEDED`“.

**F-3,** slice-696, D2a:

- Klasse, am Ende: „Eigener Lauf: `CREATE_RELATION` legt eine Beziehung an, die U ein Recht gibt“.
- Mutation, am Ende: „; je Handler“.

**F-4,** slice-697:

- SR-2, Erwartung, am Ende: „Je eigener Lauf gelingt die Stilllegung ebenso, wenn die Umsetzung eingebunden ist und die
  Zulassung `DENIED` ist, der Nachweis fehlt, die Bindung vor der manuellen Sperre wegen der Connector-Version gesperrt
  war oder die Zuordnung des Betreibers fehlt; im vorletzten Lauf steht ein Entzug ohne Auftrag aus“.
- SR-2, Mutation, am Ende: „; je Grund: Der Connector gilt als brauchbar“.
- SR-9, Erwartung, am Ende: „Eigener Lauf: Die gehaltene Antwort ist `DENIED`, die erneute Frage liefert `ADMITTED` bzw.
  `UNAVAILABLE`: `BINDING_IN_USE`“.
- SR-9, Mutation, am Ende: „; die gehaltene Antwort zählt statt der erneuten Frage“.
- Satztabelle, Zeile „Noch ausführbar“: „SR-9 bis SR-12; SR-2“.

**F-5,** slice-696, A7:

- Erwartung, am Ende: „Nützt N zugleich U: gleich, kein Rückgriff auf O“.
- Mutation, am Ende: „; der Ladefehler führt zu O“.

**F-6,** slice-696:

- A9, Klasse, am Ende: „; `CREATE_RELATION`, deren Ziel eine Validierung verletzt, die Quelle nicht“. Erwartung: „alle
  wirken, keine Auswertung an `identity` bzw. am Ziel“. Mutation, am Ende: „; das Ziel wird geprüft“.
- A1, Erwartung, am Ende: „der angelegte Stand führt allein die Urheber der Instanz und der geschriebenen Werte“.
  Mutation, am Ende: „; das angelegte Objekt bringt `unknown` ein“.
- Satztabelle: „c): Relation, die nicht beim Objekt beginnt | A9“ und, neu, „Nr. 6: Fehler der Auswertung | A6“.

**F-7,** slice-697:

- SR-5, Erwartung, am Ende: „Nach P1 nennt der Rest P1 als `statedBy`, nach der Änderung niemanden“. Mutation, am Ende:
  „; `statedBy` überdauert die Änderung“.
- SR-7, Erwartung, am Ende: „`causeCode` in anderer Form: `SCHEMA_VALIDATION_FAILED`“. Mutation, am Ende: „; jede Form
  wird angenommen“.
- SR-2, Mutation, am Ende: „; `BINDING_ABANDONED` fehlt in der Outbox“.

**F-8,** slice-697, Satztabelle: „(2) Abweisungen“ statt „(2) Abweisungen in dieser Folge“.

**F-9:**

- slice-697 §4, letzter Satz: „Im ersten Teil laufen alle Prüfungen und die erste Bestätigung; der Aufruf, der `true`
  lieferte, ist bis zum zweiten Teil `OPERATION_NOT_RELEASED`. SR-10 und der Teil von SR-13 zu `BINDING_ABANDONED`
  gehören zum zweiten Teil.“
- slice-698 §4, nach „ohne Ende stehen“: „Der Lauf mit zwei Feststellungen in BB-15 gehört zum zweiten Teil; bis dahin
  bleibt `lateEffectsExcluded` `OPERATION_NOT_RELEASED` (SR-19).“

## Antworten

1. **Abdeckung slice-697 und slice-698:** vollständig bis auf F-4 und F-7.

   | Quelle | Träger |
   |---|---|
   | `PRV-CT-202` | SR-1 bis SR-16 und SR-21; die zwei Teilfälle mit ungeklärtem Aufruf BB-1 |
   | `PRV-CT-203` | BB-2, BB-3, BB-5 bis BB-8, BB-10 bis BB-12, BB-14, BB-15, BB-17; ohne ungeklärten Aufruf SR-20 |
   | `SEC-538` | SR-2 bis SR-13; BB-2, BB-5, BB-11 |
   | SPEC-675 Nr. 7 f) | (1) SR-1, BB-1, BB-2, BB-4; (2) SR-3 bis SR-12, BB-1; (3) SR-2, SR-14 bis SR-18, BB-16, BB-17; (4) BB-2 bis BB-9, BB-18; (5) BB-11 bis BB-13 |

2. **Schnitt und Übergang:** Der Schnitt trägt. Bis slice-698 weist SR-19 jeden Rest mit ungeklärtem Aufruf ab; kein
   Bereich wird zu früh frei. Vor slice-687 gibt es kein Release, also keinen Bestand aus der Zwischenzeit.
3. **Reihenfolge:** 659, 697, 698, 694, 687 steht in `wave-016` und in allen fünf Startbedingungen gleich. Alles, was
   die Zellen voraussetzen, liegt davor: Bereiche (667, 679), Nachweis (684), Zulassung (689, 690), Übernahme (695).
   slice-694 trägt die Stilllegung als sechste Stelle (PV-15).
4. **D2g trägt.** Ohne sie bliebe grün, wer allein die Sicht ohne ruhende Beziehungen beobachtet. Der Fall ist
   herstellbar: Die Validierung weist wegen Z ab, bis U Z ändert; danach lehnt keine Sicht ab. Umgekehrt ist nichts zu
   prüfen, weil die zweite Sicht nie mehr Beziehungen enthält als die erste.
5. **D2a bis D2f** passen zu SPEC-402 Nr. 7 f), bis auf den Relationsbefehl (F-3) und das angelegte Objekt (F-6). Die
   Kantenmenge, die ein Relationsbefehl selbst ändert, zählt schon über Bestehen und `max`.
6. **Übergang von slice-302:** im Ziel richtig, am heutigen Stand von slice-302 nicht (F-1).

## Hinweis an den Architect

SPEC-461 Nr. 3 d) und `REG-E2E-014` nennen eine Validierung, die mit `EVALUATION_BASIS_DORMANT` endet. Nach SPEC-340
Nr. 3 d) (2) und SPEC-461 Nr. 3 f) ist sie mit einem gültigen Paket nicht herstellbar. Der Teilfall in `REG-E2E-014`
braucht einen anderen Aufbau: „mit ruhender Beziehung (Ablehnung in einer Sicht)“. Keine der drei Planungen hängt daran.

## Negativbefunde

- Die Mutationen in SR-3 bis SR-21 und BB-1 bis BB-18 treffen ihre Zelle.
- `make umzugsbilanz` ist für SR-19 und die umgekehrte Zelle aus slice-302 vorgesehen.
- Der Vorrang des eigenen Vorteils in slice-696 (W1 bis W4) stimmt mit SPEC-401 Nr. 4 d) überein; dass ein Eintrag in Z
  auch O abweist (D2a), ebenso.
- Größe: 21, 18 und 25 Zellen bei je drei Liefer-Punkten sind vertretbar.

## Verdikt

- **slice-697:** trägt; F-4 vor `next/` nachziehen. Nicht blockierend für die Einordnung in die Welle.
- **slice-698:** trägt; allein F-9.
- **slice-696:** trägt im Ansatz; F-2 und F-3 vor `next/`. F-1 blockiert die Closure von slice-302, nicht diesen Plan.
